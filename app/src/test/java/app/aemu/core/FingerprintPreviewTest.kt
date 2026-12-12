package app.aemu.core

import app.aemu.core.FingerprintPreview.Action
import app.aemu.core.FingerprintPreview.Result
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FingerprintPreviewTest {
    @Test fun matchingRequiresEnrollment() {
        val initial = FingerprintPreview()
        assertEquals(initial, initial.apply(Action.MATCH))
        val enrolled = initial.apply(Action.ENROLL)
        assertTrue(enrolled.enrolled)
        assertEquals(Result.MATCHED, enrolled.apply(Action.MATCH).result)
        assertEquals(Result.REJECTED, enrolled.apply(Action.REJECT).result)
        val cleared = enrolled.apply(Action.CLEAR)
        assertFalse(cleared.enrolled)
        assertEquals(cleared, cleared.apply(Action.MATCH))
    }
}
