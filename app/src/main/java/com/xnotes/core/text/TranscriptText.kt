package com.xnotes.core.text

/** Imported transcripts are literal text, not Markdown. Preserve speaker labels, timestamps,
 * punctuation, blank lines and Unicode. Only normalize line endings for the note model. */
object TranscriptText {
    fun paragraphs(text: String): List<Paragraph> =
        text.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n')
            .split('\n').map { line ->
                Paragraph(if (line.isEmpty()) mutableListOf() else mutableListOf(Run(line)))
            }
}
