package app.aemu.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.aemu.core.DisplayGeometry
import app.aemu.core.FoldableLayout
import kotlin.math.min

private fun DisplayGeometry.Rect.origin() = Offset(left.toFloat(), top.toFloat())
private fun DisplayGeometry.Rect.extent() = Size(width.toFloat(), height.toFloat())

private fun DrawScope.panel(
    r: DisplayGeometry.Rect,
    fill: Color,
    radius: Float,
    border: Color? = null,
) {
    drawRoundRect(fill, topLeft = r.origin(), size = r.extent(), cornerRadius = CornerRadius(radius))
    if (border != null) {
        drawRoundRect(
            border,
            topLeft = r.origin(),
            size = r.extent(),
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = 2f),
        )
    }
}

/** Draws the foldable body, the hidden rear panel and the hinge behind the guest surface. */
internal fun DrawScope.drawFoldable(f: FoldableLayout) {
    if (f.back == null && f.front == null) return
    panel(f.body, Color(0xFF0C0C0F), f.corner)
    f.back?.let { panel(it, Color(0xFF16161B), f.corner * 0.6f) }
    f.front?.let { panel(it, Color(0xFF1D1D23), f.corner, Color(0xFF3C3C47)) }
    f.hinge?.let {
        val r = min(it.width, it.height) / 2f
        drawRoundRect(Color(0xFF34343D), topLeft = it.origin(), size = it.extent(), cornerRadius = CornerRadius(r))
    }
}