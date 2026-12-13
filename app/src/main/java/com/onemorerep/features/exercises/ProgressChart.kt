package com.onemorerep.features.exercises

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.onemorerep.data.local.WorkoutSetEntity
import com.onemorerep.features.workouts.formatWeight
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// One point of the chart: the heaviest set of this exercise in one workout.
data class ProgressPoint(
    val workoutId: Long,
    val date: Long, // when the first set of this workout was saved, epoch millis
    val maxWeightKg: Double,
)

// Groups the sets by workout and keeps the max weight of each workout, oldest workout first.
fun maxWeightPerWorkout(sets: List<WorkoutSetEntity>): List<ProgressPoint> =
    sets.groupBy { it.workoutId }
        .map { (workoutId, setsOfWorkout) ->
            ProgressPoint(
                workoutId = workoutId,
                date = setsOfWorkout.minOf { it.createdAt },
                maxWeightKg = setsOfWorkout.maxOf { it.weightKg },
            )
        }
        .sortedBy { it.date }

// A sentence that describes the chart, shown on screen and read by TalkBack.
fun progressSummary(points: List<ProgressPoint>): String {
    if (points.isEmpty()) return "No sets of this exercise yet. Log a set to see your progress."
    val first = points.first()
    val last = points.last()
    val best = points.maxOf { it.maxWeightKg }
    if (points.size == 1) return "1 workout so far, best weight ${formatWeight(best)} kg."
    return "${points.size} workouts: from ${formatWeight(first.maxWeightKg)} kg " +
        "to ${formatWeight(last.maxWeightKg)} kg, best ${formatWeight(best)} kg."
}

private val chartDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

private fun formatChartDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(chartDateFormatter)

// Line chart drawn with Canvas: x = workouts in order, y = max weight.
@Composable
fun ProgressChart(points: List<ProgressPoint>, modifier: Modifier = Modifier) {
    val summary = progressSummary(points)
    Column(modifier = modifier) {
        Text(
            text = "Progress (max weight per workout)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        Text(summary, style = MaterialTheme.typography.bodyMedium)
        if (points.size >= 2) {
            val lineColor = MaterialTheme.colorScheme.primary
            val gridColor = MaterialTheme.colorScheme.outlineVariant
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(vertical = 12.dp)
                    // The picture itself is not readable by TalkBack, so it gets the same summary.
                    .semantics { contentDescription = "Progress chart. $summary" },
            ) {
                val minWeight = points.minOf { it.maxWeightKg }
                val maxWeight = points.maxOf { it.maxWeightKg }
                // If all weights are equal, draw a flat line in the middle.
                val range = (maxWeight - minWeight).takeIf { it > 0 } ?: 1.0
                val stepX = size.width / (points.size - 1)

                val offsets = points.mapIndexed { index, point ->
                    val y = if (maxWeight == minWeight) {
                        size.height / 2
                    } else {
                        size.height - ((point.maxWeightKg - minWeight) / range * size.height).toFloat()
                    }
                    Offset(x = index * stepX, y = y)
                }

                drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 2f)
                offsets.zipWithNext { start, end -> drawLine(lineColor, start, end, strokeWidth = 6f) }
                offsets.forEach { drawCircle(lineColor, radius = 10f, center = it) }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(formatChartDate(points.first().date), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text(formatChartDate(points.last().date), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
