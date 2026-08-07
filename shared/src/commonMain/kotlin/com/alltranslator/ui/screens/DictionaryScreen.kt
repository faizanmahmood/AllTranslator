package com.alltranslator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alltranslator.presentation.dictionary.DictionaryViewModel
import com.alltranslator.ui.components.GlassCard
import com.alltranslator.ui.components.GradientPrimaryButton
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.StitchScreenTitle
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.ui.theme.StitchColors
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DictionaryScreen(
    viewModel: DictionaryViewModel = koinViewModel(),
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
            StitchScreenTitle("Dictionary")
            Text(
                "English definitions, synonyms and antonyms",
                style = StitchType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth(),
                textStyle = StitchType.textField,
                placeholder = { Text("Enter a word", style = StitchType.bodySecondary) },
                leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = StitchColors.BorderSubtle,
                ),
            )

            GradientPrimaryButton(
                text = if (state.isLoading) "Looking up…" else "Look up",
                onClick = viewModel::lookup,
                enabled = !state.isLoading,
                leadingIcon = Icons.Default.Book,
            )

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            state.entry?.let { entry ->
                GlassCard {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(entry.word, style = StitchType.screenTitle)
                        entry.phonetic?.let {
                            Text(it, style = StitchType.bodySecondary, color = MaterialTheme.colorScheme.secondary)
                        }
                        entry.meanings.forEach { meaning ->
                            Text(meaning.partOfSpeech, style = StitchType.sectionTitle, color = MaterialTheme.colorScheme.primary)
                            meaning.definitions.forEach { def ->
                                Text("• $def", style = StitchType.body)
                            }
                            if (meaning.synonyms.isNotEmpty()) {
                                Text("Synonyms: ${meaning.synonyms.joinToString()}", style = StitchType.caption)
                            }
                            if (meaning.antonyms.isNotEmpty()) {
                                Text("Antonyms: ${meaning.antonyms.joinToString()}", style = StitchType.caption)
                            }
                        }
                    }
                }
            }
        }
    }
}
