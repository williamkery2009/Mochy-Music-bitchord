package com.mochyy.mochymusic.ui.player.bitchord

import org.junit.Assert.assertEquals
import org.junit.Test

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
}
