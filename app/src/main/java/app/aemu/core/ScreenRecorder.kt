
package app.aemu.core

import android.graphics.Bitmap
import android.graphics.Rect
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.SystemClock
import android.view.Surface
import java.io.File
import java.util.concurrent.LinkedBlockingQueue


class ScreenRecorder(
    private val out: File,
    private val srcW: Int,
    private val srcH: Int,
    private val frame: (IntArray) -> Boolean,
    private val log: (String) -> Unit,
    private val audioRate: Int = AudioOut.RATE,
) {
    
    private val w = srcW and 1.inv()
    private val h = srcH and 1.inv()
    @Volatile private var live = false
    private var worker: Thread? = null
    @Volatile private var recStartUs = 0L
    private val audioQ = LinkedBlockingQueue<Pair<Long, ByteArray>>()

    val running: Boolean get() = live
    val file: File get() = out

    /** Guest PCM output tap (see AudioOut.audioCaptureHook): stereo PCM16 at audioRate. */
    fun onAudioPcm(buf: ByteArray, off: Int, len: Int) {
        if (!live || len <= 0 || audioQ.size > 400) return
        audioQ.offer(SystemClock.elapsedRealtimeNanos() / 1000 to buf.copyOfRange(off, off + len))
    }

    fun start(): Boolean {
        if (live) return true
        return runCatching {
            out.parentFile?.mkdirs()
            val fmt = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, w, h).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, (w * h * 6).coerceIn(1_000_000, 12_000_000))
                setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }
            val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val surface = codec.createInputSurface()
            codec.start()
            val muxer = MediaMuxer(out.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            recStartUs = SystemClock.elapsedRealtimeNanos() / 1000
            live = true
            worker = Thread({ run(codec, surface, muxer) }, "screen-rec").apply { start() }
            log("recording: started, ${w}x$h -> ${out.name}")
        }.onFailure { live = false; log("recording: cannot start: ${it.message}") }.isSuccess
    }

    
    fun stop() {
        if (!live) return
        live = false
        runCatching { worker?.join(5000) }
        worker = null
    }

    private fun run(codec: MediaCodec, surface: Surface, muxer: MediaMuxer) {
        val px = IntArray(srcW * srcH)
        val bmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
        val dst = Rect(0, 0, w, h)
        val info = MediaCodec.BufferInfo()
        var track = -1
        var frames = 0
        var muxerStarted = false

        var aCodec: MediaCodec? = null
        var aTrack = -1
        var aFmt: MediaFormat? = null
        var lastAudioPts = 0L
        try {
            val ac = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            ac.configure(MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, audioRate, 2).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 8192)
            }, null, null, 0)
            ac.start()
            val ainfo = MediaCodec.BufferInfo()
            val deadline = System.nanoTime() + 3_000_000_000L
            while (aFmt == null && System.nanoTime() < deadline) {
                val i = ac.dequeueOutputBuffer(ainfo, 100_000)
                if (i == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) aFmt = ac.outputFormat
                else if (i >= 0) ac.releaseOutputBuffer(i, false)
            }
            if (aFmt == null) {
                log("recording: audio format unavailable, video only")
                runCatching { ac.stop(); ac.release() }
            } else aCodec = ac
        } catch (t: Throwable) {
            log("recording: audio encoder unavailable (${t.message}), video only")
            runCatching { aCodec?.stop(); aCodec?.release() }
            aCodec = null
        }

        fun drain(end: Boolean) {
            var idle = 0
            while (true) {
                val i = codec.dequeueOutputBuffer(info, if (end) 10_000 else 0)
                when {
                    i == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (!muxerStarted) {
                            val ac = aCodec
                            if (ac != null && aFmt != null) runCatching { aTrack = muxer.addTrack(aFmt!!) }
                            track = muxer.addTrack(codec.outputFormat); muxer.start(); muxerStarted = true
                        }
                    }
                    i >= 0 -> {
                        val buf = codec.getOutputBuffer(i)
                        if (buf != null && track >= 0 && info.size > 0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                            muxer.writeSampleData(track, buf, info)
                        }
                        codec.releaseOutputBuffer(i, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                    }
                    
                    else -> if (!end || ++idle > 300) return
                }
            }
        }

        fun drainAudio(end: Boolean) {
            val ac = aCodec ?: return
            while (true) {
                val chunk = audioQ.peek() ?: break
                val idx = ac.dequeueInputBuffer(0)
                if (idx < 0) break
                audioQ.poll()
                val inp = ac.getInputBuffer(idx) ?: continue
                inp.clear(); inp.put(chunk.second)
                var pts = (chunk.first - recStartUs).coerceAtLeast(0)
                if (pts < lastAudioPts) pts = lastAudioPts
                ac.queueInputBuffer(idx, 0, chunk.second.size, pts, 0)
                lastAudioPts = pts
            }
            val ainfo = MediaCodec.BufferInfo()
            var idle = 0
            while (true) {
                val i = ac.dequeueOutputBuffer(ainfo, if (end) 10_000 else 0)
                when {
                    i == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (muxerStarted && aTrack < 0) runCatching { aTrack = muxer.addTrack(ac.outputFormat) }
                    }
                    i >= 0 -> {
                        val buf = ac.getOutputBuffer(i)
                        if (buf != null && muxerStarted && aTrack >= 0 && ainfo.size > 0 && ainfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                            muxer.writeSampleData(aTrack, buf, ainfo)
                        }
                        ac.releaseOutputBuffer(i, false)
                        if (ainfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                    }
                    else -> if (!end || ++idle > 300) return
                }
            }
        }

        try {
            val step = 1_000_000_000L / FPS
            var next = System.nanoTime()
            while (live) {
                if (frame(px)) {
                    bmp.setPixels(px, 0, srcW, 0, 0, srcW, srcH)
                    val c = surface.lockHardwareCanvas()
                    try { c.drawBitmap(bmp, null, dst, null) } finally { surface.unlockCanvasAndPost(c) }
                    frames++
                }
                drain(false)
                drainAudio(false)
                next += step
                val wait = (next - System.nanoTime()) / 1_000_000
                if (wait > 0) Thread.sleep(wait) else next = System.nanoTime()
            }
            codec.signalEndOfInputStream()
            drain(true)
            runCatching {
                drainAudio(false)
                val ac = aCodec
                if (ac != null) {
                    val idx = ac.dequeueInputBuffer(10_000)
                    if (idx >= 0) ac.queueInputBuffer(idx, 0, 0, lastAudioPts + 1024 * 1_000_000L / audioRate.coerceAtLeast(1), MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    drainAudio(true)
                    drainAudio(true)
                }
            }
        } catch (t: Throwable) {
            log("recording: ${t.message ?: t}")
        } finally {
            live = false
            runCatching { codec.stop() }; runCatching { codec.release() }
            runCatching { aCodec?.stop() }; runCatching { aCodec?.release() }
            runCatching { if (muxerStarted) muxer.stop() }; runCatching { muxer.release() }
            runCatching { surface.release() }
            log("recording: finished, $frames frames${if (aCodec != null) ", with audio" else ""}, ${out.length() / 1024} KB")
        }
    }

    companion object { const val FPS = 30 }
}
