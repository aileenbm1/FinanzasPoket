package com.leilani.bolsillo.feature.reports.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.money.Money
import com.leilani.bolsillo.core.time.DateTexts
import com.leilani.bolsillo.core.time.Period
import com.leilani.bolsillo.core.time.PeriodType
import com.leilani.bolsillo.core.ui.BolsilloCard
import com.leilani.bolsillo.core.ui.DonutWithLegend
import com.leilani.bolsillo.core.ui.EmptyMessage
import com.leilani.bolsillo.core.ui.LabeledAmount
import com.leilani.bolsillo.core.ui.MovementRow
import com.leilani.bolsillo.core.ui.PeriodHeader
import com.leilani.bolsillo.core.ui.ProfileSelector
import com.leilani.bolsillo.core.ui.SectionTitle
import com.leilani.bolsillo.core.ui.swipeToChangePeriod
import com.leilani.bolsillo.feature.movements.domain.MovementDetail
import com.leilani.bolsillo.feature.reports.domain.PeriodTotalsCalculator
import com.leilani.bolsillo.feature.reports.domain.Totals
import java.time.DayOfWeek
import java.time.YearMonth

@Composable
fun ReportsScreen(
    contentPadding: PaddingValues,
    onMovementClick: (Long) -> Unit,
    viewModel: ReportsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ps = viewModel.periodState
    val lines = remember(state.movements) { state.movements.toLines() }
    val totals = remember(lines, state.period) { PeriodTotalsCalculator.totals(lines, state.period) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().swipeToChangePeriod(ps::previous, ps::next),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PeriodHeader(
                period = state.period,
                today = state.today,
                onPrevious = ps::previous,
                onNext = ps::next,
                onTypeChange = ps::setType,
                onCustomRange = ps::setCustom,
            )
        }
        item { ProfileSelector(state.profileFilter, viewModel::setProfileFilter) }
        item { TotalsCard(totals) }
        when (state.period.type) {
            PeriodType.DAY -> dayContent(state.movements, onMovementClick)
            PeriodType.WEEK -> item { Column { WeekContent(state.period, state.movements) } }
            PeriodType.MONTH -> item { Column { MonthContent(state.period, state.movements) } }
            PeriodType.YEAR -> item { Column { YearContent(state.period, state.movements) } }
            PeriodType.CUSTOM -> {
                item { CategoryDonutCard(state.period, state.movements) }
                dayContent(state.movements, onMovementClick, showDate = true)
            }
        }
    }
}

@Composable
private fun TotalsCard(totals: Totals) {
    val colors = BolsilloTheme.colors
    BolsilloCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledAmount(stringResource(R.string.home_income), totals.incomeCents, colors.incomeText, Modifier.weight(1f))
            LabeledAmount(stringResource(R.string.home_expense), totals.expenseCents, colors.expenseText, Modifier.weight(1f))
            LabeledAmount(stringResource(R.string.reports_balance), totals.balanceCents, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
        }
    }
}

private fun LazyListScope.dayContent(movements: List<MovementDetail>, onClick: (Long) -> Unit, showDate: Boolean = false) {
    if (movements.isEmpty()) {
        item { EmptyMessage(stringResource(R.string.home_empty)) }
        return
    }
    item { SectionTitle(stringResource(R.string.home_recent)) }
    items(movements, key = { it.movement.id }) { d ->
        MovementRow(d, onClick = { onClick(d.movement.id) }, showTime = true, showDate = showDate)
    }
}

@Composable
private fun WeekContent(period: Period, movements: List<MovementDetail>) {
    val colors = BolsilloTheme.colors
    val lines = remember(movements) { movements.toLines() }
    val byWeekday = remember(lines, period) { PeriodTotalsCalculator.byWeekday(lines, period) }
    val top = remember(lines, period) { PeriodTotalsCalculator.topExpenseDay(lines, period) }
    BolsilloCard {
        SectionTitle(stringResource(R.string.reports_by_day))
        if (byWeekday.values.all { it == Totals.ZERO }) {
            EmptyMessage(stringResource(R.string.home_empty))
        } else {
            IncomeExpenseColumns(
                labels = DayOfWeek.entries.indices.map { DateTexts.weekdayInitial(it) },
                incomeCents = byWeekday.values.map { it.incomeCents },
                expenseCents = byWeekday.values.map { it.expenseCents },
                incomeColor = colors.income,
                expenseColor = colors.expenseBar,
            )
        }
    }
    Spacer(Modifier.size(12.dp))
    BolsilloCard(color = colors.expenseSoft) {
        Text(stringResource(R.string.reports_top_day), style = MaterialTheme.typography.labelLarge, color = colors.expenseText)
        Text(
            top?.let { stringResource(R.string.reports_top_day_value, DateTexts.weekdayLong(it.date), Money.format(it.totals.expenseCents)) }
                ?: stringResource(R.string.reports_no_expenses_week),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun CategoryDonutCard(period: Period, movements: List<MovementDetail>) {
    val othersLabel = stringResource(R.string.home_others)
    val slices = remember(movements, period, othersLabel) { expenseSlices(movements, period, othersLabel) }
    BolsilloCard {
        SectionTitle(stringResource(R.string.home_expenses_by_category))
        if (slices.isEmpty()) {
            EmptyMessage(stringResource(R.string.home_no_expenses))
        } else {
            DonutWithLegend(slices, slices.sumOf { it.cents })
        }
    }
}

@Composable
private fun MonthContent(period: Period, movements: List<MovementDetail>) {
    val colors = BolsilloTheme.colors
    val lines = remember(movements) { movements.toLines() }
    val days = remember(lines, period) { PeriodTotalsCalculator.byDay(lines, period) }
    val max = days.maxOfOrNull { it.totals.expenseCents } ?: 0L
    val levels = listOf(
        MaterialTheme.colorScheme.surfaceVariant,
        colors.expenseSoft,
        colors.expenseBar.copy(alpha = 0.55f),
        colors.expenseBar,
        colors.expense,
    )
    BolsilloCard {
        SectionTitle(stringResource(R.string.reports_calendar))
        Row(Modifier.fillMaxWidth()) {
            (0 until 7).forEach {
                Text(
                    DateTexts.weekdayInitial(it),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.size(4.dp))
        val leading = period.start.dayOfWeek.value - 1
        val cells: List<Int?> = List(leading) { null } + days.indices.toList()
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { idx ->
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (idx != null) {
                            val day = days[idx]
                            val level = PeriodTotalsCalculator.intensityLevel(day.totals.expenseCents, max)
                            Box(
                                Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(levels[level]),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    day.date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (level >= 3) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Spacer(Modifier.size(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.reports_less), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Spacer(Modifier.width(6.dp))
            levels.forEach { c ->
                Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(c))
                Spacer(Modifier.width(3.dp))
            }
            Spacer(Modifier.width(3.dp))
            Text(stringResource(R.string.reports_more), style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        }
    }
    Spacer(Modifier.size(12.dp))
    CategoryDonutCard(period, movements)
}

@Composable
private fun YearContent(period: Period, movements: List<MovementDetail>) {
    val colors = BolsilloTheme.colors
    val lines = remember(movements) { movements.toLines() }
    val months = remember(lines, period) { PeriodTotalsCalculator.byMonth(lines, period.start.year) }
    val bestWorst = remember(months) { PeriodTotalsCalculator.bestAndWorstMonth(months) }
    BolsilloCard {
        if (bestWorst == null) {
            EmptyMessage(stringResource(R.string.reports_no_data_year))
        } else {
            IncomeExpenseLines(
                labels = months.map { DateTexts.monthShort(it.month).take(3) },
                incomeCents = months.map { it.totals.incomeCents },
                expenseCents = months.map { it.totals.expenseCents },
                incomeColor = colors.income,
                expenseColor = colors.expenseBar,
            )
        }
    }
    if (bestWorst != null) {
        Spacer(Modifier.size(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MonthHighlight(stringResource(R.string.reports_best_month), bestWorst.first.month, bestWorst.first.totals, colors.incomeSoft, colors.incomeText, Modifier.weight(1f))
            MonthHighlight(stringResource(R.string.reports_worst_month), bestWorst.second.month, bestWorst.second.totals, colors.expenseSoft, colors.expenseText, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MonthHighlight(title: String, month: YearMonth, totals: Totals, bg: Color, fg: Color, modifier: Modifier) {
    Column(modifier) {
        BolsilloCard(color = bg) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = fg)
            Text(DateTexts.monthName(month), style = MaterialTheme.typography.titleLarge)
            Text(Money.format(totals.balanceCents, withSign = true), style = MaterialTheme.typography.bodyMedium, color = fg)
        }
    }
}
