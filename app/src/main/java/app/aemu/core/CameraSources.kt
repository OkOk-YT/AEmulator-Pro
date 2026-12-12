package app.aemu.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

/** A produced camera frame. NV21 is always 640x480; RGBA is 640x480 RGBA8888. */
internal data class CamFrame(val nv21: ByteArray, val rgba: ByteArray, val timestamp: Long)

/** Source selection persisted in VmSettings. */
data class CamConfig(
    val source: String,
    val image: String,
    val video: String,
    val pattern: Int,
) {
    companion object {
        const val PHONE = "phone"
        const val IMAGE = "image"
        const val VIDEO = "video"
        const val PATTERN = "pattern"
        val SOURCES = listOf(PHONE, IMAGE, VIDEO, PATTERN)

        fun sanitize(value: String?) = if (value in SOURCES) value!! else PHONE

        fun from(s: VmSettings) = CamConfig(
            sanitize(s.cameraSource), s.cameraImage, s.cameraVideo,
            if (s.cameraPattern in 0..2) s.cameraPattern else 0,
        )
    }
}

/** Imported media is copied into app-private storage so the URI survives reboots and clones. */
internal object CameraMediaStore {
    private fun dir(ctx: Context): File = File(ctx.filesDir, "camera").apply { mkdirs() }

    fun save(ctx: Context, imageId: String, uri: Uri, kind: String): String? {
        val suffix = imageId.replace(Regex("[^A-Za-z0-9_-]"), "_").take(64)
        val name = "${kind}_${suffix}_${System.currentTimeMillis()}.bin"
        return runCatching {
            val target = File(dir(ctx), name)
            val input = ctx.contentResolver.openInputStream(uri) ?: return null
            input.use { it.copyTo(FileOutputStream(target), 64 * 1024) }
            if (target.length() <= 0L) { target.delete(); null } else name
        }.getOrNull()
    }

    fun file(ctx: Context, name: String): File? =
        if (name.isBlank()) null else File(dir(ctx), File(name).name).takeIf { it.isFile }

    fun delete(ctx: Context, name: String) {
        if (name.isNotBlank()) runCatching { File(dir(ctx), File(name).name).delete() }
    }
}

/**
 * Produces guest camera frames from one of four sources. Both the HAL1 binary bridge and
 * the N64 text bridge use this class, so the guest wire protocols stay unchanged.
 */
internal class GuestCameraSource(
    private val ctx: Context,
    private val config: CamConfig,
    private val log: (String) -> Unit,
    private val onFrame: (CamFrame) -> Unit,
    private val onPermissionNeeded: (() -> Unit)? = null,
) {
    @Volatile private var closed = false
    @Volatile private var device: CameraDevice? = null
    @Volatile private var capture: CameraCaptureSession? = null
    @Volatile private var reader: ImageReader? = null
    @Volatile private var codec: MediaCodec? = null
    @Volatile private var extractor: MediaExtractor? = null
    private var worker: HandlerThread? = null
    private var loop: Thread? = null

    fun open(front: Boolean) {
        closed = false
        when (config.source) {
            CamConfig.PHONE -> openPhone(front)
            CamConfig.IMAGE -> {
                val nv21 = imageFrame()
                if (nv21 == null) log("camera: image source unavailable")
                else startLoop { nv21 }
            }
            CamConfig.VIDEO -> {
                val decoder = videoDecoder()
                if (decoder == null) log("camera: video source unavailable")
                else startLoop(decoder)
            }
            else -> startLoop { patternFrame() }
        }
    }

    fun close() {
        closed = true
        loop?.interrupt(); loop = null
        runCatching { capture?.close() }; capture = null
        runCatching { device?.close() }; device = null
        runCatching { reader?.close() }; reader = null
        runCatching { codec?.stop() }; runCatching { codec?.release() }; codec = null
        runCatching { extractor?.release() }; extractor = null
        worker?.quitSafely(); worker = null
    }

    private fun publish(nv21: ByteArray) {
        if (closed) return
        try {
            onFrame(CamFrame(nv21, Yuv420Converter.rgbaFromNv21(nv21), SystemClock.elapsedRealtime()))
        } catch (e: Exception) {
            log("camera: frame delivery failed: ${e.message}")
        }
    }

    private fun startLoop(produce: (Int) -> ByteArray?) {
        loop = Thread {
            var n = 0
            while (!closed) {
                try {
                    val frame = if (closed) null else produce(n++)
                    if (frame != null) publish(frame)
                } catch (e: Exception) {
                    log("camera: source failed: ${e.message}")
                    break
                }
                try { Thread.sleep(66) } catch (_: InterruptedException) { break }
            }
        }.apply { isDaemon = true; name = "camera-source"; start() }
    }

    @SuppressLint("MissingPermission")
    private fun openPhone(front: Boolean) {
        if (ctx.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            log("camera: guest wants the camera, asking for permission")
            onPermissionNeeded?.invoke()
            repeat(120) {
                if (ctx.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) return@repeat
                Thread.sleep(500)
            }
            if (ctx.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) return
        }
        val cm = ctx.getSystemService(CameraManager::class.java) ?: return
        val want = if (front) CameraCharacteristics.LENS_FACING_FRONT else CameraCharacteristics.LENS_FACING_BACK
        val id = cm.cameraIdList.firstOrNull { cm.getCameraCharacteristics(it)[CameraCharacteristics.LENS_FACING] == want }
            ?: cm.cameraIdList.firstOrNull()
            ?: run { log("camera: the phone has no camera"); return }
        val thread = HandlerThread("camera-source-phone").apply { start() }
        worker = thread
        val handler = Handler(thread.looper)
        val ir = ImageReader.newInstance(CameraProtocol.WIDTH, CameraProtocol.HEIGHT, android.graphics.ImageFormat.YUV_420_888, 2)
        reader = ir
        ir.setOnImageAvailableListener({ r ->
            r.acquireLatestImage()?.use { image ->
                if (closed) return@use
                try {
                    val nv21 = Yuv420Converter.nv21(
                        image.width, image.height,
                        image.planes.map { Yuv420Converter.Plane(it.buffer, it.rowStride, it.pixelStride) },
                        image.cropRect.left, image.cropRect.top, image.cropRect.width(), image.cropRect.height(),
                    )
                    publish(nv21)
                } catch (e: Exception) { log("camera: frame conversion failed: ${e.message}") }
            }
        }, handler)
        cm.openCamera(id, object : CameraDevice.StateCallback() {
            override fun onOpened(camera: CameraDevice) {
                device = camera
                if (closed) { camera.close(); return }
                runCatching {
                    val req = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                        addTarget(ir.surface)
                        set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
                        set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
                            android.util.Range(15, 30))
                    }
                    @Suppress("DEPRECATION")
                    camera.createCaptureSession(listOf(ir.surface), object : CameraCaptureSession.StateCallback() {
                        override fun onConfigured(s: CameraCaptureSession) {
                            capture = s
                            if (closed) { s.close(); return }
                            runCatching { s.setRepeatingRequest(req.build(), null, handler) }
                                .onFailure { log("camera: preview request failed: ${it.message}") }
                        }
                        override fun onConfigureFailed(s: CameraCaptureSession) { log("camera: session not configured"); s.close() }
                    }, handler)
                }.onFailure { log("camera: open failed: ${it.message}"); camera.close() }
            }
            override fun onDisconnected(camera: CameraDevice) { device = camera; camera.close() }
            override fun onError(camera: CameraDevice, error: Int) { log("camera: host error $error"); device = camera; camera.close() }
        }, handler)
        log("camera: ${if (front) "front" else "rear"} phone camera opened")
    }

    private fun imageFrame(): ByteArray? {
        val file = CameraMediaStore.file(ctx, config.image) ?: return null
        val bitmap = BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })
            ?: return null
        val scaled = Bitmap.createScaledBitmap(bitmap, CameraProtocol.WIDTH, CameraProtocol.HEIGHT, true)
        val pixels = IntArray(CameraProtocol.WIDTH * CameraProtocol.HEIGHT)
        scaled.getPixels(pixels, 0, CameraProtocol.WIDTH, 0, 0, CameraProtocol.WIDTH, CameraProtocol.HEIGHT)
        if (scaled !== bitmap) scaled.recycle()
        bitmap.recycle()
        return Yuv420Converter.nv21FromArgb(pixels)
    }

    private fun patternFrame(): ByteArray {
        val w = CameraProtocol.WIDTH; val h = CameraProtocol.HEIGHT
        val pixels = IntArray(w * h)
        val bars = intArrayOf(
            -1, -0x1ff00, -0xff00ff, -0xff0000, -0xffff01, -0xff0100, -0x10000, -0x1000000
        )
        val t = (SystemClock.elapsedRealtime() / 66L).toInt() and 0xffff
        for (y in 0 until h) for (x in 0 until w) {
            pixels[y * w + x] = when (config.pattern) {
                1 -> {
                    val v = x * 255 / (w - 1)
                    (0xff000000.toInt()) or (v shl 16) or (v shl 8) or v
                }
                2 -> {
                    val cell = 32
                    val on = ((x / cell) + (y / cell) + (t / 8)) % 2 == 0
                    if (on) -1 else -0x1000000
                }
                else -> {
                    val bar = bars[minOf(bars.size - 1, x * bars.size / w)]
                    if (((x + t * 3) % 96) < 5) -1 else bar
                }
            }
        }
        return Yuv420Converter.nv21FromArgb(pixels)
    }

    private fun videoDecoder(): ((Int) -> ByteArray?)? {
        val file = CameraMediaStore.file(ctx, config.video) ?: return null
        var held: MediaExtractor? = null
        try {
            val mx = MediaExtractor()
            held = mx
            mx.setDataSource(file.absolutePath)
            val track = (0 until mx.trackCount).firstOrNull {
                mx.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
            } ?: return null
            val format = mx.getTrackFormat(track)
            val mime = format.getString(MediaFormat.KEY_MIME)!!
            val dec = MediaCodec.createDecoderByType(mime)
            val colorFormats = dec.codecInfo.getCapabilitiesForType(mime).colorFormats
            val semi = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
            if (colorFormats.contains(semi)) format.setInteger(MediaFormat.KEY_COLOR_FORMAT, semi)
            dec.configure(format, null, null, 0)
            dec.start()
            mx.selectTrack(track)
            codec = dec; extractor = mx
            var outColor = if (colorFormats.contains(semi)) semi else 0
            var width = format.getInteger(MediaFormat.KEY_WIDTH)
            var height = format.getInteger(MediaFormat.KEY_HEIGHT)
            var eos = false
            val info = MediaCodec.BufferInfo()
            val produce: (Int) -> ByteArray? = { _: Int ->
                if (closed) null
                else {
                    var result: ByteArray? = null
                    var guard = 0
                    while (result == null && guard++ < 30 && !closed) {
                        if (!eos) {
                            val input = dec.dequeueInputBuffer(0)
                            if (input >= 0) {
                                val buf = dec.getInputBuffer(input) ?: ByteBuffer.allocate(0)
                                val n = mx.readSampleData(buf, 0)
                                if (n < 0) {
                                    dec.queueInputBuffer(input, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                    eos = true
                                } else {
                                    dec.queueInputBuffer(input, 0, n, mx.sampleTime, 0)
                                    mx.advance()
                                }
                            }
                        }
                        when (val out = dec.dequeueOutputBuffer(info, 20_000)) {
                            MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                                val of = dec.outputFormat
                                outColor = of.getInteger(MediaFormat.KEY_COLOR_FORMAT)
                                if (of.containsKey(MediaFormat.KEY_WIDTH)) width = of.getInteger(MediaFormat.KEY_WIDTH)
                                if (of.containsKey(MediaFormat.KEY_HEIGHT)) height = of.getInteger(MediaFormat.KEY_HEIGHT)
                            }
                            MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                            else -> if (out >= 0) {
                                val buf = dec.getOutputBuffer(out)
                                if (buf != null && info.size > 0 &&
                                    (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                    buf.position(info.offset); buf.limit(info.offset + info.size)
                                    result = decoderFrame(buf, outColor, width, height)
                                }
                                dec.releaseOutputBuffer(out, false)
                                if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                    dec.flush(); mx.seekTo(0, MediaExtractor.SEEK_TO_PREVIOUS_SYNC); eos = false
                                }
                            }
                        }
                    }
                    result
                }
            }
            return produce
        } catch (e: Exception) {
            log("camera: video source failed: ${e.message}")
            runCatching { held?.release() }
            close()
            return null
        }
    }

    private fun decoderFrame(buf: ByteBuffer, color: Int, fw: Int, fh: Int): ByteArray? {
        if (fw < 2 || fh < 2) return null
        val w = CameraProtocol.WIDTH; val h = CameraProtocol.HEIGHT
        val semi = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
        val planar = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
        val flexible = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
        val rgba = MediaCodecInfo.CodecCapabilities.COLOR_FormatRGBAFlexible
        val abgr = MediaCodecInfo.CodecCapabilities.COLOR_Format32bitABGR8888
        val out = ByteArray(w * h * 3 / 2)
        when {
            color == semi || color == flexible || color == 0 -> {
                val ys = fw * fh
                if (buf.capacity() < ys + fw * fh / 2) return null
                var o = 0
                for (y in 0 until h) for (x in 0 until w) out[o++] = buf.get((y * fh / h) * fw + x * fw / w)
                for (y in 0 until h / 2) for (x in 0 until w / 2) {
                    val uv = ys + (y * fh / h / 2) * fw + (x * fw / w) * 2
                    out[o++] = buf.get(uv)       // V
                    out[o++] = buf.get(uv + 1)   // U
                }
            }
            color == planar -> {
                val ys = fw * fh; val us = ys + fw * fh / 4; val vs = us + fw * fh / 4
                if (buf.capacity() < vs + fw * fh / 4) return null
                var o = 0
                for (y in 0 until h) for (x in 0 until w) out[o++] = buf.get((y * fh / h) * fw + x * fw / w)
                for (y in 0 until h / 2) for (x in 0 until w / 2) {
                    val i = (y * fh / h / 2) * fw + x * fw / w
                    out[o++] = buf.get(vs + i)
                    out[o++] = buf.get(us + i)
                }
            }
            color == rgba || color == abgr -> {
                if (fw < w || fh < h) return null
                val pixels = IntArray(w * h)
                var i = 0
                for (y in 0 until h) for (x in 0 until w) {
                    val s = ((y * fh / h) * fw + x * fw / w) * 4
                    val r = buf.get(s).toInt() and 0xff
                    val g = buf.get(s + 1).toInt() and 0xff
                    val b = buf.get(s + 2).toInt() and 0xff
                    pixels[i++] = (0xff000000.toInt()) or (r shl 16) or (g shl 8) or b
                }
                return Yuv420Converter.nv21FromArgb(pixels)
            }
            else -> return null
        }
        return out
    }
}
