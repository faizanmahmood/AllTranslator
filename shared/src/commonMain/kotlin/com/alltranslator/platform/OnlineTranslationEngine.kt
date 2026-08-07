package com.alltranslator.platform

import com.alltranslator.data.remote.MyMemoryApi

class OnlineTranslationEngine(
    private val api: MyMemoryApi,
) : TranslationEngine {
    override suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String,
        preferOffline: Boolean,
    ): TranslationEngineResult {
        val result = api.translate(text, sourceCode, targetCode)
        return TranslationEngineResult(result, wasOffline = false)
    }

    override suspend fun isLanguageDownloaded(languageCode: String): Boolean = false

    override suspend fun downloadLanguage(languageCode: String, onProgress: (Float) -> Unit) {
        onProgress(1f)
    }

    override suspend fun deleteLanguage(languageCode: String) = Unit
}
