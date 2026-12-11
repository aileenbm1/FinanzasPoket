package com.leilani.bolsillo.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.pie.PieChart
import com.patrykandpatrick.vico.compose.pie.PieChartHost
import com.patrykandpatrick.vico.compose.pie.PieSize
import com.patrykandpatrick.vico.compose.pie.data.PieChartModelProducer
import com.patrykandpatrick.vico.compose.pie.data.pieModel
import com.patrykandpatrick.vico.compose.pie.rememberPieChart
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.money.Money
import kotlin.math.roundToInt

data class DonutSlice(val label: String, val cents: Long, val fraction: Float, val color: Color)

/** Dona de egresos por categoría con leyenda. Máximo 6 rebanadas (el resto va en "Otras"). */
@Composable
fun DonutWithLegend(slices: List<DonutSlice>, totalCents: Long, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(132.dp)
                .semantics { contentDescription = slices.joinToString { "${it.label} ${(it.fraction * 100).roundToInt()}%" } },
            contentAlignment = Alignment.Center,
        ) {
            VicoDonut(slices, track)
            Text(Money.formatShort(totalCents), style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ColorDot(s.color)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        s.label,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${(s.fraction * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = BolsilloTheme.colors.textSecondary,
                    )
                }
            }
        }
    }
}

/** Dona dibujada con Vico. */
@Composable
private fun VicoDonut(slices: List<DonutSlice>, track: Color) {
    val producer = remember { PieChartModelProducer() }
    LaunchedEffect(slices) {
        producer.runTransaction {
            pieModel { if (slices.isEmpty()) series(1) else series(slices.map { it.cents }) }
        }
    }
    val sliceStyles = remember(slices, track) {
        val colors = if (slices.isEmpty()) listOf(track) else slices.map { it.color }
        PieChart.SliceProvider.series(colors.map { PieChart.Slice(fill = Fill(it)) })
    }
    PieChartHost(
        chart = rememberPieChart(
            sliceProvider = sliceStyles,
            spacing = 2.dp,
            innerSize = PieSize.Inner.fixed(96.dp),
        ),
        modelProducer = producer,
        modifier = Modifier.size(132.dp),
        chartAreaHeight = 132.dp,
    )
}
