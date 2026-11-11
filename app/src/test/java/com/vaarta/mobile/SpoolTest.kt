package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

/** The replay offset is the money path: a wrong offset either repeats or skips speech. */
class SpoolTest {
    private fun temp() = File.createTempFile("spool", ".pcm").apply { deleteOnExit() }

    @Test
    fun readsBackWhatWasWrittenAndStopsAtTheEnd() {
        val s = Spool(temp())
        s.write(ByteArray(320) { 7 }, 320)
        assertEquals(320, s.written)

        val head = s.read(0, 100)!!
        assertEquals(100, head.size)
        assertEquals(7, head[99].toInt())

        val tail = s.read(300, 100)!!          // less left than asked for
        assertEquals(20, tail.size)

        assertNull(s.read(320, 100))
        s.delete()
    }

    @Test
    fun audioWrittenAfterAReadIsVisible() {   // live capture appends while a replay is running
        val s = Spool(temp())
        s.write(ByteArray(100), 100)
        s.read(0, 100)
        s.write(ByteArray(100) { 1 }, 100)
        val appended = s.read(100, 100)!!        // must be the new bytes, not an empty read
        assertEquals(100, appended.size)
        assertEquals(1, appended[0].toInt())
        assertEquals(200, s.written)
        s.delete()
    }
}
