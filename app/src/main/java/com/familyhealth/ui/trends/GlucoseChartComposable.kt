package com.familyhealth.ui.trends

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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

private val mealContextColors = mapOf(
    "fasting"   to Color(0xFF5C6BC0),
    "pre_meal"  to Color(0xFF26A69A),
    "post_meal" to Color(0xFFEF5350),
    "random"    to Color(0xFFFFCA28),
    "bedtime"   to Color(0xFF8D6E63),
)

private val mealContextLabels = mapOf(
    "fasting"   to "Fasting",
    "pre_meal"  to "Pre-meal",
    "post_meal" to "Post-meal",
    "random"    to "Random",
    "bedtime"   to "Bedtime",
)

@Composable
fun GlucoseChartComposable(
    points: List<GlucoseTrendUiPoint>,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val availableContexts = remember(points) { points.map { it.mealContext }.distinct() }
    var visibleContexts by remember(availableContexts) { mutableStateOf(availableContexts.toSet()) }

    val filteredPoints = remember(points, visibleContexts) {
        points.filter { it.mealContext in visibleContexts }
    }

    val allDates = remember(filteredPoints) {
        filteredPoints.map { it.bucket }.distinct().sorted()
    }

    val density = LocalDensity.current
    val showLabels = filteredPoints.size <= 4
    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier) {
        // Meal context filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            availableContexts.forEach { ctx ->
                FilterChip(
                    selected = ctx in visibleContexts,
                    onClick = {
                        visibleContexts = if (ctx in visibleContexts) {
                            if (visibleContexts.size > 1) visibleContexts - ctx else visibleContexts
                        } else {
                            visibleContexts + ctx
                        }
                    },
                    label = {
                        Text(mealContextLabels[ctx] ?: ctx, style = MaterialTheme.typography.labelSmall)
                    },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            GlucoseBandOverlay(Modifier.fillMaxSize())

            if (filteredPoints.isNotEmpty()) {
                val allValues = filteredPoints.map { it.avgValue }
                val minY = (allValues.minOrNull() ?: 70.0) - 10.0
                val maxY = (allValues.maxOrNull() ?: 200.0) + 10.0

                Canvas(Modifier.fillMaxSize()) {
                    val n = allDates.size
                    if (n == 0) return@Canvas

                    val padH   = with(density) { 24.dp.toPx() }
                    val padTop = with(density) { 20.dp.toPx() }
                    val padBot = with(density) { 12.dp.toPx() }
                    val chartW = size.width - padH * 2
                    val chartH = size.height - padTop - padBot
                    val range  = (maxY - minY).coerceAtLeast(10.0)
                    val dotR   = with(density) { 5.dp.toPx() }
                    val outR   = with(density) { 7.dp.toPx() }
                    val stroke = with(density) { 2.dp.toPx() }
                    val labelGap = with(density) { 3.dp.toPx() }

                    fun xOfDate(date: String): Float {
                        val idx = allDates.indexOf(date)
                        return if (n == 1) size.width / 2f
                        else padH + idx.toFloat() / (n - 1) * chartW
                    }
                    fun yOf(v: Double): Float =
                        padTop + chartH * (1f - ((v - minY) / range).toFloat())

                    visibleContexts.forEach { ctx ->
                        val color = mealContextColors[ctx] ?: Color.Gray
                        val ctxPoints = filteredPoints
                            .filter { it.mealContext == ctx }
                            .sortedBy { it.bucket }

                        // Lines
                        if (ctxPoints.size > 1) {
                            for (i in 0 until ctxPoints.size - 1) {
                                drawLine(
                                    color.copy(alpha = 0.85f),
                                    Offset(xOfDate(ctxPoints[i].bucket), yOf(ctxPoints[i].avgValue)),
                                    Offset(xOfDate(ctxPoints[i + 1].bucket), yOf(ctxPoints[i + 1].avgValue)),
                                    stroke,
                                )
                            }
                        }

                        // Dots + value labels
                        val labelStyle = TextStyle(fontSize = 10.sp, color = color)
                        ctxPoints.forEach { pt ->
                            val x = xOfDate(pt.bucket)
                            val y = yOf(pt.avgValue)
                            drawCircle(Color.White, outR, Offset(x, y))
                            drawCircle(color, dotR, Offset(x, y))
                            if (showLabels) {
                                val measured = textMeasurer.measure("${pt.avgValue.toInt()}", labelStyle)
                                drawText(measured, topLeft = Offset(
                                    x - measured.size.width / 2f,
                                    y - outR - labelGap - measured.size.height,
                                ))
                            }
                        }
                    }
                }
            }
        }

        // X-axis date labels
        Spacer(Modifier.height(4.dp))
        when (allDates.size) {
            0 -> Unit
            1 -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(allDates[0], style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(allDates.first(), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (allDates.size >= 5) {
                    Text(allDates[allDates.size / 2], style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(allDates.last(), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(4.dp))
        // Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            visibleContexts.forEach { ctx ->
                val color = mealContextColors[ctx] ?: Color.Gray
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(8.dp)) { drawCircle(color) }
                    Spacer(Modifier.width(4.dp))
                    Text(mealContextLabels[ctx] ?: ctx, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun GlucoseBandOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val h = size.height; val w = size.width
        fun mgdlToY(mgdl: Float): Float {
            val lo = 40f; val hi = 300f
            return h * (1f - (mgdl - lo) / (hi - lo))
        }
        drawRect(ClinicalColors.GlucoseTarget.copy(alpha = 0.08f),
            Offset(0f, mgdlToY(99f)), Size(w, mgdlToY(70f) - mgdlToY(99f)))
        drawRect(ClinicalColors.GlucosePreDiab.copy(alpha = 0.09f),
            Offset(0f, mgdlToY(125f)), Size(w, mgdlToY(99f) - mgdlToY(125f)))
        drawRect(ClinicalColors.GlucoseDiabetic.copy(alpha = 0.07f),
            Offset(0f, 0f), Size(w, mgdlToY(125f)))
    }
}
