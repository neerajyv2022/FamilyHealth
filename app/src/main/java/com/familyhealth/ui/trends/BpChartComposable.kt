package com.familyhealth.ui.trends

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familyhealth.ui.theme.ClinicalColors

// Informational clinical colors — not branding palette
private val SystolicColor  = Color(0xFFC62828)   // dark red — systolic is the higher-risk line
private val DiastolicColor = Color(0xFF1565C0)   // informational blue — diastolic secondary

@Composable
fun BpChartComposable(
    points: List<BpTrendUiPoint>,
    windowDates: List<String>,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val density = LocalDensity.current
    val showLabels = points.size <= 4
    val textMeasurer = rememberTextMeasurer()
    val sysStyle = TextStyle(fontSize = 10.sp, color = SystolicColor)
    val diasStyle = TextStyle(fontSize = 10.sp, color = DiastolicColor)

    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            LegendDot(SystolicColor, "Systolic")
            LegendDot(DiastolicColor, "Diastolic")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        ) {
            // Clinical band overlay
            Canvas(Modifier.fillMaxSize()) {
                val h = size.height; val w = size.width
                fun mmhgToY(v: Float): Float {
                    val lo = 60f; val hi = 200f
                    return h * (1f - (v - lo) / (hi - lo))
                }
                drawRect(ClinicalColors.BpNormal.copy(alpha = 0.07f),
                    Offset(0f, mmhgToY(120f)), Size(w, h - mmhgToY(120f)))
                drawRect(ClinicalColors.BpElevated.copy(alpha = 0.08f),
                    Offset(0f, mmhgToY(129f)), Size(w, mmhgToY(120f) - mmhgToY(129f)))
                drawRect(ClinicalColors.BpStage1.copy(alpha = 0.10f),
                    Offset(0f, mmhgToY(139f)), Size(w, mmhgToY(129f) - mmhgToY(139f)))
                drawRect(ClinicalColors.BpStage2.copy(alpha = 0.10f),
                    Offset(0f, mmhgToY(180f)), Size(w, mmhgToY(139f) - mmhgToY(180f)))
            }

            // Lines + dots
            val allValues = points.flatMap { listOf(it.avgSystolic, it.avgDiastolic) }
            val minY = (allValues.minOrNull() ?: 60.0) - 8.0
            val maxY = (allValues.maxOrNull() ?: 140.0) + 8.0

            Canvas(Modifier.fillMaxSize()) {
                val n = windowDates.size
                val padH = with(density) { 24.dp.toPx() }
                val padTop = with(density) { 20.dp.toPx() }
                val padBot = with(density) { 12.dp.toPx() }
                val chartW = size.width - padH * 2
                val chartH = size.height - padTop - padBot
                val range = (maxY - minY).coerceAtLeast(10.0)
                val dotR = with(density) { 5.dp.toPx() }
                val outR = with(density) { 7.dp.toPx() }
                val stroke = with(density) { 2.dp.toPx() }
                val labelGap = with(density) { 3.dp.toPx() }

                fun xOf(pt: BpTrendUiPoint): Float {
                    val idx = windowDates.indexOf(pt.bucket)
                    return if (n <= 1) size.width / 2f
                    else padH + idx.toFloat() / (n - 1) * chartW
                }
                fun yOf(v: Double) = padTop + chartH * (1f - ((v - minY) / range).toFloat())

                // Lines
                if (points.size > 1) {
                    for (i in 0 until points.size - 1) {
                        drawLine(SystolicColor.copy(alpha = 0.85f),
                            Offset(xOf(points[i]), yOf(points[i].avgSystolic)),
                            Offset(xOf(points[i + 1]), yOf(points[i + 1].avgSystolic)), stroke)
                        drawLine(DiastolicColor.copy(alpha = 0.85f),
                            Offset(xOf(points[i]), yOf(points[i].avgDiastolic)),
                            Offset(xOf(points[i + 1]), yOf(points[i + 1].avgDiastolic)), stroke)
                    }
                }

                // Dots + value labels
                points.forEach { pt ->
                    val x = xOf(pt)
                    val ys = yOf(pt.avgSystolic)
                    val yd = yOf(pt.avgDiastolic)

                    drawCircle(Color.White, outR, Offset(x, ys))
                    drawCircle(SystolicColor, dotR, Offset(x, ys))
                    drawCircle(Color.White, outR, Offset(x, yd))
                    drawCircle(DiastolicColor, dotR, Offset(x, yd))

                    if (showLabels) {
                        val sysMeasured = textMeasurer.measure("${pt.avgSystolic.toInt()}", sysStyle)
                        val diasMeasured = textMeasurer.measure("${pt.avgDiastolic.toInt()}", diasStyle)
                        drawText(sysMeasured, topLeft = Offset(
                            x - sysMeasured.size.width / 2f,
                            ys - outR - labelGap - sysMeasured.size.height,
                        ))
                        drawText(diasMeasured, topLeft = Offset(
                            x - diasMeasured.size.width / 2f,
                            yd + outR + labelGap,
                        ))
                    }
                }
            }
        }

        // X-axis date labels — always show the full window span
        Spacer(Modifier.height(4.dp))
        when {
            windowDates.isEmpty() -> Unit
            windowDates.size == 1 -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                XLabel(windowDates[0])
            }
            else -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                XLabel(windowDates.first())
                if (windowDates.size >= 5) XLabel(windowDates[windowDates.size / 2])
                XLabel(windowDates.last())
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(8.dp)) { drawCircle(color) }
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun XLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
