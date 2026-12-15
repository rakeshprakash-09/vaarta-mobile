package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Test

/** Row language mark: native script, also for languages the picker does not offer. */
class LangGlyphTest {
    @Test
    fun `picker languages use their native name`() {
        assertEquals("हि", langGlyph("hi-IN"))
        assertEquals("తె", langGlyph("te-IN"))
        assertEquals("En", langGlyph("en-IN"))
    }

    @Test
    fun `tamil outside the picker still gets its own script`() {
        assertEquals("தமிழ்", langNative("ta-IN"))
        assertEquals("Tamil", langEnglish("ta-IN"))
        assertEquals("த", langGlyph("ta-IN"))
    }

    @Test
    fun `an unknown code falls back to the code`() {
        assertEquals("xx-IN", langNative("xx-IN"))
    }
}
