package app.aemu.core

import android.content.Context
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.LocalSocket
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder


class CameraFeed(private val ctx: Context, private val paths: VmPaths, private val config: CamConfig,
                 private val log: (String) -> Unit) {
    private val server = UnixServer(paths.socket("aemu_cam"), "camera") { c -> Session(c).run() }
    @Volatile var onPermissionNeeded: (() -> Unit)? = null

    fun start() = server.start(log)
    fun stop() = server.stop()

    private inner class Session(private val sock: LocalSocket) {
        private val out: OutputStream = sock.outputStream
        @Volatile private var streaming = false
        @Volatile private var shot = false
        @Volatile private var backend: GuestCameraSource? = null

        fun run() {
            try {
                val r = sock.inputStream.bufferedReader()
                while (true) {
                    val line = r.readLine() ?: break
                    val p = line.trim().split(' ')
                    when (p[0]) {
                        "open" -> open(p.getOrNull(1) == "1")
                        "start" -> streaming = true
                        "stop" -> streaming = false
                        "shot" -> shot = true
                        "close" -> break
                    }
                }
            } finally {
                streaming = false
                backend?.close(); backend = null
                runCatching { sock.close() }
            }
        }

        private fun open(front: Boolean) {
            backend?.close()
            backend = GuestCameraSource(ctx, config, log, ::deliver) {
                onPermissionNeeded?.invoke()
            }.also { it.open(front) }
        }

        private fun deliver(frame: CamFrame) {
            if (shot) {
                shot = false
                val jpg = ByteArrayOutputStream(200_000)
                runCatching {
                    YuvImage(frame.nv21, ImageFormat.NV21, W, H, null).compressToJpeg(Rect(0, 0, W, H), 92, jpg)
                    streaming = false
                    send(2, jpg.toByteArray(), jpg.size())
                }.onFailure { log("camera: snapshot failed: ${it.message}") }
                return
            }
            if (!streaming) return
            runCatching { send(1, frame.rgba, frame.rgba.size, frame.nv21) }
                .onFailure { streaming = false }
        }

        private fun send(type: Int, a: ByteArray, n: Int, b: ByteArray? = null) {
            val h = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN)
            h.putInt(type).putInt(W).putInt(H).putInt(n + (b?.size ?: 0))
            synchronized(out) { out.write(h.array()); out.write(a, 0, n); if (b != null) out.write(b); out.flush() }
        }
    }

    companion object {
        const val W = CameraProtocol.WIDTH
        const val H = CameraProtocol.HEIGHT
    }
}
