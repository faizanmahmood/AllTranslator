package com.alltranslator.platform

import com.alltranslator.data.PreferencesStore
import com.alltranslator.data.remote.MyMemoryApi

interface TranslationEngine {
    suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String,
        preferOffline: Boolean,
    ): TranslationEngineResult

    suspend fun isLanguageDownloaded(languageCode: String): Boolean

    suspend fun downloadLanguage(languageCode: String, onProgress: (Float) -> Unit)

    suspend fun deleteLanguage(languageCode: String)
}

data class TranslationEngineResult(
    val text: String,
    val wasOffline: Boolean,
)

expect fun createTranslationEngine(
    onlineApi: MyMemoryApi,
    preferences: PreferencesStore,
): TranslationEngine
