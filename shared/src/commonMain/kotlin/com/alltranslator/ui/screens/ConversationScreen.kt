package com.alltranslator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.alltranslator.domain.TranslationMode
import com.alltranslator.presentation.conversation.ChatMessage
import com.alltranslator.presentation.conversation.ConversationViewModel
import com.alltranslator.ui.components.LanguagePickerDialog
import com.alltranslator.ui.components.SpeakButton
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.VoiceInputButton
import com.alltranslator.ui.theme.StitchColors
import com.alltranslator.ui.theme.StitchType
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ConversationScreen(
    viewModel: ConversationViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    var showLeftLanguagePicker by remember { mutableStateOf(false) }
    var showRightLanguagePicker by remember { mutableStateOf(false) }

    if (showLeftLanguagePicker) {
        LanguagePickerDialog(
            title = "From language",
            selected = state.leftLanguage,
            onDismiss = { showLeftLanguagePicker = false },
            onSelected = viewModel::setLeftLanguage,
        )
    }
    if (showRightLanguagePicker) {
        LanguagePickerDialog(
            title = "To language",
            selected = state.rightLanguage,
            onDismiss = { showRightLanguagePicker = false },
            onSelected = viewModel::setRightLanguage,
        )
    }

    LaunchedEffect(Unit) {
        viewModel.syncFromRepository()
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = StitchDimens.ScreenPadding)
                .padding(top = StitchDimens.SafeContentTop),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = StitchColors.OutlineVariant)
                    Text(
                        "TODAY",
                        style = StitchType.sectionLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = StitchColors.OutlineVariant)
                }
            }
            items(state.messages, key = { it.id }) { message ->
                ChatMessageBubble(
                    message = message,
                    speakingKey = state.speakingKey,
                    onSpeakOriginal = {
                        viewModel.speakText(
                            ConversationViewModel.originalKey(message.id),
                            message.original,
                            message.sourceLanguageCode,
                        )
                    },
                    onSpeakTranslation = {
                        viewModel.speakText(
                            ConversationViewModel.translationKey(message.id),
                            message.translated,
                            message.targetLanguageCode,
                        )
                    },
                )
            }
            item { Box(modifier = Modifier.height(180.dp)) }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
                .padding(horizontal = StitchDimens.ScreenPadding, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f))
                    .border(1.dp, StitchColors.BorderSubtle, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showLeftLanguagePicker = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(state.leftLanguage.name, style = StitchType.languagePicker)
                    Icon(
                        Icons.Default.ExpandMore,
                        contentDescription = "Change from language",
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = viewModel::swapLanguages) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Swap languages")
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showRightLanguagePicker = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        state.rightLanguage.name,
                        style = StitchType.languagePicker,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Icon(
                        Icons.Default.ExpandMore,
                        contentDescription = "Change to language",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f))
                    .border(1.dp, StitchColors.BorderSubtle)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(1.dp, StitchColors.BorderSubtle, RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = state.draft,
                    onValueChange = viewModel::setDraft,
                    modifier = Modifier.weight(1f),
                    textStyle = StitchType.textField,
                    placeholder = { Text("Type to translate…", style = StitchType.bodySecondary) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = StitchColors.OutlineVariant.copy(alpha = 0.5f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    ),
                )
                VoiceInputButton(isListening = state.isListening, onClick = viewModel::voiceInput)
                IconButton(onClick = viewModel::send, enabled = !state.isLoading) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
            if (state.isListening) {
                Text(
                    "Speak now… tap the red mic to stop",
                    style = StitchType.caption,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp),
                )
            } else if (state.speakingKey != null) {
                Text("Speaking…", style = StitchType.caption, color = MaterialTheme.colorScheme.primary)
            }
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = StitchType.caption)
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    speakingKey: String?,
    onSpeakOriginal: () -> Unit,
    onSpeakTranslation: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    Column(
        modifier = Modifier.fillMaxWidth(0.9f),
        horizontalAlignment = Alignment.End,
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .border(1.dp, StitchColors.BorderSubtle, shape)
                .padding(16.dp),
        ) {
            Text(message.original, style = StitchType.body)
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = StitchColors.OutlineVariant.copy(alpha = 0.3f),
            )
            Text(
                message.translated,
                style = StitchType.bodySecondary,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpeakButton(
                    isSpeaking = speakingKey == ConversationViewModel.originalKey(message.id),
                    onClick = onSpeakOriginal,
                    contentDescription = "Speak original",
                )
                IconButton(onClick = { }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                }
                SpeakButton(
                    isSpeaking = speakingKey == ConversationViewModel.translationKey(message.id),
                    onClick = onSpeakTranslation,
                    contentDescription = "Speak translation",
                )
            }
        }
    }
}

