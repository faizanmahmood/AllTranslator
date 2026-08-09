package com.alltranslator.platform

import kotlinx.coroutines.flow.StateFlow

interface SpeechService {
    fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onPartial: ((String) -> Unit)? = null,
    )
    fun stopListening()
    /** [playbackKey] identifies the active speaker control in the UI while audio plays. */
    fun speak(playbackKey: String, text: String, languageCode: String)
    val isListening: Boolean
    val speakingKey: StateFlow<String?>
}

expect fun createSpeechService(): SpeechService
