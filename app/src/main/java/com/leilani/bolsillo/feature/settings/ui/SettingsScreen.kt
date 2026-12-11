package com.leilani.bolsillo.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.leilani.bolsillo.BuildConfigInfo
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.ui.BolsilloCard

@Composable
fun SettingsScreen(contentPadding: PaddingValues, onOpenCategories: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(contentPadding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
        BolsilloCard {
            Row(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onOpenCategories).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Category, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_categories), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.settings_categories_desc), style = MaterialTheme.typography.bodySmall, color = BolsilloTheme.colors.textSecondary)
                }
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
            }
        }
        Text(
            stringResource(R.string.settings_version, BuildConfigInfo.versionName()),
            style = MaterialTheme.typography.bodySmall,
            color = BolsilloTheme.colors.textSecondary,
        )
    }
}
