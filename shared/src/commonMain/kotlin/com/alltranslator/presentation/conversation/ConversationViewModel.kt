package com.alltranslator.presentation.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alltranslator.data.TranslationRepository
import com.alltranslator.domain.Language
import com.alltranslator.domain.TranslationMode
import com.alltranslator.platform.SpeechService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val original: String,
    val translated: String,
    val sourceLanguageCode: String,
    val targetLanguageCode: String,
)

data class ConversationUiState(
    val leftLanguage: Language,
    val rightLanguage: Language,
    val mode: TranslationMode = TranslationMode.Auto,
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
    val activeSide: Boolean = true,
    val isLoading: Boolean = false,
    val isListening: Boolean = false,
    val speakingKey: String? = null,
    val error: String? = null,
)

class ConversationViewModel(
    private val repository: TranslationRepository,
    private val speechService: SpeechService,
) : ViewModel() {
    private val _state = MutableStateFlow(
        ConversationUiState(
            leftLanguage = repository.sourceLanguage(),
            rightLanguage = repository.targetLanguage(),
            mode = repository.mode,
        ),
    )
    val state: StateFlow<ConversationUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            speechService.speakingKey.collect { key ->
                _state.update { it.copy(speakingKey = key) }
            }
        }
    }

    fun setDraft(text: String) {
        _state.update { it.copy(draft = text, error = null) }
    }

    fun toggleSide() {
        _state.update { it.copy(activeSide = !it.activeSide) }
    }

    fun swapLanguages() {
        repository.swapLanguages()
        _state.update {
            it.copy(
                leftLanguage = repository.sourceLanguage(),
                rightLanguage = repository.targetLanguage(),
            )
        }
    }

    fun setLeftLanguage(language: Language) {
        repository.setSourceLanguage(language)
        _state.update { it.copy(leftLanguage = language, error = null) }
    }

    fun setRightLanguage(language: Language) {
        repository.setTargetLanguage(language)
        _state.update { it.copy(rightLanguage = language, error = null) }
    }

    fun setMode(mode: TranslationMode) {
        repository.mode = mode
        _state.update { it.copy(mode = mode, error = null) }
    }

    fun syncFromRepository() {
        _state.update {
            it.copy(
                leftLanguage = repository.sourceLanguage(),
                rightLanguage = repository.targetLanguage(),
                mode = repository.mode,
            )
        }
    }

    fun send() {
        val draft = _state.value.draft.trim()
        if (draft.isEmpty()) return
        val fromLeft = _state.value.activeSide
        val source = if (fromLeft) _state.value.leftLanguage else _state.value.rightLanguage
        val target = if (fromLeft) _state.value.rightLanguage else _state.value.leftLanguage
        repository.setSourceLanguage(source)
        repository.setTargetLanguage(target)
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.translate(draft) }
                .onSuccess { result ->
                    val message = ChatMessage(
                        id = com.alltranslator.platform.currentTimeMillis().toString(),
                        original = draft,
                        translated = result.text,
                        sourceLanguageCode = source.code,
                        targetLanguageCode = target.code,
                    )
                    _state.update {
                        it.copy(
                            isLoading = false,
                            draft = "",
                            messages = it.messages + message,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "Translation failed")
                    }
                }
        }
    }

    fun voiceInput() {
        if (speechService.isListening) {
            speechService.stopListening()
            _state.update { it.copy(isListening = false) }
            return
        }
        val lang = if (_state.value.activeSide) {
            _state.value.leftLanguage.code
        } else {
            _state.value.rightLanguage.code
        }
        _state.update { it.copy(isListening = true, error = null) }
        speechService.startListening(
            languageCode = lang,
            onPartial = { text -> _state.update { it.copy(draft = text) } },
            onResult = { text ->
                _state.update { it.copy(draft = text, isListening = false) }
                send()
            },
            onError = { msg ->
                _state.update { it.copy(isListening = false, error = msg) }
            },
        )
    }

    fun speakText(playbackKey: String, text: String, languageCode: String) {
        if (text.isNotBlank()) {
            speechService.speak(playbackKey, text, languageCode)
        }
    }

    companion object {
        fun originalKey(messageId: String) = "$messageId:original"
        fun translationKey(messageId: String) = "$messageId:translation"
    }
}
