package com.alltranslator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.alltranslator.presentation.languages.LanguagePackItem
import com.alltranslator.presentation.languages.LanguagePacksViewModel
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.StitchScreenTitle
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.ui.components.StitchSettingsRow
import com.alltranslator.ui.theme.StitchColors
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LanguagePacksScreen(
    viewModel: LanguagePacksViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val downloaded = state.items.filter { it.isDownloaded || it.isDownloading }
    val available = state.items.filter {
        !it.isDownloaded && !it.isDownloading &&
            (state.filter.isBlank() || it.language.name.contains(state.filter, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = false,
        ) {
            StitchScreenTitle("Offline languages")
            Text(
                "Download packs for text translation without internet.",
                style = StitchType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StitchSettingsRow(
                title = "Use mobile data",
                subtitle = "Allow downloads on cellular",
                icon = Icons.Default.CloudDownload,
                trailing = {
                    Switch(
                        checked = state.allowMobileData,
                        onCheckedChange = viewModel::setAllowMobileData,
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    )
                },
            )
            OutlinedTextField(
                value = state.filter,
                onValueChange = viewModel::setFilter,
                modifier = Modifier.fillMaxWidth(),
                textStyle = StitchType.textField,
                placeholder = { Text("Search languages", style = StitchType.bodySecondary) },
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = StitchColors.BorderSubtle),
                singleLine = true,
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = StitchDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (downloaded.isNotEmpty()) {
                item {
                    Text("DOWNLOADED", style = StitchType.sectionLabel, color = MaterialTheme.colorScheme.outline)
                }
                items(downloaded, key = { "d-${it.language.code}" }) { item ->
                    PackRow(item, viewModel)
                }
            }
            item {
                Text(
                    "AVAILABLE",
                    style = StitchType.sectionLabel,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            items(available, key = { it.language.code }) { item ->
                PackRow(item, viewModel)
            }
            item { Spacer(modifier = Modifier.navigationBarsPadding().height(16.dp)) }
        }
    }
}

@Composable
private fun PackRow(
    item: LanguagePackItem,
    viewModel: LanguagePacksViewModel,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, StitchColors.BorderSubtle, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(item.language.displayLabel, style = StitchType.listTitle)
            Text(
                when {
                    item.isDownloaded -> "Downloaded"
                    item.isDownloading -> "Downloading…"
                    else -> "Tap GET to download"
                },
                style = StitchType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (item.isDownloading) {
                LinearProgressIndicator(
                    progress = { item.progress },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
            item.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = StitchType.caption) }
        }
        if (!item.isDownloaded && !item.isDownloading) {
            TextButton(onClick = { viewModel.download(item.language.code) }) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("GET", style = StitchType.chip, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
