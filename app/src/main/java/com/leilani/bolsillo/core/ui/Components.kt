package com.leilani.bolsillo.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.designsystem.CategoryIcons
import com.leilani.bolsillo.core.designsystem.OverlineStyle
import com.leilani.bolsillo.core.money.Money
import com.leilani.bolsillo.core.time.DateTexts
import com.leilani.bolsillo.feature.movements.domain.MovementDetail
import com.leilani.bolsillo.feature.movements.domain.MovementType
import com.leilani.bolsillo.feature.movements.domain.ProfileFilter

@Composable
fun BolsilloCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Minimalismo empresarial: sin sombra; las tarjetas claras llevan un borde fino.
    val outlined = color == MaterialTheme.colorScheme.surface
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = color,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = if (outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = OverlineStyle,
        color = BolsilloTheme.colors.textSecondary,
        modifier = modifier.padding(bottom = 8.dp),
    )
}

@Composable
fun CategoryBadge(iconKey: String, color: Long, modifier: Modifier = Modifier, size: Int = 40) {
    val c = Color(color)
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.35).dp))
            .background(c.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(CategoryIcons.get(iconKey), contentDescription = null, tint = c, modifier = Modifier.size((size * 0.55).dp))
    }
}

@Composable
fun ColorDot(color: Color, modifier: Modifier = Modifier, size: Int = 10) {
    Box(modifier.size(size.dp).clip(CircleShape).background(color))
}

@Composable
/** Renglón de un movimiento (Design System: MovementItem). */
fun MovementItem(
    detail: MovementDetail,
    onClick: () -> Unit,
    showTime: Boolean = false,
    showDate: Boolean = true,
) {
    val m = detail.movement
    val colors = BolsilloTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(detail.icon, detail.color)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(detail.subcategoryName, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val meta = buildList {
                if (showTime) add(DateTexts.time(m.time))
                if (showDate) add(DateTexts.dayMonth(m.date))
                add(stringResource(m.paymentMethod.label))
                m.note?.let { add(it) }
            }.joinToString(" · ")
            Text(
                meta,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        val isIncome = m.type == MovementType.INCOME
        Text(
            text = (if (isIncome) "+" else "-") + Money.format(m.amountCents),
            style = MaterialTheme.typography.titleMedium,
            color = if (isIncome) colors.incomeText else colors.expenseText,
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ProfileSwitcher(selected: ProfileFilter, onSelect: (ProfileFilter) -> Unit, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        ProfileFilter.entries.forEachIndexed { i, f ->
            SegmentedButton(
                selected = f == selected,
                onClick = { onSelect(f) },
                shape = SegmentedButtonDefaults.itemShape(i, ProfileFilter.entries.size),
                label = { Text(stringResource(f.label), maxLines = 1) },
                icon = {},
            )
        }
    }
}

@Composable
fun LabeledAmount(label: String, cents: Long, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = BolsilloTheme.colors.textSecondary)
        Text(Money.format(cents), style = MaterialTheme.typography.titleLarge, color = color)
    }
}
