package com.example.evdespor.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * Canvas ile çizilmiş 7 günlük sütun grafiği.
 * Son sütun (bugün) tam renkli, diğerleri yarı saydamdır; kesikli çizgi günlük hedefi gösterir.
 */
@Composable
fun WeeklyBarChart(
    values: List<Int>,
    labels: List<String>,
    color: Color,
    modifier: Modifier = Modifier,
    target: Int? = null
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val todayLabelStyle = labelStyle.copy(color = color, fontWeight = FontWeight.Bold)
    val valueStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val targetColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        if (values.isEmpty()) return@Canvas

        val top = 18.dp.toPx()
        val bottom = 22.dp.toPx()
        val chartHeight = size.height - top - bottom
        val maxValue = max(values.max(), target ?: 0).coerceAtLeast(1) * 1.1f
        val slot = size.width / values.size
        val barWidth = slot * 0.55f
        val radius = CornerRadius(barWidth / 3f, barWidth / 3f)

        fun yFor(value: Int) = top + chartHeight - (value / maxValue) * chartHeight

        values.forEachIndexed { index, value ->
            val isToday = index == values.lastIndex
            val left = index * slot + (slot - barWidth) / 2f

            // Arka plan izi
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, top),
                size = Size(barWidth, chartHeight),
                cornerRadius = radius
            )
            // Değer sütunu
            if (value > 0) {
                val y = yFor(value)
                drawRoundRect(
                    color = if (isToday) color else color.copy(alpha = 0.55f),
                    topLeft = Offset(left, y),
                    size = Size(barWidth, top + chartHeight - y),
                    cornerRadius = radius
                )
                val valueLayout = textMeasurer.measure(value.toString(), valueStyle)
                drawText(
                    valueLayout,
                    topLeft = Offset(
                        left + barWidth / 2f - valueLayout.size.width / 2f,
                        (y - valueLayout.size.height - 2.dp.toPx()).coerceAtLeast(0f)
                    )
                )
            }
            // Gün etiketi
            val label = labels.getOrNull(index).orEmpty()
            val labelLayout = textMeasurer.measure(label, if (isToday) todayLabelStyle else labelStyle)
            drawText(
                labelLayout,
                topLeft = Offset(
                    left + barWidth / 2f - labelLayout.size.width / 2f,
                    size.height - labelLayout.size.height
                )
            )
        }

        // Hedef çizgisi
        if (target != null && target > 0) {
            val y = yFor(target)
            drawLine(
                color = targetColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )
        }
    }
}
