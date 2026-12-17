package com.example.evdespor.presentation.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.evdespor.domain.model.WeightEntry
import com.example.evdespor.presentation.util.compact
import com.example.evdespor.presentation.util.shortLabel
import kotlin.math.max

/** Canvas ile çizilmiş kilo geçmişi grafiği (kesikli çizgi = hedef kilo). */
@Composable
fun WeightLineChart(
    entries: List<WeightEntry>,
    targetWeight: Float,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val targetColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val pointFill = MaterialTheme.colorScheme.surface
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val targetLabelStyle = MaterialTheme.typography.labelSmall.copy(color = targetColor)
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        if (entries.isEmpty()) return@Canvas

        val values = entries.map { it.weightKg } + targetWeight
        val rawMin = values.min()
        val rawMax = values.max()
        val padding = max(1f, (rawMax - rawMin) * 0.15f)
        val minW = rawMin - padding
        val maxW = rawMax + padding

        val left = 40.dp.toPx()
        val right = 14.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = 26.dp.toPx()
        val chartWidth = size.width - left - right
        val chartHeight = size.height - top - bottom

        fun yFor(weight: Float) = top + (maxW - weight) / (maxW - minW) * chartHeight
        fun xFor(index: Int) =
            if (entries.size == 1) left + chartWidth / 2f
            else left + index * chartWidth / (entries.size - 1)

        // Yatay kılavuz çizgileri + eksen etiketleri
        val gridLines = 4
        for (i in 0..gridLines) {
            val value = minW + (maxW - minW) * i / gridLines
            val y = yFor(value)
            drawLine(gridColor, Offset(left, y), Offset(size.width - right, y), strokeWidth = 1.dp.toPx())
            val layout = textMeasurer.measure(value.toInt().toString(), labelStyle)
            drawText(layout, topLeft = Offset(left - layout.size.width - 8.dp.toPx(), y - layout.size.height / 2f))
        }

        // Hedef kilo çizgisi
        val targetY = yFor(targetWeight)
        drawLine(
            color = targetColor,
            start = Offset(left, targetY),
            end = Offset(size.width - right, targetY),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
        )
        val targetLayout = textMeasurer.measure("Hedef ${targetWeight.compact()}", targetLabelStyle)
        drawText(
            targetLayout,
            topLeft = Offset(size.width - right - targetLayout.size.width, targetY - targetLayout.size.height - 2.dp.toPx())
        )

        val points = entries.mapIndexed { index, entry -> Offset(xFor(index), yFor(entry.weightKg)) }

        // Alan dolgusu + çizgi
        if (points.size > 1) {
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, top + chartHeight)
                lineTo(points.first().x, top + chartHeight)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent),
                    startY = top,
                    endY = top + chartHeight
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Noktalar
        points.forEach { point ->
            drawCircle(color = lineColor, radius = 6.dp.toPx(), center = point)
            drawCircle(color = pointFill, radius = 3.dp.toPx(), center = point)
        }

        // Tarih etiketleri (ilk ve son)
        val firstLabel = textMeasurer.measure(entries.first().date.shortLabel(), labelStyle)
        drawText(firstLabel, topLeft = Offset(points.first().x - firstLabel.size.width / 2f, size.height - firstLabel.size.height))
        if (entries.size > 1) {
            val lastLabel = textMeasurer.measure(entries.last().date.shortLabel(), labelStyle)
            drawText(
                lastLabel,
                topLeft = Offset(
                    (points.last().x - lastLabel.size.width / 2f).coerceAtMost(size.width - lastLabel.size.width),
                    size.height - lastLabel.size.height
                )
            )
        }
    }
}
