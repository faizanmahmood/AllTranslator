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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.alltranslator.presentation.translator.TranslatorViewModel
import com.alltranslator.ui.components.GlassCard
import com.alltranslator.ui.components.GradientPrimaryButton
import com.alltranslator.ui.components.LanguageBar
import com.alltranslator.ui.components.LanguagePickerDialog
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.StitchLanguageBarDivider
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.StitchScreenTitle
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.ui.theme.StitchColors
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CameraScreen(
    viewModel: TranslatorViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showSourcePicker by remember { mutableStateOf(false) }
    var showTargetPicker by remember { mutableStateOf(false) }

    if (showSourcePicker) {
        LanguagePickerDialog(
            title = "Text language (from image)",
            selected = state.sourceLanguage,
            onDismiss = { showSourcePicker = false },
            onSelected = viewModel::setSourceLanguage,
        )
    }
    if (showTargetPicker) {
        LanguagePickerDialog(
            title = "Translate to",
            selected = state.targetLanguage,
            onDismiss = { showTargetPicker = false },
            onSelected = viewModel::setTargetLanguage,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = false,
            bottomNavClearance = true,
        ) {
            StitchScreenTitle("Camera translation")

            GlassCard {
                LanguageBar(
                    source = state.sourceLanguage,
                    target = state.targetLanguage,
                    onSourceClick = { showSourcePicker = true },
                    onTargetClick = { showTargetPicker = true },
                    onSwap = viewModel::swapLanguages,
                )
                StitchLanguageBarDivider()
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TranslationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { viewModel.setMode(mode) },
                            label = { Text(mode.name, style = StitchType.chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(2.dp, StitchColors.Primary.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(48.dp), tint = StitchColors.Primary)
                    Text(
                        "Point at text to translate",
                        style = StitchType.bodySecondary,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            GlassCard {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text("Auto language detection", style = StitchType.listTitle)
                        Text(
                            "Match source language to the text in the photo. Good lighting and a steady hand improve OCR.",
                            style = StitchType.caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        state.detectedLanguageName?.let { name ->
                            Text(
                                "Last detected: $name",
                                style = StitchType.caption,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }

            if (state.isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(state.statusMessage ?: "Reading text…", color = MaterialTheme.colorScheme.primary)
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            if (state.sourceText.isNotBlank()) {
                ResultBlock("Extracted text", state.sourceText, MaterialTheme.colorScheme.surfaceContainerHigh)
            }
            if (state.translatedText.isNotBlank()) {
                ResultBlock("Translation", state.translatedText, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            }

            GradientPrimaryButton(
                text = "Take photo",
                onClick = { CameraLauncher.requestCapture() },
                enabled = !state.isLoading,
                leadingIcon = Icons.Default.CameraAlt,
            )
            GradientPrimaryButton(
                text = "Choose from gallery",
                onClick = { CameraLauncher.requestGallery() },
                enabled = !state.isLoading,
                leadingIcon = Icons.Default.PhotoLibrary,
            )
        }
    }
}

@Composable
private fun ResultBlock(title: String, body: String, bg: androidx.compose.ui.graphics.Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, StitchColors.BorderSubtle, RoundedCornerShape(12.dp))
            .padding(16.dp),
    ) {
        Text(title, style = StitchType.caption, color = MaterialTheme.colorScheme.outline)
        Text(body, style = StitchType.body, modifier = Modifier.padding(top = 8.dp))
    }
}
