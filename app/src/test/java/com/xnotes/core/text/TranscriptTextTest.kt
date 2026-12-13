package com.xnotes.core.text

import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptTextTest {
    @Test fun retainsLiteralTextAndLineBreaks() {
        val input = "[00:01] Speaker 1: *RNA* #1\r\n\r\nSpeaker 2: café α\n- not a list\n"
        val paragraphs = TranscriptText.paragraphs(input)
        assertEquals(input.replace("\r\n", "\n"), paragraphs.joinToString("\n") { it.plainText() })
        assertEquals(ListKind.NONE, paragraphs[3].list)
        assertEquals(0, paragraphs[0].headingLevel)
    }

    @Test fun normalizesBomAndCarriageReturns() {
        assertEquals("a\nb", TranscriptText.paragraphs("\uFEFFa\rb").joinToString("\n") { it.plainText() })
    }
}
