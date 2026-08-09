package com.alltranslator.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

actual fun createSpeechService(): SpeechService = IosSpeechService()

class IosSpeechService : SpeechService {
    private val _speakingKey = MutableStateFlow<String?>(null)

    override val speakingKey: StateFlow<String?> = _speakingKey.asStateFlow()

    override var isListening: Boolean = false
        private set

    override fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onPartial: ((String) -> Unit)?,
    ) {
        onError("Voice input requires iOS native bridge — use text translation for now")
    }

    override fun stopListening() {
        isListening = false
    }

    override fun speak(playbackKey: String, text: String, languageCode: String) = Unit
}
