package com.vaarta.mobile

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * The seam where sentences used to disappear. The sender must never move the replay offset past a
 * block the socket refused, and must never hand the same byte to a socket twice — either mistake
 * leaves a hole in the middle of the transcript.
 */
class DrainTest {
    private fun temp() = File.createTempFile("drain", ".pcm").apply { deleteOnExit() }

    @Test
    fun sendsEveryBlockOnceAndStopsAtTheEnd() = runBlocking {
        val s = Spool(temp())
        s.write(ByteArray(3 * AUDIO_BLOCK) { 5 }, 3 * AUDIO_BLOCK)

        val sizes = mutableListOf<Int>()
        val at = s.drain(0, { c -> sizes += c.size; true }, pace = 0)

        assertEquals(3L * AUDIO_BLOCK, at)
        assertEquals(listOf(AUDIO_BLOCK, AUDIO_BLOCK, AUDIO_BLOCK), sizes)
        s.delete()
    }

    @Test
    fun aRefusedBlockKeepsItsOffsetAndIsResent() = runBlocking {
        val s = Spool(temp())
        s.write(ByteArray(3 * AUDIO_BLOCK) { 9 }, 3 * AUDIO_BLOCK)

        var room = 2                                     // two blocks land, then the socket dies
        val at = s.drain(0, { _ -> room-- > 0 }, pace = 0)
        assertEquals(2L * AUDIO_BLOCK, at)               // the refused block is not counted as sent

        val resent = mutableListOf<ByteArray>()
        s.drain(at, { resent += it; true }, pace = 0)
        assertEquals(1, resent.size)
        assertEquals(9, resent[0][0].toInt())            // the same speech, not the silence after it
        s.delete()
    }

    @Test
    fun aLongCatchUpReplaysEverythingInOrder() = runBlocking {
        val src = ByteArray(50 * AUDIO_BLOCK) { (it % 251).toByte() }
        val s = Spool(temp())
        s.write(src, src.size)

        val got = ByteArrayOutputStream()
        s.drain(0, { got.write(it); true }, pace = 0)

        assertTrue(src.contentEquals(got.toByteArray()))
        s.delete()
    }
}
