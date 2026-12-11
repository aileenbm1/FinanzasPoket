package com.leilani.bolsillo.core.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.time.DateTexts
import com.leilani.bolsillo.core.time.Period
import com.leilani.bolsillo.core.time.PeriodType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Título del periodo con "Hoy"/"Ayer" para días. */
@Composable
fun periodTitle(period: Period, today: LocalDate): String = when {
    period.type == PeriodType.DAY && period.start == today -> stringResource(R.string.period_today)
    period.type == PeriodType.DAY && period.start == today.minusDays(1) -> stringResource(R.string.period_yesterday)
    else -> DateTexts.periodTitle(period)
}

/** Detecta deslizamientos horizontales: izquierda = siguiente, derecha = anterior. */
fun Modifier.swipeToChangePeriod(onPrevious: () -> Unit, onNext: () -> Unit): Modifier = pointerInput(Unit) {
    var total = 0f
    val threshold = 80.dp.toPx()
    detectHorizontalDragGestures(
        onDragStart = { total = 0f },
        onDragEnd = {
            if (total > threshold) onPrevious() else if (total < -threshold) onNext()
            total = 0f
        },
        onHorizontalDrag = { _, dx -> total += dx },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodHeader(
    period: Period,
    today: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTypeChange: (PeriodType) -> Unit,
    onCustomRange: (LocalDate, LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    types: List<PeriodType> = PeriodType.entries,
) {
    var showRangePicker by remember { mutableStateOf(false) }

    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, stringResource(R.string.period_previous))
            }
            Text(
                text = periodTitle(period, today),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            IconButton(onClick = onNext) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, stringResource(R.string.period_next))
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            types.forEach { type ->
                FilterChip(
                    selected = period.type == type,
                    onClick = { if (type == PeriodType.CUSTOM) showRangePicker = true else onTypeChange(type) },
                    label = { Text(stringResource(type.label)) },
                    shape = MaterialTheme.shapes.small,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                )
            }
        }
    }

    if (showRangePicker) {
        val state = rememberDateRangePickerState(
            initialSelectedStartDateMillis = period.start.toUtcMillis(),
            initialSelectedEndDateMillis = period.end.toUtcMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedStartDateMillis != null,
                    onClick = {
                        val start = state.selectedStartDateMillis!!.toLocalDate()
                        val end = state.selectedEndDateMillis?.toLocalDate() ?: start
                        onCustomRange(start, end)
                        showRangePicker = false
                    },
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { showRangePicker = false }) { Text(stringResource(R.string.cancel)) } },
        ) {
            DateRangePicker(state = state, title = { Text(stringResource(R.string.period_pick_range), Modifier.fillMaxWidth()) }, modifier = Modifier.weight(1f))
        }
    }
}

/** Los date pickers de Material trabajan en milisegundos UTC a medianoche. */
fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
