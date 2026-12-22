package com.leilani.bolsillo.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.designsystem.AmountStyle
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.designsystem.Manrope
import com.leilani.bolsillo.core.designsystem.OverlineStyle
import com.leilani.bolsillo.core.money.Money

/*
 * Design System Executive Premium.
 * Componentes base que todas las pantallas reutilizan; los colores y tipos salen solo de BolsilloTheme.
 */

/** Tarjeta principal oscura (Midnight Navy) con una línea fina dorada arriba. Para saldos y posiciones. */
@Composable
fun BalanceCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BolsilloTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.darkCard,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(2.dp).background(colors.accent.copy(alpha = 0.85f)))
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), content = content)
        }
    }
}

/** Encabezado estándar de una BalanceCard: etiqueta en mayúsculas y monto grande. */
@Composable
fun BalanceHeadline(label: String, cents: Long) {
    val colors = BolsilloTheme.colors
    Text(label.uppercase(), style = OverlineStyle, color = colors.onDarkCardSecondary)
    Spacer(Modifier.height(6.dp))
    Text(Money.format(cents), style = AmountStyle, color = colors.onDarkCard)
}

/** Indicador financiero en tarjeta clara: etiqueta, monto y una nota opcional (ej. variación). */
@Composable
fun FinancialCard(
    label: String,
    cents: Long,
    modifier: Modifier = Modifier,
    amountColor: Color = MaterialTheme.colorScheme.onSurface,
    caption: String? = null,
    captionColor: Color = BolsilloTheme.colors.textSecondary,
) {
    BolsilloCard(modifier) {
        Text(label.uppercase(), style = OverlineStyle, color = BolsilloTheme.colors.textSecondary)
        Spacer(Modifier.height(6.dp))
        Text(Money.format(cents), style = MaterialTheme.typography.titleLarge, color = amountColor)
        caption?.let {
            Spacer(Modifier.height(2.dp))
            Text(it, style = MaterialTheme.typography.labelSmall, color = captionColor)
        }
    }
}

/** Estado vacío: icono lineal discreto y un texto corto. */
@Composable
fun EmptyState(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
) {
    val colors = BolsilloTheme.colors
    Column(
        modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(22.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary, textAlign = TextAlign.Center)
    }
}

/** Estado de carga centrado. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(28.dp), color = BolsilloTheme.colors.accent)
    }
}

/** Confirmación antes de una acción delicada (eliminar, castigar, etc.). */
@Composable
fun ConfirmationDialog(
    title: String,
    text: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmLabel: String = stringResource(R.string.ok),
    destructive: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) BolsilloTheme.colors.expense else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
        shape = MaterialTheme.shapes.large,
    )
}

enum class AlertKind { INFO, SUCCESS, WARNING, DANGER }

/** Aviso en línea con barra lateral de color; sin fondos saturados. */
@Composable
fun AlertBanner(text: String, kind: AlertKind = AlertKind.INFO, modifier: Modifier = Modifier) {
    val colors = BolsilloTheme.colors
    val (accent, soft, icon) = when (kind) {
        AlertKind.INFO -> Triple(colors.info, colors.infoSoft, Icons.Outlined.Info)
        AlertKind.SUCCESS -> Triple(colors.incomeText, colors.incomeSoft, Icons.Outlined.CheckCircle)
        AlertKind.WARNING -> Triple(colors.accentText, colors.accentSoft, Icons.Outlined.WarningAmber)
        AlertKind.DANGER -> Triple(colors.expenseText, colors.expenseSoft, Icons.Outlined.ErrorOutline)
    }
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(MaterialTheme.shapes.medium)
            .background(soft)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(3.dp).fillMaxHeight().background(accent))
        Spacer(Modifier.width(12.dp))
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).padding(vertical = 12.dp).padding(end = 12.dp),
        )
    }
}

/** Marca: BOLSILLO LIGERO con el descriptor FINANCIAL MANAGEMENT en dorado. */
@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    val colors = BolsilloTheme.colors
    Row(modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 3.dp, height = 30.dp).background(colors.accent))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                stringResource(R.string.brand_name),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(stringResource(R.string.brand_descriptor), style = OverlineStyle, color = colors.accentText)
        }
    }
}
