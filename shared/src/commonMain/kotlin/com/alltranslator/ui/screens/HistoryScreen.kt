package com.alltranslator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alltranslator.presentation.history.HistoryViewModel
import com.alltranslator.ui.components.RecentHistoryCard
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.StitchScreenTitle
import com.alltranslator.ui.theme.StitchType
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HistoryScreen(
    onOpenEntry: (source: String, translated: String) -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val entries by viewModel.entries.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = false,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StitchScreenTitle("History")
                if (entries.isNotEmpty()) {
                    TextButton(onClick = viewModel::clearAll) {
                        Text("Clear all", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }

            if (entries.isEmpty()) {
                Text(
                    "No translations yet",
                    style = StitchType.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = StitchDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(entries, key = { it.id }) { entry ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RecentHistoryCard(
                        sourceText = entry.sourceText,
                        translatedText = entry.translatedText,
                        sourceCode = entry.sourceLanguageCode,
                        targetCode = entry.targetLanguageCode,
                        onClick = { onOpenEntry(entry.sourceText, entry.translatedText) },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { viewModel.delete(entry.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(StitchDimens.BottomNavClearance + StitchDimens.SafeContentTop)) }
        }
    }
}
