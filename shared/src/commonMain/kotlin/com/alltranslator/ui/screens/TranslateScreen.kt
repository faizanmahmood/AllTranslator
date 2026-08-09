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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.alltranslator.domain.TranslationMode
import com.alltranslator.platform.CameraLauncher
import com.alltranslator.presentation.history.HistoryViewModel
import com.alltranslator.presentation.translator.TranslatorViewModel
import com.alltranslator.presentation.translator.TranslatorViewModel.Companion.SPEAK_SOURCE_KEY
import com.alltranslator.presentation.translator.TranslatorViewModel.Companion.SPEAK_TRANSLATION_KEY
import com.alltranslator.ui.components.GlassCard
import com.alltranslator.ui.components.GradientPrimaryButton
import com.alltranslator.ui.components.LanguageBar
import com.alltranslator.ui.components.LanguagePickerDialog
import com.alltranslator.ui.components.QuickActionTile
import com.alltranslator.ui.components.RecentHistoryCard
import com.alltranslator.ui.components.SpeakButton
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.StitchLanguageBarDivider
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.VoiceInputButton
import com.alltranslator.ui.theme.StitchColors
import com.alltranslator.ui.theme.StitchType
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TranslateScreen(
    viewModel: TranslatorViewModel = koinViewModel(),
    historyViewModel: HistoryViewModel = koinViewModel(),
    onNavigateToChat: () -> Unit = {},
    onNavigateToCamera: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToDictionary: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val historyEntries by historyViewModel.entries.collectAsState()
    val scrollState = rememberScrollState()
    var showSourcePicker by remember { mutableStateOf(false) }
    var showTargetPicker by remember { mutableStateOf(false) }

    if (showSourcePicker) {
        LanguagePickerDialog(
            title = "Source language",
            selected = state.sourceLanguage,
            onDismiss = { showSourcePicker = false },
            onSelected = viewModel::setSourceLanguage,
        )
    }
    if (showTargetPicker) {
        LanguagePickerDialog(
            title = "Target language",
            selected = state.targetLanguage,
            onDismiss = { showTargetPicker = false },
            onSelected = viewModel::setTargetLanguage,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = false,
            bottomNavClearance = true,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (state.mode == TranslationMode.Offline) "Offline" else "Online",
                        style = StitchType.caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TranslationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { viewModel.setMode(mode) },
                            label = { Text(mode.name, style = StitchType.chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }

            GlassCard {
                LanguageBar(
                    source = state.sourceLanguage,
                    target = state.targetLanguage,
                    onSourceClick = { showSourcePicker = true },
                    onTargetClick = { showTargetPicker = true },
                    onSwap = viewModel::swapLanguages,
                )
                StitchLanguageBarDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.3f))
                        .padding(16.dp),
                ) {
                    OutlinedTextField(
                        value = state.sourceText,
                        onValueChange = viewModel::onSourceTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Enter text to translate…",
                                style = StitchType.bodySecondary,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        },
                        minLines = 4,
                        textStyle = StitchType.textField,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = StitchColors.BorderSubtle,
                            focusedContainerColor = StitchColors.Surface.copy(alpha = 0f),
                            unfocusedContainerColor = StitchColors.Surface.copy(alpha = 0f),
                        ),
                        trailingIcon = {
                            if (state.sourceText.isNotEmpty()) {
                                IconButton(onClick = viewModel::clear) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row {
                            VoiceInputButton(
                                isListening = state.isListening,
                                onClick = viewModel::startVoiceInput,
                            )
                            IconButton(onClick = { /* copy source */ }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy source")
                            }
                            IconButton(onClick = { CameraLauncher.requestCapture() }) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Camera")
                            }
                            IconButton(onClick = { CameraLauncher.requestGallery() }) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery")
                            }
                            SpeakButton(
                                isSpeaking = state.speakingKey == SPEAK_SOURCE_KEY,
                                onClick = viewModel::speakSource,
                                contentDescription = "Speak source",
                            )
                        }
                        Text(
                            "${state.sourceText.length} / 5000",
                            style = StitchType.caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
                }

                if (state.translatedText.isNotBlank()) {
                    StitchLanguageBarDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Translation", style = StitchType.sectionTitle, color = MaterialTheme.colorScheme.secondary)
                            SpeakButton(
                                isSpeaking = state.speakingKey == SPEAK_TRANSLATION_KEY,
                                onClick = viewModel::speakTranslation,
                                contentDescription = "Speak translation",
                            )
                        }
                        Text(state.translatedText, style = StitchType.body)
                    }
                }
            }

            if (state.isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Translating…", color = MaterialTheme.colorScheme.primary)
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.statusMessage?.let {
                Text(it, style = StitchType.caption, color = MaterialTheme.colorScheme.secondary)
            }
            if (state.speakingKey != null && !state.isListening) {
                Text("Speaking…", style = StitchType.caption, color = MaterialTheme.colorScheme.primary)
            }

            GradientPrimaryButton(
                text = when {
                    state.isLoading -> "Translating…"
                    state.isListening -> "Listening…"
                    else -> "Translate"
                },
                onClick = viewModel::translate,
                enabled = !state.isLoading && !state.isListening,
                leadingIcon = Icons.Default.Translate,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StitchDimens.CardGap),
            ) {
                QuickActionTile(
                    label = "Camera",
                    icon = Icons.Default.CameraAlt,
                    onClick = onNavigateToCamera,
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    label = "Chat",
                    icon = Icons.Default.Forum,
                    onClick = onNavigateToChat,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StitchDimens.CardGap),
            ) {
                QuickActionTile(
                    label = "History",
                    icon = Icons.Default.History,
                    onClick = onNavigateToHistory,
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    label = "Dictionary",
                    icon = Icons.Default.Book,
                    onClick = onNavigateToDictionary,
                    modifier = Modifier.weight(1f),
                )
            }

            val recent = historyEntries.take(3)
            if (recent.isNotEmpty()) {
                Text(
                    "RECENT",
                    style = StitchType.sectionLabel,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 8.dp),
                )
                recent.forEach { entry ->
                    RecentHistoryCard(
                        sourceText = entry.sourceText,
                        translatedText = entry.translatedText,
                        sourceCode = entry.sourceLanguageCode,
                        targetCode = entry.targetLanguageCode,
                        onClick = {
                            viewModel.pasteFromHistory(entry.sourceText, entry.translatedText)
                        },
                    )
                }
            }
        }
    }
}
