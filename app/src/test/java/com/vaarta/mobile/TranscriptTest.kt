package com.vaarta.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Every sentence lands exactly once: the late final of a rescued interim is the only drop. */
class TranscriptTest {
    @Test fun repeatedShortReplyIsKept() {
        val t = Transcript()
        t.add("Yes.")
        assertEquals("Yes.\n\nYes.", t.add("Yes."))
    }

    @Test fun finalThatEndsThePreviousSentenceIsKept() {
        val t = Transcript()
        t.add("I said no.")
        assertEquals("I said no.\n\nNo.", t.add("No."))
    }

    @Test fun lateFinalOfRescuedInterimIsDroppedOnce() {
        val t = Transcript()
        t.add("Kal milte hain.", rescue = true)
        assertNull(t.add("Kal milte hain."))
        assertEquals("Kal milte hain.\n\nKal milte hain.", t.add("Kal milte hain."))
    }

    @Test fun blankIsIgnored() {
        assertNull(Transcript().add("   "))
    }

    @Test fun growingSentenceReplacesTheLastParagraph() {
        val t = Transcript()
        t.add("Hey, Sri.")
        t.add("Hey, Sri. Happy Friday.")
        assertEquals("Hey, Sri. Happy Friday. How are you?", t.add("Hey, Sri. Happy Friday. How are you?"))
        assertEquals("Hey, Sri. Happy Friday. How are you?\n\nFine.", t.add("Fine."))
    }
}
