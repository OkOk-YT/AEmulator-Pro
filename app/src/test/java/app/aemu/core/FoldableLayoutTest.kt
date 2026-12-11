package app.aemu.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldableLayoutTest {
    private val area = DisplayGeometry.Rect(1000, 800, 0, 0)

    private fun assertInside(r: DisplayGeometry.Rect, a: DisplayGeometry.Rect, msg: String) {
        assertTrue("$msg left", r.left >= a.left)
        assertTrue("$msg top", r.top >= a.top)
        assertTrue("$msg right", r.left + r.width <= a.left + a.width)
        assertTrue("$msg bottom", r.top + r.height <= a.top + a.height)
    }

    @Test
    fun flatUsesGivenScreenRect() {
        val box = DisplayGeometry.Rect(400, 800, 300, 0)
        val f = FoldableLayout.compute(area, 540, 960, FoldablePosture.FLAT, 3f, box)
        assertEquals(box, f.box)
        assertEquals(box, f.body)
        assertEquals(null, f.back)
        assertEquals(null, f.front)
        assertEquals(null, f.hinge)
    }

    @Test
    fun flatFitsGuestAspect() {
        val f = FoldableLayout.compute(area, 540, 960, FoldablePosture.FLAT, 3f)
        assertInside(f.box, area, "flat")
        assertEquals(540f / 960f, f.box.width.toFloat() / f.box.height, 0.01f)
    }

    @Test
    fun flexHasBackPanelHingeAndScreen() {
        val f = FoldableLayout.compute(area, 540, 960, FoldablePosture.FLEX, 3f)
        assertInside(f.body, area, "flex body")
        val back = f.back!!
        val hinge = f.hinge!!
        assertInside(back, f.body, "flex back")
        assertInside(hinge, f.body, "flex hinge")
        assertEquals("hinge starts where the back panel ends", back.left + back.width, hinge.left)
        assertTrue("hinge left of screen", hinge.left + hinge.width <= f.box.left)
        assertEquals(540f / 960f, f.box.width.toFloat() / f.box.height, 0.01f)
    }

    @Test
    fun closedHasCoverSpineAndInsetScreen() {
        val f = FoldableLayout.compute(area, 540, 960, FoldablePosture.CLOSED, 3f)
        assertInside(f.body, area, "closed body")
        val cover = f.front!!
        val hinge = f.hinge!!
        assertInside(cover, f.body, "closed cover")
        assertInside(hinge, f.body, "closed hinge")
        assertEquals("spine is on the left edge", cover.left, hinge.left)
        assertEquals("spine spans the cover height", cover.height, hinge.height)
        assertEquals(0.46f, cover.width.toFloat() / cover.height, 0.02f)
        assertInside(f.box, cover, "closed box")
        assertTrue("box inset left", f.box.left > cover.left)
        assertTrue("box inset top", f.box.top > cover.top)
        assertTrue("box inset right", f.box.left + f.box.width < cover.left + cover.width)
        assertTrue("box inset bottom", f.box.top + f.box.height < cover.top + cover.height)
    }

    @Test
    fun posturesFrameTheScreenDifferently() {
        val flat = FoldableLayout.compute(area, 540, 960, FoldablePosture.FLAT, 3f)
        val flex = FoldableLayout.compute(area, 540, 960, FoldablePosture.FLEX, 3f)
        val closed = FoldableLayout.compute(area, 540, 960, FoldablePosture.CLOSED, 3f)
        assertTrue(flat.box != flex.box)
        assertTrue(flat.box != closed.box)
        assertTrue(closed.box.width < flex.box.width)
    }

    @Test
    fun unknownPostureIdFallsBackToFlat() {
        assertEquals(FoldablePosture.FLAT, FoldablePosture.fromId(99))
        assertEquals(FoldablePosture.CLOSED, FoldablePosture.fromId(2))
    }

    @Test
    fun framesFitCommonAreas() {
        listOf(900 to 800, 1200 to 600, 800 to 1200, 412 to 915).forEach { (w, h) ->
            val a = DisplayGeometry.Rect(w, h, 0, 0)
            listOf(FoldablePosture.FLEX, FoldablePosture.CLOSED).forEach { p ->
                val f = FoldableLayout.compute(a, 540, 960, p, 3f)
                assertInside(f.body, a, "$p ${w}x$h")
                assertInside(f.box, f.body, "$p box ${w}x$h")
            }
        }
    }
}