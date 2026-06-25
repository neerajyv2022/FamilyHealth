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
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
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

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(filteredPoints) {
        val byContext = filteredPoints.groupBy { it.mealContext }
        modelProducer.runTransaction {
            lineSeries {
                byContext.values.forEach { ctxPoints ->
                    val sorted = ctxPoints.sortedBy { it.bucket }
                    series(
                        x = sorted.indices.map { it + 1 },
                        y = sorted.map { it.avgValue },
                    )
                }
            }
        }
    }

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
                        Text(
                            mealContextLabels[ctx] ?: ctx,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(Modifier.height(200.dp).fillMaxWidth()) {
            GlucoseBandOverlay(Modifier.fillMaxSize())

            if (filteredPoints.isNotEmpty()) {
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(),
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier.fillMaxSize(),
                )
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
        val h = size.height
        val w = size.width

        fun mgdlToY(mgdl: Float): Float {
            val min = 40f; val max = 300f
            return h * (1f - (mgdl - min) / (max - min))
        }

        // Target band 70–99 (green)
        drawRect(
            color = ClinicalColors.GlucoseTarget.copy(alpha = 0.08f),
            topLeft = Offset(0f, mgdlToY(99f)),
            size = Size(w, mgdlToY(70f) - mgdlToY(99f)),
        )
        // Pre-diabetic 100–125 (yellow)
        drawRect(
            color = ClinicalColors.GlucosePreDiab.copy(alpha = 0.09f),
            topLeft = Offset(0f, mgdlToY(125f)),
            size = Size(w, mgdlToY(99f) - mgdlToY(125f)),
        )
        // Diabetic >= 126 (red tint above)
        drawRect(
            color = ClinicalColors.GlucoseDiabetic.copy(alpha = 0.07f),
            topLeft = Offset(0f, 0f),
            size = Size(w, mgdlToY(125f)),
        )
    }
}
