package com.onemorerep.features.workouts

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy, HH:mm", Locale.ENGLISH)

// 1765560600000 -> "Fri, 12 Dec 2025, 18:30" in the phone's time zone.
fun formatDateTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dateTimeFormatter)

// Workout length: "45 min" or "1 h 5 min".
fun formatDuration(startMillis: Long, endMillis: Long): String {
    val totalMinutes = (endMillis - startMillis).coerceAtLeast(0) / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "$hours h $minutes min" else "$minutes min"
}
