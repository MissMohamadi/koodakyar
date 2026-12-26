package com.example.ui.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.time.toPersianDigits
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

data class GrowthPlotPoint(val ageMonths: Float, val value: Float)

@Composable
fun GrowthChartCanvas(
    title: String,
    unitLabel: String,
    points: List<GrowthPlotPoint>,
    reference: List<WhoSampleCurves.CurvePoint>,
    lineColor: Color,
    bandColor: Color,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
    val medianColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    val maxAgeData = points.maxOfOrNull { it.ageMonths } ?: 12f
    val maxAge = when {
        maxAgeData <= 12f -> 12f
        maxAgeData <= 24f -> 24f
        maxAgeData <= 36f -> 36f
        else -> 60f
    }
    val visibleRef = reference.filter { it.ageMonths <= maxAge }

    val minValRaw = listOfNotNull(
        visibleRef.minOfOrNull { it.p3 },
        points.minOfOrNull { it.value },
    ).minOrNull() ?: 0f
    val maxValRaw = listOfNotNull(
        visibleRef.maxOfOrNull { it.p97 },
        points.maxOfOrNull { it.value },
    ).maxOrNull() ?: 10f

    val minVal = floor(minValRaw - (maxValRaw - minValRaw) * 0.08f).coerceAtLeast(0f)
    val maxVal = ceil(maxValRaw + (maxValRaw - minValRaw) * 0.08f).coerceAtLeast(minVal + 1f)
    val valSpan = max(maxVal - minVal, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = unitLabel, style = MaterialTheme.typography.bodySmall, color = labelColor)
        }
        Spacer(Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
            ) {
                val leftPad = 14f
                val rightPad = 14f
                val topPad = 10f
                val bottomPad = 10f
                val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                fun xFor(age: Float): Float = leftPad + (age / maxAge).coerceIn(0f, 1f) * plotW
                fun yFor(v: Float): Float = topPad + (1f - ((v - minVal) / valSpan).coerceIn(0f, 1f)) * plotH

                // Soft horizontal grid lines
                for (i in 0..4) {
                    val y = topPad + plotH * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 2f,
                    )
                }

                // WHO P3..P97 shaded pastel band
                if (visibleRef.size >= 2) {
                    val bandPath = Path().apply {
                        moveTo(xFor(visibleRef.first().ageMonths), yFor(visibleRef.first().p97))
                        visibleRef.drop(1).forEach { lineTo(xFor(it.ageMonths), yFor(it.p97)) }
                        visibleRef.asReversed().forEach { lineTo(xFor(it.ageMonths), yFor(it.p3)) }
                        close()
                    }
                    drawPath(path = bandPath, color = bandColor.copy(alpha = 0.52f))

                    // P50 median dashed curve
                    val p50Path = Path().apply {
                        moveTo(xFor(visibleRef.first().ageMonths), yFor(visibleRef.first().p50))
                        visibleRef.drop(1).forEach { lineTo(xFor(it.ageMonths), yFor(it.p50)) }
                    }
                    drawPath(
                        path = p50Path,
                        color = medianColor,
                        style = Stroke(
                            width = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                        ),
                    )
                }

                // Child's recorded points & smooth rounded curve
                val sorted = points.sortedBy { it.ageMonths }
                if (sorted.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(xFor(sorted.first().ageMonths), yFor(sorted.first().value))
                        sorted.drop(1).forEach { lineTo(xFor(it.ageMonths), yFor(it.value)) }
                    }
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
                sorted.forEach { pt ->
                    val cx = xFor(pt.ageMonths)
                    val cy = yFor(pt.value)
                    drawCircle(color = Color.White, radius = 12f, center = Offset(cx, cy))
                    drawCircle(color = lineColor, radius = 7.5f, center = Offset(cx, cy))
                }
            }
        }

        // Axis ticks summary (Persian digits)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "۰ ماه",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
            )
            Text(
                text = "بازه مقدار: ${minVal.toInt().toPersianDigits()} تا ${maxVal.toInt().toPersianDigits()}",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
            )
            Text(
                text = "${maxAge.toInt().toPersianDigits()} ماه",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendItem(color = lineColor, label = "اندازه‌های ثبت‌شده کودک")
            LegendItem(color = bandColor.copy(alpha = 0.6f), label = "بازه مرجع WHO (P۳–P۹۷)")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
