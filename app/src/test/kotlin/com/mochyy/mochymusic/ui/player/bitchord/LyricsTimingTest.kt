package com.mochyy.mochymusic.ui.player.bitchord

import org.junit.Assert.assertEquals
import org.junit.Test
import com.mochyy.mochymusic.lyrics.LyricsEntry
import com.mochyy.mochymusic.lyrics.WordTimestamp

class LyricsTimingTest {
    @Test fun backingLinesKeepTheirTiming() {
        val lines = adaptLines(listOf(LyricsEntry(1600, "answer", isBackground = true), LyricsEntry(1200, "lead")))
        assertEquals(1, lines.size)
        assertEquals(1200L, lines.single().timeMs)
        assertEquals(1600L, lines.single().background?.timeMs)
    }

    @Test fun onlyUseMeasuredWords() {
        val plain = LyricsEntry(1000, "One two")
        assertEquals(false, plain.toBitChordLine().isWordSynced)
        val measured = plain.copy(words = listOf(WordTimestamp("One ", 1.0, 1.5), WordTimestamp("two", 1.5, 2.0)))
        val adapted = measured.toBitChordLine()
        assertEquals(1500L, adapted.words[1].startMs)
        assertEquals(2000L, adapted.endMs)
        assertEquals(4..6, adapted.wordSpans[1])
        assertEquals(false, measured.copy(text = "Different lyrics").toBitChordLine().isWordSynced)
        assertEquals(false, plain.copy(words = listOf(WordTimestamp("One", 2.0, 1.0))).toBitChordLine().isWordSynced)
    }
}
