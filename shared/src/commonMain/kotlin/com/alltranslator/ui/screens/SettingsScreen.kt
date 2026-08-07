package com.alltranslator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alltranslator.domain.TranslationMode
import com.alltranslator.presentation.settings.SettingsViewModel
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.StitchScreenTitle
import com.alltranslator.ui.components.StitchSectionCard
import com.alltranslator.ui.components.StitchSettingsRow
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.domain.AppThemeMode
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = true,
        ) {
            StitchScreenTitle("Settings")

            StitchSectionCard(title = "Appearance") {
                Text(
                    "Choose dark, light (white), or match your device theme.",
                    style = StitchType.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppThemeMode.entries.forEach { theme ->
                        FilterChip(
                            selected = state.themeMode == theme,
                            onClick = { viewModel.setThemeMode(theme) },
                            label = {
                                Text(
                                    when (theme) {
                                        AppThemeMode.Dark -> "Dark"
                                        AppThemeMode.Light -> "Light"
                                        AppThemeMode.System -> "System"
                                    },
                                )
                            },
                            leadingIcon = when (theme) {
                                AppThemeMode.Dark -> {
                                    { androidx.compose.material3.Icon(Icons.Default.DarkMode, contentDescription = null) }
                                }
                                AppThemeMode.Light -> {
                                    { androidx.compose.material3.Icon(Icons.Default.LightMode, contentDescription = null) }
                                }
                                AppThemeMode.System -> {
                                    { androidx.compose.material3.Icon(Icons.Default.PhoneAndroid, contentDescription = null) }
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }

            StitchSectionCard(title = "Translation") {
                Text(
                    "Default translation mode for new sessions.",
                    style = StitchType.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TranslationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { viewModel.setMode(mode) },
                            label = { Text(mode.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                        )
                    }
                }
            }

            StitchSectionCard(title = "Data & storage") {
                StitchSettingsRow(
                    title = "Use mobile data",
                    subtitle = "Download offline packs on cellular when enabled.",
                    icon = Icons.Default.CloudDownload,
                    trailing = {
                        Switch(
                            checked = state.allowMobileDataDownloads,
                            onCheckedChange = viewModel::setMobileDataDownloads,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    },
                )
            }

            StitchSectionCard(title = "More") {
                StitchSettingsRow(
                    title = "Open navigation menu",
                    subtitle = "About, Terms, Dictionary, and Offline languages are in the side menu.",
                    icon = Icons.Default.Translate,
                )
            }
        }
    }
}
