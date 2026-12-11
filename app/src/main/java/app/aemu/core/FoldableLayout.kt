package app.aemu.core

import kotlin.math.roundToInt

/**
 * Geometry of one posture, in root view coordinates (same space as
 * [DisplayGeometry.Rect] values used for the guest screen).
 *
 * FLAT is exactly the current full-frame layout. FLEX shows a half-open device:
 * a hinge with a sliver of the rear panel on the left and the screen panel on
 * the right. CLOSED shows the cover display: a slab with a spine on the left.
 *
 * [box] is the area the guest surface is given; it always keeps the guest
 * aspect ratio, so touching keeps mapping 1:1 (GuestScreen scales by view size).
 */
internal class FoldableLayout(
    val box: DisplayGeometry.Rect,
    val body: DisplayGeometry.Rect,
    val back: DisplayGeometry.Rect?,
    val front: DisplayGeometry.Rect?,
    val hinge: DisplayGeometry.Rect?,
    val corner: Float,
) {
    internal companion object {
        private fun d(density: Float, value: Float, min: Int, max: Int): Int =
            (value * density).roundToInt().coerceIn(min, max)

        fun compute(
            area: DisplayGeometry.Rect,
            guestW: Int,
            guestH: Int,
            posture: FoldablePosture,
            density: Float,
            flatBox: DisplayGeometry.Rect? = null,
        ): FoldableLayout {
            val w = guestW.coerceAtLeast(1)
            val h = guestH.coerceAtLeast(1)
            return when (posture) {
                FoldablePosture.FLAT -> {
                    val box = flatBox ?: run {
                        val r = DisplayGeometry.fit(area.width, area.height, w, h, 0, 0, false)
                        DisplayGeometry.Rect(r.width, r.height, area.left + r.left, area.top + r.top)
                    }
                    FoldableLayout(box, box, null, null, null, 0f)
                }

                FoldablePosture.FLEX -> {
                    val margin = d(density, 12f, 6, 24)
                    val hingeW = d(density, 18f, 12, 36)
                    val backW = d(density, 34f, 24, 64)
                    val panelH = (area.height - margin * 2).coerceAtLeast(1)
                    val panelW = (panelH * w.toFloat() / h).roundToInt()
                        .coerceAtMost((area.width - margin * 2 - hingeW - backW).coerceAtLeast(1))
                        .coerceAtLeast(1)
                    val assemblyW = panelW + hingeW + backW
                    val left = area.left + (area.width - assemblyW) / 2
                    val top = area.top + (area.height - panelH) / 2
                    val back = DisplayGeometry.Rect(backW, panelH, left, top)
                    val hinge = DisplayGeometry.Rect(hingeW, panelH, left + backW, top)
                    val panel = DisplayGeometry.Rect(panelW, panelH, left + backW + hingeW, top)
                    val box = DisplayGeometry.fit(panelW, panelH, w, h, 0, 0, false)
                        .let { DisplayGeometry.Rect(it.width, it.height, panel.left + it.left, panel.top + it.top) }
                    val body = DisplayGeometry.Rect(
                        assemblyW + margin * 2,
                        panelH + margin * 2,
                        left - margin,
                        top - margin,
                    )
                    FoldableLayout(box, body, back, null, hinge, d(density, 26f, 12, 40).toFloat())
                }

                FoldablePosture.CLOSED -> {
                    val margin = d(density, 12f, 6, 24)
                    val bezel = d(density, 14f, 8, 28)
                    val spineW = d(density, 14f, 10, 30)
                    val maxW = (area.width - margin * 2).coerceAtLeast(1)
                    val maxH = (area.height - margin * 2).coerceAtLeast(1)
                    val slabW = minOf(maxW, (maxH * 0.46f).roundToInt()).coerceAtLeast(1)
                    val slabH = minOf(maxH, (slabW / 0.46f).roundToInt()).coerceAtLeast(1)
                    val left = area.left + (area.width - slabW) / 2
                    val top = area.top + (area.height - slabH) / 2
                    val cover = DisplayGeometry.Rect(slabW, slabH, left, top)
                    val hinge = DisplayGeometry.Rect(spineW, slabH, left, top)
                    val innerW = (slabW - spineW - bezel * 2).coerceAtLeast(1)
                    val innerH = (slabH - bezel * 2).coerceAtLeast(1)
                    val inner = DisplayGeometry.Rect(innerW, innerH, left + spineW + bezel, top + bezel)
                    val box = DisplayGeometry.fit(innerW, innerH, w, h, 0, 0, false)
                        .let { DisplayGeometry.Rect(it.width, it.height, inner.left + it.left, inner.top + it.top) }
                    val body = DisplayGeometry.Rect(
                        slabW + margin * 2,
                        slabH + margin * 2,
                        left - margin,
                        top - margin,
                    )
                    FoldableLayout(box, body, null, cover, hinge, d(density, 30f, 16, 48).toFloat())
                }
            }
        }
    }
}