package com.onemorerep.core.notifications

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime

class ReminderDelayTest {

    @Test
    fun reminderLaterToday() {
        val now = LocalDateTime.of(2026, 12, 13, 17, 30)
        assertEquals(Duration.ofMinutes(30), delayUntilNextReminder(now, hour = 18, minute = 0))
    }

    @Test
    fun reminderTimeAlreadyPassed_isTomorrow() {
        val now = LocalDateTime.of(2026, 12, 13, 19, 0)
        assertEquals(Duration.ofHours(23), delayUntilNextReminder(now, hour = 18, minute = 0))
    }

    @Test
    fun exactlyNow_isTomorrowNotZero() {
        val now = LocalDateTime.of(2026, 12, 13, 18, 0)
        assertEquals(Duration.ofDays(1), delayUntilNextReminder(now, hour = 18, minute = 0))
    }
}
