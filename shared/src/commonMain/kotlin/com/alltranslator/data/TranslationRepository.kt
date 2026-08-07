package com.alltranslator.data

import com.alltranslator.domain.Language
import com.alltranslator.domain.TranslationEntry
import com.alltranslator.domain.TranslationMode
import com.alltranslator.data.network.userFriendlyNetworkMessage
import com.alltranslator.platform.ConnectivityService
import com.alltranslator.platform.TranslationEngine
import kotlin.random.Random

class TranslationRepository(
    private val engine: TranslationEngine,
    private val connectivity: ConnectivityService,
    private val preferences: PreferencesStore,
    private val historyRepository: HistoryRepository,
) {
    fun sourceLanguage(): Language =
        LanguageCatalog.byCode(preferences.sourceLanguageCode) ?: LanguageCatalog.defaultSource()

    fun targetLanguage(): Language =
        LanguageCatalog.byCode(preferences.targetLanguageCode) ?: LanguageCatalog.defaultTarget()

    fun setSourceLanguage(language: Language) {
        preferences.sourceLanguageCode = language.code
    }

    fun setTargetLanguage(language: Language) {
        preferences.targetLanguageCode = language.code
    }

    fun swapLanguages() {
        val source = preferences.sourceLanguageCode
        preferences.sourceLanguageCode = preferences.targetLanguageCode
        preferences.targetLanguageCode = source
    }

    var mode: TranslationMode
        get() = preferences.translationMode
        set(value) {
            preferences.translationMode = value
        }

    suspend fun translate(text: String): TranslationEngineResult {
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Enter text to translate" }
        val source = sourceLanguage()
        val target = targetLanguage()
        val preferOffline = when (mode) {
            TranslationMode.Offline -> true
            TranslationMode.Online -> false
            TranslationMode.Auto -> !connectivity.isOnline()
        }
        if (!preferOffline && !connectivity.isOnline()) {
            error(
                "No internet connection. Switch to Offline mode and download language packs from the Offline tab.",
            )
        }
        val result = try {
            engine.translate(trimmed, source.code, target.code, preferOffline)
        } catch (e: Exception) {
            throw Exception(userFriendlyNetworkMessage(e), e)
        }
        val entry = TranslationEntry(
            id = Random.nextLong().toString(),
            sourceText = trimmed,
            translatedText = result.text,
            sourceLanguageCode = source.code,
            targetLanguageCode = target.code,
            timestampMillis = com.alltranslator.platform.currentTimeMillis(),
            wasOffline = result.wasOffline,
        )
        historyRepository.add(entry)
        return TranslationEngineResult(entry.translatedText, entry.wasOffline)
    }

    fun history(): HistoryRepository = historyRepository

    suspend fun isDownloaded(code: String): Boolean = engine.isLanguageDownloaded(code)

    suspend fun downloadLanguage(code: String, onProgress: (Float) -> Unit) {
        engine.downloadLanguage(code, onProgress)
        preferences.markLanguageDownloaded(code)
    }

    suspend fun deleteLanguage(code: String) = engine.deleteLanguage(code)
}

data class TranslationEngineResult(val text: String, val wasOffline: Boolean)
