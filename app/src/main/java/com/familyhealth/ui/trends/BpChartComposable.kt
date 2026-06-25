package com.familyhealth.ui.trends

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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

@Composable
fun BpChartComposable(
    points: List<BpTrendUiPoint>,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(points) {
        modelProducer.runTransaction {
            lineSeries {
                series(
                    x = points.indices.map { it + 1 },
                    y = points.map { it.avgSystolic },
                )
                series(
                    x = points.indices.map { it + 1 },
                    y = points.map { it.avgDiastolic },
                )
            }
        }
    }

    Column(modifier = modifier) {
        // Clinical band legend
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            BandLegendDot(color = ClinicalColors.BpNormal, label = "Normal")
            BandLegendDot(color = ClinicalColors.BpElevated, label = "Elevated")
            BandLegendDot(color = ClinicalColors.BpStage1, label = "Stage 1")
            BandLegendDot(color = ClinicalColors.BpStage2, label = "Stage 2")
        }

        Box(Modifier.height(200.dp).fillMaxWidth()) {
            // Draw clinical band overlay behind the chart
            BpBandOverlay(Modifier.fillMaxSize())

            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(),
                ),
                modelProducer = modelProducer,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Systolic (red)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC0392B))
            Text("Diastolic (blue)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2980B9))
        }
    }
}

@Composable
private fun BpBandOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val h = size.height
        val w = size.width

        // Map mmHg range 60–200 to canvas coordinates (top = high)
        fun mmhgToY(mmhg: Float): Float {
            val min = 60f; val max = 200f
            return h * (1f - (mmhg - min) / (max - min))
        }

        // Normal band (< 120): bottom of canvas to 120
        drawRect(
            color = ClinicalColors.BpNormal.copy(alpha = 0.07f),
            topLeft = Offset(0f, mmhgToY(120f)),
            size = Size(w, h - mmhgToY(120f)),
        )
        // Elevated band (120–129)
        drawRect(
            color = ClinicalColors.BpElevated.copy(alpha = 0.08f),
            topLeft = Offset(0f, mmhgToY(129f)),
            size = Size(w, mmhgToY(120f) - mmhgToY(129f)),
        )
        // Stage 1 band (130–139)
        drawRect(
            color = ClinicalColors.BpStage1.copy(alpha = 0.10f),
            topLeft = Offset(0f, mmhgToY(139f)),
            size = Size(w, mmhgToY(129f) - mmhgToY(139f)),
        )
        // Stage 2 band (140–180)
        drawRect(
            color = ClinicalColors.BpStage2.copy(alpha = 0.10f),
            topLeft = Offset(0f, mmhgToY(180f)),
            size = Size(w, mmhgToY(139f) - mmhgToY(180f)),
        )
    }
}

@Composable
private fun BandLegendDot(color: Color, label: String) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Canvas(Modifier.size(8.dp)) {
            drawCircle(color = color)
        }
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
