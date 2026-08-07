package com.alltranslator.presentation.translator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alltranslator.data.TranslationRepository
import com.alltranslator.domain.Language
import com.alltranslator.domain.TranslationMode
import com.alltranslator.data.LanguageCatalog
import com.alltranslator.data.LanguageScript
import com.alltranslator.platform.CameraLauncher
import com.alltranslator.platform.LanguageIdentificationService
import com.alltranslator.platform.OcrService
import com.alltranslator.platform.SpeechService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TranslatorUiState(
    val sourceText: String = "",
    val translatedText: String = "",
    val sourceLanguage: Language,
    val targetLanguage: Language,
    val mode: TranslationMode = TranslationMode.Auto,
    val isLoading: Boolean = false,
    val isListening: Boolean = false,
    val speakingKey: String? = null,
    val wasOffline: Boolean = false,
    val error: String? = null,
    val statusMessage: String? = null,
    val detectedLanguageName: String? = null,
    val detectedLanguageConfidence: Float? = null,
)

class TranslatorViewModel(
    private val repository: TranslationRepository,
    private val speechService: SpeechService,
    private val ocrService: OcrService,
    private val languageIdentification: LanguageIdentificationService,
) : ViewModel() {
    private val _state = MutableStateFlow(
        TranslatorUiState(
            sourceLanguage = repository.sourceLanguage(),
            targetLanguage = repository.targetLanguage(),
            mode = repository.mode,
        ),
    )
    val state: StateFlow<TranslatorUiState> = _state.asStateFlow()

    init {
        CameraLauncher.onImageCaptured = { bytes -> processImage(bytes) }
        viewModelScope.launch {
            speechService.speakingKey.collect { key ->
                _state.update { it.copy(speakingKey = key) }
            }
        }
    }

    override fun onCleared() {
        CameraLauncher.onImageCaptured = null
        super.onCleared()
    }

    fun onSourceTextChange(text: String) {
        _state.update { it.copy(sourceText = text, error = null) }
    }

    fun swapLanguages() {
        repository.swapLanguages()
        _state.update {
            it.copy(
                sourceLanguage = repository.sourceLanguage(),
                targetLanguage = repository.targetLanguage(),
                sourceText = it.translatedText.takeIf { t -> t.isNotBlank() } ?: it.sourceText,
                translatedText = if (it.translatedText.isNotBlank()) it.sourceText else "",
            )
        }
    }

    fun setSourceLanguage(language: Language) {
        repository.setSourceLanguage(language)
        _state.update { it.copy(sourceLanguage = language) }
    }

    fun setTargetLanguage(language: Language) {
        repository.setTargetLanguage(language)
        _state.update { it.copy(targetLanguage = language) }
    }

    fun setMode(mode: TranslationMode) {
        repository.mode = mode
        _state.update { it.copy(mode = mode) }
    }

    fun translate() {
        val text = _state.value.sourceText
        if (text.isBlank()) {
            _state.update { it.copy(error = "Enter text to translate") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, statusMessage = null) }
            runCatching { repository.translate(text) }
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            translatedText = result.text,
                            wasOffline = result.wasOffline,
                            statusMessage = if (result.wasOffline) {
                                "Translation complete (offline)"
                            } else {
                                "Translation complete"
                            },
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: e.cause?.message ?: "Translation failed",
                        )
                    }
                }
        }
    }

    fun clear() {
        _state.update {
            it.copy(sourceText = "", translatedText = "", error = null, statusMessage = null)
        }
    }

    fun pasteFromHistory(source: String, translated: String) {
        _state.update { it.copy(sourceText = source, translatedText = translated) }
    }

    fun startVoiceInput() {
        if (speechService.isListening) {
            speechService.stopListening()
            _state.update { it.copy(isListening = false) }
            return
        }
        _state.update {
            it.copy(
                isListening = true,
                statusMessage = "Speak now… tap the red mic to stop",
                error = null,
            )
        }
        speechService.startListening(
            languageCode = _state.value.sourceLanguage.code,
            onPartial = { text ->
                _state.update { it.copy(sourceText = text) }
            },
            onResult = { text ->
                _state.update { it.copy(sourceText = text, isListening = false, statusMessage = null) }
                translate()
            },
            onError = { message ->
                _state.update { it.copy(isListening = false, statusMessage = null, error = message) }
            },
        )
    }

    fun speakTranslation() {
        val text = _state.value.translatedText
        if (text.isNotBlank()) {
            speechService.speak(
                playbackKey = SPEAK_TRANSLATION_KEY,
                text = text,
                languageCode = _state.value.targetLanguage.code,
            )
        }
    }

    fun speakSource() {
        val text = _state.value.sourceText
        if (text.isNotBlank()) {
            speechService.speak(
                playbackKey = SPEAK_SOURCE_KEY,
                text = text,
                languageCode = _state.value.sourceLanguage.code,
            )
        }
    }

    companion object {
        const val SPEAK_SOURCE_KEY = "translate:source"
        const val SPEAK_TRANSLATION_KEY = "translate:translation"
    }

    fun processImage(imageBytes: ByteArray) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    statusMessage = "Detecting text in image…",
                    detectedLanguageName = null,
                    detectedLanguageConfidence = null,
                )
            }
            val initialLangCode = _state.value.sourceLanguage.code
            runCatching {
                val text = ocrService.recognizeText(imageBytes, initialLangCode)
                applyDetectedLanguage(text, userSelectedCode = initialLangCode)
                text
            }.onSuccess { text ->
                finishImageProcessing(text)
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Could not read image",
                        statusMessage = null,
                    )
                }
            }
        }
    }

    private suspend fun applyDetectedLanguage(text: String, userSelectedCode: String) {
        val userLanguage = LanguageCatalog.byCode(userSelectedCode) ?: return

        if (LanguageScript.textMatchesLanguage(text, userSelectedCode)) {
            _state.update {
                it.copy(
                    detectedLanguageName = userLanguage.name,
                    detectedLanguageConfidence = 1f,
                    statusMessage = "Text matches ${userLanguage.name}",
                )
            }
            return
        }

        val scriptGuess = LanguageScript.dominantScript(text)
        val mlGuess = languageIdentification.identify(text)
        val proposedCode = when {
            scriptGuess != null && scriptGuess.confidence >= 0.55f -> scriptGuess.languageCode
            mlGuess != null && mlGuess.confidence >= 0.7f -> mlGuess.languageCode
            else -> return
        }

        if (!LanguageScript.shouldOverrideSource(userSelectedCode, proposedCode, text)) {
            _state.update {
                it.copy(
                    detectedLanguageName = userLanguage.name,
                    detectedLanguageConfidence = null,
                    statusMessage = "Keeping ${userLanguage.name} — text does not look like " +
                        (LanguageCatalog.byCode(proposedCode)?.name ?: proposedCode),
                )
            }
            return
        }

        val language = LanguageCatalog.byCode(proposedCode) ?: return
        setSourceLanguage(language)
        _state.update {
            it.copy(
                detectedLanguageName = language.name,
                detectedLanguageConfidence = scriptGuess?.confidence ?: mlGuess?.confidence,
                statusMessage = "Detected language: ${language.name}",
            )
        }
    }

    private fun finishImageProcessing(text: String) {
        _state.update {
            it.copy(
                sourceText = text,
                isLoading = false,
                statusMessage = buildString {
                    append("Text detected")
                    it.detectedLanguageName?.let { name ->
                        append(" ($name")
                        it.detectedLanguageConfidence?.let { c ->
                            if (c > 0f) append(", ${(c * 100).toInt()}%")
                        }
                        append(")")
                    }
                    append(" — translation below")
                },
            )
        }
        translate()
    }
}
