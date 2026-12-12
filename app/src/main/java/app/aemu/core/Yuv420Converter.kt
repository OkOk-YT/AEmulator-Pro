package app.aemu.core

import java.nio.ByteBuffer


object Yuv420Converter {
    data class Plane(val buffer: ByteBuffer, val rowStride: Int, val pixelStride: Int)
    fun nv21(sourceWidth: Int, sourceHeight: Int, planes: List<Plane>,
             cropLeft: Int = 0, cropTop: Int = 0, cropWidth: Int = sourceWidth, cropHeight: Int = sourceHeight,
             width: Int = CameraProtocol.WIDTH, height: Int = CameraProtocol.HEIGHT): ByteArray {
        require(sourceWidth in 2..8192 && sourceHeight in 2..8192 && planes.size == 3)
        require(width in 2..1920 && height in 2..1080 && width % 2 == 0 && height % 2 == 0)
        require(cropLeft >= 0 && cropTop >= 0 && cropWidth >= 2 && cropHeight >= 2 &&
            cropLeft.toLong() + cropWidth <= sourceWidth && cropTop.toLong() + cropHeight <= sourceHeight)
        require(cropLeft % 2 == 0 && cropTop % 2 == 0)
        require(planes.all { it.rowStride > 0 && it.pixelStride > 0 })
        var cw = cropWidth; var ch = cropHeight
        if (cw.toLong() * height > ch.toLong() * width) cw = ch * width / height else ch = cw * height / width
        cw = cw and -2; ch = ch and -2
        require(cw >= 2 && ch >= 2)
        val left = (cropLeft + (cropWidth - cw) / 2) and -2
        val top = (cropTop + (cropHeight - ch) / 2) and -2
        fun sample(p: Plane, x: Int, y: Int): Byte {
            val index = p.buffer.position().toLong() + y.toLong() * p.rowStride + x.toLong() * p.pixelStride
            require(index in p.buffer.position().toLong() until p.buffer.limit().toLong())
            return p.buffer.get(index.toInt())
        }
        val out = ByteArray(width * height * 3 / 2)
        var index = 0
        for (y in 0 until height) for (x in 0 until width) {
            out[index++] = sample(planes[0], left + x * cw / width, top + y * ch / height)
        }
        for (y in 0 until height / 2) for (x in 0 until width / 2) {
            val sx = (left + x * 2 * cw / width) / 2
            val sy = (top + y * 2 * ch / height) / 2
            out[index++] = sample(planes[2], sx, sy)
            out[index++] = sample(planes[1], sx, sy)
        }
        return out
    }

    /** Packed ARGB (0xAARRGGBB) to 640x480 NV21. Used by image, video and synthetic sources. */
    fun nv21FromArgb(argb: IntArray, width: Int = CameraProtocol.WIDTH, height: Int = CameraProtocol.HEIGHT): ByteArray {
        require(width in 2..1920 && height in 2..1080 && width % 2 == 0 && height % 2 == 0)
        require(argb.size >= width * height)
        val out = ByteArray(width * height * 3 / 2)
        var o = 0
        for (y in 0 until height) for (x in 0 until width) {
            val c = argb[y * width + x]
            val r = (c shr 16) and 0xff; val g = (c shr 8) and 0xff; val b = c and 0xff
            out[o++] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
        }
        for (y in 0 until height / 2) for (x in 0 until width / 2) {
            var r = 0; var g = 0; var b = 0
            for (dy in 0..1) for (dx in 0..1) {
                val c = argb[(y * 2 + dy) * width + x * 2 + dx]
                r += (c shr 16) and 0xff; g += (c shr 8) and 0xff; b += c and 0xff
            }
            r /= 4; g /= 4; b /= 4
            out[o++] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
            out[o++] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
        }
        return out
    }

    /** NV21 to packed RGBA8888. Used by the text-protocol camera feed. */
    fun rgbaFromNv21(nv21: ByteArray, width: Int = CameraProtocol.WIDTH, height: Int = CameraProtocol.HEIGHT): ByteArray {
        require(nv21.size == width * height * 3 / 2)
        val out = ByteArray(width * height * 4)
        var o = 0
        for (row in 0 until height) {
            val uv = width * height + (row shr 1) * width
            val yr = row * width
            for (col in 0 until width) {
                val yy = (nv21[yr + col].toInt() and 0xff) - 16
                val p = uv + (col and 1.inv())
                val v = (nv21[p].toInt() and 0xff) - 128
                val u = (nv21[p + 1].toInt() and 0xff) - 128
                val c = 1192 * if (yy < 0) 0 else yy
                var r = (c + 1634 * v) shr 10
                var g = (c - 833 * v - 400 * u) shr 10
                var b = (c + 2066 * u) shr 10
                if (r < 0) r = 0 else if (r > 255) r = 255
                if (g < 0) g = 0 else if (g > 255) g = 255
                if (b < 0) b = 0 else if (b > 255) b = 255
                out[o++] = r.toByte(); out[o++] = g.toByte(); out[o++] = b.toByte(); out[o++] = -1
            }
        }
        return out
    }
}
