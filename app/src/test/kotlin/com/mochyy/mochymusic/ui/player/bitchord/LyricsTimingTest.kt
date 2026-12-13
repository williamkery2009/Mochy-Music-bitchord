package com.mochyy.mochymusic.ui.player.bitchord

import org.junit.Assert.assertEquals
import org.junit.Test
import com.mochyy.mochymusic.lyrics.LyricsEntry
import com.mochyy.mochymusic.lyrics.WordTimestamp

class LyricsTimingTest {
    @Test fun seekForwardAndBack() {
        val times = longArrayOf(1200, 3000, 3000, 5300)
        assertEquals(-1, activeIndex(longArrayOf(), 0))
        assertEquals(-1, activeIndex(times, 1199))
        assertEquals(0, activeIndex(times, 1200))
        assertEquals(2, activeIndex(times, 3000))
        assertEquals(3, activeIndex(times, 9000))
        assertEquals(0, activeIndex(times, 2999))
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
