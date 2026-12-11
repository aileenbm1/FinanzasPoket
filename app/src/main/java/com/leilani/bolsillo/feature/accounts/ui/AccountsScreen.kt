package com.leilani.bolsillo.feature.accounts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.designsystem.BolsilloTheme
import com.leilani.bolsillo.core.ui.BolsilloCard

/** Placeholder hasta la Fase 2. */
@Composable
fun AccountsScreen(contentPadding: PaddingValues) {
    Column(
        Modifier.fillMaxSize().padding(contentPadding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.accounts_title), style = MaterialTheme.typography.headlineMedium)
        BolsilloCard(color = BolsilloTheme.colors.infoSoft) {
            Text(stringResource(R.string.accounts_placeholder), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
