package com.leilani.bolsillo.feature.reports.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.leilani.bolsillo.core.money.Money
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent

/** Formatea el eje Y (en pesos) de forma compacta: $1.2k */
private val PesosAxisFormatter = CartesianValueFormatter { _, value, _ ->
    val pesos = value
    when {
        pesos >= 1_000_000 -> "$" + String.format(java.util.Locale.US, "%.1fM", pesos / 1_000_000)
        pesos >= 1_000 -> "$" + String.format(java.util.Locale.US, "%.1fk", pesos / 1_000)
        else -> Money.formatShort((pesos * 100).toLong())
    }
}

private fun labelsFormatter(labels: List<String>) = CartesianValueFormatter { _, x, _ ->
    labels.getOrElse(x.toInt()) { "" }
}

/** Barras agrupadas de ingresos y egresos. Valores en centavos. */
@Composable
fun IncomeExpenseColumns(
    labels: List<String>,
    incomeCents: List<Long>,
    expenseCents: List<Long>,
    incomeColor: Color,
    expenseColor: Color,
    modifier: Modifier = Modifier,
) {
    val producer = remember { CartesianChartModelProducer() }
    LaunchedEffect(labels, incomeCents, expenseCents) {
        producer.runTransaction {
            columnModel {
                series(incomeCents.map { it / 100.0 })
                series(expenseCents.map { it / 100.0 })
            }
        }
    }
    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberColumnCartesianLayer(
                ColumnCartesianLayer.ColumnProvider.series(
                    rememberLineComponent(fill = Fill(incomeColor), thickness = 10.dp),
                    rememberLineComponent(fill = Fill(expenseColor), thickness = 10.dp),
                ),
            ),
            startAxis = VerticalAxis.rememberStart(valueFormatter = PesosAxisFormatter),
            bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = remember(labels) { labelsFormatter(labels) }, guideline = null),
        ),
        modelProducer = producer,
        modifier = modifier.fillMaxWidth().height(200.dp),
        scrollState = rememberVicoScrollState(scrollEnabled = false),
    )
}

/** Líneas de ingresos y egresos por mes. Valores en centavos. */
@Composable
fun IncomeExpenseLines(
    labels: List<String>,
    incomeCents: List<Long>,
    expenseCents: List<Long>,
    incomeColor: Color,
    expenseColor: Color,
    modifier: Modifier = Modifier,
) {
    val producer = remember { CartesianChartModelProducer() }
    LaunchedEffect(labels, incomeCents, expenseCents) {
        producer.runTransaction {
            lineModel {
                series(incomeCents.map { it / 100.0 })
                series(expenseCents.map { it / 100.0 })
            }
        }
    }
    val lines = listOf(incomeColor, expenseColor).map { color ->
        LineCartesianLayer.rememberLine(
            fill = LineCartesianLayer.LineFill.single(Fill(color)),
            areaFill = null,
            pointProvider = LineCartesianLayer.PointProvider.single(
                LineCartesianLayer.Point(rememberShapeComponent(Fill(color), CircleShape)),
            ),
        )
    }
    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(LineCartesianLayer.LineProvider.series(lines)),
            startAxis = VerticalAxis.rememberStart(valueFormatter = PesosAxisFormatter),
            bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = remember(labels) { labelsFormatter(labels) }, guideline = null),
        ),
        modelProducer = producer,
        modifier = modifier.fillMaxWidth().height(220.dp),
        scrollState = rememberVicoScrollState(scrollEnabled = false),
    )
}
