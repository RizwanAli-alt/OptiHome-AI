package com.example.optihome.ai.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Data point for energy chart
 */
data class EnergyChartPoint(
    val timestamp: Long,
    val power: Float
)

/**
 * Time range for chart display
 */
enum class TimeRange(val displayName: String) {
    HOUR_1("1 Hour"),
    DAY_1("24 Hours"),
    WEEK_1("7 Days"),
    MONTH_1("30 Days")
}

/**
 * Simple energy chart component
 */
@Composable
fun EnergyChart(
    data: List<EnergyChartPoint>,
    timeRange: TimeRange,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Power Consumption (${timeRange.displayName})",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (data.isEmpty()) {
            Text(
                text = "No data available",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                val width = size.width
                val height = size.height

                if (data.size > 1) {
                    val maxValue = data.maxOf { it.power }
                    val minValue = data.minOf { it.power }
                    val range = maxValue - minValue

                    val path = Path()
                    data.forEachIndexed { index, point ->
                        val x = (index.toFloat() / (data.size - 1)) * width
                        val y = if (range > 0) {
                            height - ((point.power - minValue) / range * height)
                        } else {
                            height / 2
                        }

                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = androidx.compose.ui.graphics.Color(0xFF6200EE),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
    }
}