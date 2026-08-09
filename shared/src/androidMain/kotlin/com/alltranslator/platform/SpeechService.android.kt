package com.alltranslator.platform

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.alltranslator.di.AndroidContextHolder
import com.alltranslator.di.androidContext
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

actual fun createSpeechService(): SpeechService = AndroidSpeechService()

/** Call from [android.app.Activity.onDestroy] to release the shared recognizer. */
fun releaseAndroidSpeechService() {
    AndroidSpeechService.instance?.releaseRecognizer()
}

class AndroidSpeechService : SpeechService {
    private var recognizer: SpeechRecognizer? = null
    private var recognizerContext: Context? = null
    private var tts: TextToSpeech? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private var pendingPermissionStart: (() -> Unit)? = null
    private var onResultCallback: ((String) -> Unit)? = null
    private var onErrorCallback: ((String) -> Unit)? = null
    private var onPartialCallback: ((String) -> Unit)? = null
    private var pendingLanguageCode: String? = null
    private var clientErrorRetries = 0
    private val _speakingKey = MutableStateFlow<String?>(null)
    private var speakingFallbackRunnable: Runnable? = null

    override val speakingKey: StateFlow<String?> = _speakingKey.asStateFlow()

    override var isListening: Boolean = false
        private set

    init {
        instance = this
        val context = androidContext ?: error("Android context not initialized")
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(utteranceProgressListener)
            }
        }
    }

    private val utteranceProgressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            mainHandler.post {
                if (!utteranceId.isNullOrBlank()) {
                    _speakingKey.value = utteranceId
                }
            }
        }

        override fun onDone(utteranceId: String?) {
            mainHandler.post { finishSpeaking(utteranceId) }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            mainHandler.post { finishSpeaking(utteranceId) }
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            mainHandler.post { finishSpeaking(utteranceId) }
        }
    }

    override fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onPartial: ((String) -> Unit)?,
    ) {
        val context = speechContext() ?: run {
            onError("App not ready — reopen the app and try again")
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition is not available on this device")
            return
        }

        onResultCallback = onResult
        onErrorCallback = onError
        onPartialCallback = onPartial
        pendingLanguageCode = languageCode

        val start = { scheduleListening(context, delayMs = LISTEN_START_DELAY_MS) }

        if (SpeechPermissionBridge.hasRecordAudioPermission()) {
            start()
        } else {
            pendingPermissionStart = start
            SpeechPermissionBridge.requestRecordAudioPermission(
                {
                    val deferred = pendingPermissionStart
                    pendingPermissionStart = null
                    // Wait until the permission dialog has fully dismissed.
                    mainHandler.postDelayed(
                        { deferred?.invoke() },
                        PERMISSION_GRANT_DELAY_MS,
                    )
                },
                { message ->
                    pendingPermissionStart = null
                    clearSessionCallbacks()
                    onError(message)
                },
            )
        }
    }

    override fun stopListening() {
        mainHandler.removeCallbacks(startListeningRunnable)
        recognizer?.cancel()
        isListening = false
    }

    override fun speak(playbackKey: String, text: String, languageCode: String) {
        if (text.isBlank()) return
        val engine = tts ?: return

        cancelSpeakingFallback()
        _speakingKey.value = playbackKey
        engine.stop()

        val locale = Locale.forLanguageTag(localeTag(languageCode))
        engine.language = locale
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, playbackKey)
        }
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, playbackKey)
        if (result == TextToSpeech.ERROR) {
            finishSpeaking(playbackKey)
        } else {
            scheduleSpeakingFallback(playbackKey, text)
        }
    }

    private fun scheduleSpeakingFallback(playbackKey: String, text: String) {
        cancelSpeakingFallback()
        speakingFallbackRunnable = Runnable { finishSpeaking(playbackKey) }
        mainHandler.postDelayed(speakingFallbackRunnable!!, estimateSpeakDurationMs(text))
    }

    private fun cancelSpeakingFallback() {
        speakingFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        speakingFallbackRunnable = null
    }

    private fun finishSpeaking(utteranceId: String?) {
        if (utteranceId == null || _speakingKey.value == utteranceId) {
            cancelSpeakingFallback()
            _speakingKey.value = null
        }
    }

    private fun estimateSpeakDurationMs(text: String): Long {
        val words = text.split(Regex("\\s+")).count { it.isNotBlank() }.coerceAtLeast(1)
        return (words * 450L + 1200L).coerceIn(2500L, 90_000L)
    }

    fun releaseRecognizer() {
        tts?.stop()
        cancelSpeakingFallback()
        _speakingKey.value = null
        destroyRecognizerInstance()
        clearSessionCallbacks()
    }

    private fun destroyRecognizerInstance() {
        mainHandler.removeCallbacks(startListeningRunnable)
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        recognizerContext = null
        isListening = false
    }

    private fun scheduleListening(context: Context, delayMs: Long) {
        mainHandler.removeCallbacks(startListeningRunnable)
        recognizer?.cancel()
        startListeningRunnable.context = context
        mainHandler.postDelayed(startListeningRunnable, delayMs)
    }

    private val startListeningRunnable = object : Runnable {
        var context: Context? = null

        override fun run() {
            val ctx = context ?: speechContext() ?: run {
                deliverError("App not ready — reopen the app and try again")
                return
            }
            val languageCode = pendingLanguageCode ?: return
            clientErrorRetries = 0
            try {
                val speechRecognizer = obtainRecognizer(ctx)
                val intent = buildRecognizerIntent(languageCode, onPartialCallback != null)
                isListening = true
                speechRecognizer.startListening(intent)
            } catch (e: Exception) {
                isListening = false
                deliverError(e.message ?: "Speech recognition failed to start")
            }
        }
    }

    private fun obtainRecognizer(context: Context): SpeechRecognizer {
        val existing = recognizer
        if (existing != null && recognizerContext === context) {
            return existing
        }
        destroyRecognizerInstance()
        recognizerContext = context
        return SpeechRecognizer.createSpeechRecognizer(context).also { created ->
            recognizer = created
            created.setRecognitionListener(recognitionListener)
        }
    }

    private fun buildRecognizerIntent(languageCode: String, partialResults: Boolean): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag(languageCode))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, partialResults)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
        }

    private val recognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            isListening = false
        }

        override fun onError(error: Int) {
            if (
                (error == SpeechRecognizer.ERROR_CLIENT || error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) &&
                clientErrorRetries < MAX_CLIENT_ERROR_RETRIES
            ) {
                clientErrorRetries++
                val ctx = recognizerContext ?: speechContext()
                if (ctx != null) {
                    scheduleListening(ctx, delayMs = RETRY_DELAY_MS)
                    return
                }
            }
            isListening = false
            if (error == SpeechRecognizer.ERROR_NO_MATCH) {
                deliverError("No speech detected — try again")
            } else {
                deliverError(speechErrorMessage(error))
            }
        }

        override fun onResults(results: Bundle?) {
            isListening = false
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull().orEmpty()
            if (text.isNotBlank()) {
                onResultCallback?.invoke(text)
            } else {
                deliverError("No speech detected — try again")
            }
            clearSessionCallbacks()
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            matches?.firstOrNull()?.takeIf { it.isNotBlank() }?.let { partial ->
                onPartialCallback?.invoke(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private fun deliverError(message: String) {
        onErrorCallback?.invoke(message)
        clearSessionCallbacks()
    }

    private fun clearSessionCallbacks() {
        onResultCallback = null
        onErrorCallback = null
        onPartialCallback = null
        pendingLanguageCode = null
    }

    private fun speechContext(): Context? = AndroidContextHolder.activity ?: androidContext

    private fun speechErrorMessage(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Microphone error — check another app is not using it"
        SpeechRecognizer.ERROR_CLIENT -> "Speech recognition was interrupted — try again"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
            "Microphone permission required — allow it in Settings"
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
        -> "Voice input needs an internet connection on this device"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy — wait a moment"
        SpeechRecognizer.ERROR_SERVER -> "Speech service unavailable — try again later"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard — tap mic and speak again"
        else -> "Speech recognition failed (code $error)"
    }

    private fun localeTag(code: String): String = when (code.lowercase()) {
        "zh" -> "zh-CN"
        "zh-tw" -> "zh-TW"
        else -> code
    }

    companion object {
        private const val LISTEN_START_DELAY_MS = 120L
        private const val PERMISSION_GRANT_DELAY_MS = 300L
        private const val RETRY_DELAY_MS = 200L
        private const val MAX_CLIENT_ERROR_RETRIES = 1

        var instance: AndroidSpeechService? = null
            private set
    }
}
