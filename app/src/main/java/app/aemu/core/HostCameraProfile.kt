package app.aemu.core

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics as C
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.util.Range
import android.util.Size
import org.json.JSONObject

data class HostCameraProfile(
    val id: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val minFps: Int = 0,
    val maxFps: Int = 0,
    val zoom: Float = 1f,
    val autofocus: Boolean = false,
    val torch: Boolean = false,
) {
    fun toJson() = JSONObject().put("id", id).put("width", width).put("height", height)
        .put("minFps", minFps).put("maxFps", maxFps).put("zoom", zoom.toDouble())
        .put("autofocus", autofocus).put("torch", torch)

    companion object {
        fun fromJson(o: JSONObject?) = if (o == null) HostCameraProfile() else HostCameraProfile(
            o.optString("id").take(64), o.optInt("width"), o.optInt("height"), o.optInt("minFps"), o.optInt("maxFps"),
            o.optDouble("zoom", 1.0).toFloat().takeIf { it.isFinite() }?.coerceAtLeast(1f) ?: 1f,
            o.optBoolean("autofocus"), o.optBoolean("torch"),
        )
    }
}

internal data class HostCameraSpec(val id: String, val facing: Int, val characteristics: C) {
    val sizes: List<Size> = characteristics[C.SCALER_STREAM_CONFIGURATION_MAP]
        ?.getOutputSizes(ImageFormat.YUV_420_888).orEmpty()
        .filter { it.width in 2..8192 && it.height in 2..8192 && it.width % 2 == 0 && it.height % 2 == 0 &&
            it.width.toLong() * it.height <= 12_000_000 }.distinct().sortedBy { it.width * it.height }
    val ranges: List<Range<Int>> = characteristics[C.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES].orEmpty()
        .filter { it.lower > 0 }.distinct().sortedWith(compareBy({ it.upper }, { it.lower }))
    val maxZoom = characteristics[C.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM]?.takeIf { it.isFinite() }?.coerceAtLeast(1f) ?: 1f
    val torch = characteristics[C.FLASH_INFO_AVAILABLE] == true
    val autofocus = (characteristics[C.CONTROL_AF_AVAILABLE_MODES] ?: intArrayOf()).let { modes ->
        listOf(CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO)
            .firstOrNull { it in modes }
    }

    companion object {
        fun discover(ctx: Context): List<HostCameraSpec> {
            val manager = ctx.getSystemService(CameraManager::class.java) ?: return emptyList()
            return runCatching { manager.cameraIdList }.getOrDefault(emptyArray()).mapNotNull { id ->
                runCatching {
                    val c = manager.getCameraCharacteristics(id)
                    val facing = when (c[C.LENS_FACING]) {
                        C.LENS_FACING_BACK -> 0
                        C.LENS_FACING_FRONT -> 1
                        else -> return@runCatching null
                    }
                    HostCameraSpec(id, facing, c).takeIf { it.sizes.isNotEmpty() }
                }.getOrNull()
            }
        }
    }
}
