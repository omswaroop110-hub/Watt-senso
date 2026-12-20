package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalWattSenseColors
import com.example.ui.theme.MonoTextStyles
import java.util.Locale
import kotlin.math.roundToInt

data class LoadPoint(
    val hourLabel: String,
    val actualKw: Float,
    val baselineKw: Float,
)

@Composable
fun LoadVsBaselineChart(
    liveWasteKw: Double,
    liveBaselineKw: Double,
    modifier: Modifier = Modifier,
) {
    val scaleFactor = (liveBaselineKw / 2.2).coerceIn(0.6, 5.5).toFloat()
    val wasteLift = (liveWasteKw.toFloat() * 0.65f).coerceAtLeast(0.15f)

    val points = remember(scaleFactor, wasteLift) {
        listOf(
            LoadPoint("06:00", 0.9f * scaleFactor + wasteLift * 0.5f, 0.7f * scaleFactor),
            LoadPoint("08:00", 1.9f * scaleFactor + wasteLift * 0.3f, 1.7f * scaleFactor),
            LoadPoint("10:00", 2.3f * scaleFactor + wasteLift * 0.45f, 2.0f * scaleFactor),
            LoadPoint("12:00", 2.1f * scaleFactor + wasteLift, 0.9f * scaleFactor),
            LoadPoint("14:00", 2.5f * scaleFactor + wasteLift * 0.7f, 2.0f * scaleFactor),
            LoadPoint("16:00", 1.8f * scaleFactor + wasteLift * 0.8f, 1.1f * scaleFactor),
            LoadPoint("18:00", 1.1f * scaleFactor + wasteLift * 0.6f, 0.6f * scaleFactor),
            LoadPoint("20:00", 0.8f * scaleFactor + wasteLift * 0.4f, 0.5f * scaleFactor),
        )
    }

    var selectedIdx by remember { mutableIntStateOf(3) } // Highlight lunch break spike by default
    val activePoint = points[selectedIdx.coerceIn(0, points.lastIndex)]
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val wasteBandColor = LocalWattSenseColors.current.wasteBand
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLow

    Column(modifier = modifier) {
        // Selected point readout chip
        Surface(
            color = surfaceBg,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "At ${activePoint.hourLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = String.format(Locale.US, "Actual %.1f kW", activePoint.actualKw),
                        style = MonoTextStyles.Small,
                        color = primaryColor,
                    )
                    Text(
                        text = String.format(Locale.US, "Base %.1f kW", activePoint.baselineKw),
                        style = MonoTextStyles.Small,
                        color = tertiaryColor,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val maxY = (points.maxOf { maxOf(it.actualKw, it.baselineKw) } * 1.18f).coerceAtLeast(3f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val step = size.width.toFloat() / (points.size - 1).coerceAtLeast(1)
                        val idx = (offset.x / step).roundToInt().coerceIn(0, points.lastIndex)
                        selectedIdx = idx
                    }
                },
        ) {
            val w = size.width
            val h = size.height
            val padTop = 12.dp.toPx()
            val padBottom = 10.dp.toPx()
            val chartH = h - padTop - padBottom
            val stepX = w / (points.size - 1).coerceAtLeast(1)

            // Horizontal hairline gridlines
            for (i in 0..3) {
                val y = padTop + chartH * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            fun yFor(kw: Float): Float = padTop + chartH * (1f - (kw / maxY).coerceIn(0f, 1f))

            // Shaded avoidable waste polygon
            val areaPath = Path().apply {
                moveTo(0f, yFor(points.first().actualKw))
                for (i in 1 until points.size) {
                    lineTo(i * stepX, yFor(points[i].actualKw))
                }
                for (i in points.lastIndex downTo 0) {
                    lineTo(i * stepX, yFor(points[i].baselineKw))
                }
                close()
            }
            drawPath(path = areaPath, color = wasteBandColor.copy(alpha = 0.65f))

            // Baseline dashed curve
            val basePath = Path().apply {
                moveTo(0f, yFor(points.first().baselineKw))
                for (i in 1 until points.size) {
                    lineTo(i * stepX, yFor(points[i].baselineKw))
                }
            }
            drawPath(
                path = basePath,
                color = tertiaryColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                ),
            )

            // Actual draw line
            val actualPath = Path().apply {
                moveTo(0f, yFor(points.first().actualKw))
                for (i in 1 until points.size) {
                    lineTo(i * stepX, yFor(points[i].actualKw))
                }
            }
            drawPath(
                path = actualPath,
                color = primaryColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Active scrubber indicator
            val selX = selectedIdx * stepX
            val selY = yFor(points[selectedIdx].actualKw)
            drawLine(
                color = primaryColor.copy(alpha = 0.45f),
                start = Offset(selX, padTop),
                end = Offset(selX, h - padBottom),
                strokeWidth = 1.5.dp.toPx(),
            )
            drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = Offset(selX, selY))
            drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = Offset(selX, selY))
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("06:00", "10:00", "12:00", "16:00", "20:00").forEach { label ->
                Text(
                    text = label,
                    style = MonoTextStyles.Small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChartLegendItem(color = primaryColor, label = "Actual draw (kW)")
            ChartLegendItem(color = tertiaryColor, label = "Expected baseline")
            ChartLegendItem(color = wasteBandColor, label = "Waste zone")
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 12.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

data class MonthlyBar(
    val month: String,
    val wasteDollars: Float,
    val savedDollars: Float,
)

@Composable
fun MonthlySavingsBarChart(
    currentMonthSaved: Double,
    modifier: Modifier = Modifier,
) {
    val decSaved = currentMonthSaved.toFloat().coerceAtLeast(35f)
    val bars = remember(decSaved) {
        listOf(
            MonthlyBar("Jul", 92f, 24f),
            MonthlyBar("Aug", 80f, 38f),
            MonthlyBar("Sep", 68f, 52f),
            MonthlyBar("Oct", 59f, 64f),
            MonthlyBar("Nov", 47f, 78f),
            MonthlyBar("Dec", 36f, decSaved.coerceAtMost(140f)),
        )
    }

    var selectedMonth by remember { mutableIntStateOf(bars.lastIndex) }
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val activeBar = bars[selectedMonth]

    Column(modifier = modifier) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${activeBar.month} 2026",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = String.format(Locale.US, "Waste $%.0f", activeBar.wasteDollars),
                        style = MonoTextStyles.Small,
                        color = primaryColor,
                    )
                    Text(
                        text = String.format(Locale.US, "Saved $%.0f", activeBar.savedDollars),
                        style = MonoTextStyles.Small,
                        color = secondaryColor,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val maxVal = (bars.maxOf { maxOf(it.wasteDollars, it.savedDollars) } * 1.15f).coerceAtLeast(100f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .pointerInput(bars) {
                    detectTapGestures { offset ->
                        val slot = size.width.toFloat() / bars.size
                        selectedMonth = (offset.x / slot).toInt().coerceIn(0, bars.lastIndex)
                    }
                },
        ) {
            val w = size.width
            val h = size.height
            val slot = w / bars.size
            val barW = (slot * 0.28f).coerceAtMost(24.dp.toPx())
            val gap = 4.dp.toPx()

            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            bars.forEachIndexed { idx, item ->
                val centerX = slot * idx + slot / 2f
                val wasteH = (item.wasteDollars / maxVal) * (h - 8.dp.toPx())
                val savedH = (item.savedDollars / maxVal) * (h - 8.dp.toPx())
                val alpha = if (idx == selectedMonth) 1f else 0.72f

                drawRoundRect(
                    color = primaryColor.copy(alpha = alpha),
                    topLeft = Offset(centerX - barW - gap / 2f, h - wasteH),
                    size = Size(barW, wasteH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
                drawRoundRect(
                    color = secondaryColor.copy(alpha = alpha),
                    topLeft = Offset(centerX + gap / 2f, h - savedH),
                    size = Size(barW, savedH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEachIndexed { idx, item ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.month,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == selectedMonth) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChartLegendItem(color = primaryColor, label = "Waste ($)")
            ChartLegendItem(color = secondaryColor, label = "Saved ($)")
        }
    }
}
