package com.onemorerep.features.workouts

import org.junit.Assert.assertEquals
import org.junit.Test

class RestTimerTest {

    @Test
    fun fullSecondsLeft() {
        assertEquals(90, remainingRestSeconds(endTimeMillis = 100_000, nowMillis = 10_000))
    }

    @Test
    fun partOfASecond_isRoundedUp() {
        // 1.2 s left must still show "0:02", otherwise the timer shows 0 too early.
        assertEquals(2, remainingRestSeconds(endTimeMillis = 10_000, nowMillis = 8_800))
    }

    @Test
    fun endTimeReached_isZero() {
        assertEquals(0, remainingRestSeconds(endTimeMillis = 10_000, nowMillis = 10_000))
    }

    @Test
    fun endTimePassed_isNeverNegative() {
        assertEquals(0, remainingRestSeconds(endTimeMillis = 10_000, nowMillis = 15_000))
    }

    @Test
    fun formatTimer_padsSeconds() {
        assertEquals("1:30", formatTimer(90))
        assertEquals("0:05", formatTimer(5))
        assertEquals("2:00", formatTimer(120))
    }
}
