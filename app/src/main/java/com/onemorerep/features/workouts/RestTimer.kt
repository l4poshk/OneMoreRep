package com.onemorerep.features.workouts

const val DEFAULT_REST_SECONDS = 90
val REST_PRESETS_SECONDS = listOf(60, 90, 120)

// Seconds left until the rest ends, rounded up (1.2 s left shows as 2), never below 0.
// The timer stores the end time instead of counting down, so it stays exact.
fun remainingRestSeconds(endTimeMillis: Long, nowMillis: Long): Int {
    val millisLeft = endTimeMillis - nowMillis
    if (millisLeft <= 0) return 0
    return ((millisLeft + 999) / 1000).toInt()
}

// 90 -> "1:30", 5 -> "0:05"
fun formatTimer(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
