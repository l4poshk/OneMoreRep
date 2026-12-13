package com.onemorerep.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseMapperTest {

    @Test
    fun htmlToPlainText_turnsParagraphsIntoLines() {
        val html = "<p>Lie on the bench.</p><ul><li>Lower the bar</li><li>Push &amp; breathe</li></ul>"
        assertEquals("Lie on the bench.\nLower the bar\nPush & breathe", htmlToPlainText(html))
    }
}
