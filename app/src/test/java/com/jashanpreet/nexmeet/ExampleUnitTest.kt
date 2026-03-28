package com.jashanpreet.nexmeet

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun creatorIqScore_isBounded() {
        assertEquals(20, calculateCreatorIqScore(posts = 0, reels = 0, likes = 0, views = 0))
        assertEquals(100, calculateCreatorIqScore(posts = 70, reels = 70, likes = 5000, views = 120000))
    }

    @Test
    fun stableMetric_isDeterministic() {
        val first = stableMetric("same-seed", min = 10, spread = 100)
        val second = stableMetric("same-seed", min = 10, spread = 100)
        assertEquals(first, second)
        assertTrue(first in 10..109)
    }

    @Test
    fun formatTimestamp_zero_isJustNow() {
        assertEquals("Just now", formatTimestamp(0L))
    }
}