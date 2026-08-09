package com.alltranslator.platform

import com.alltranslator.data.LanguageDetector
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions
import kotlinx.coroutines.tasks.await

actual fun createLanguageIdentificationService(): LanguageIdentificationService =
    AndroidLanguageIdentificationService()

class AndroidLanguageIdentificationService : LanguageIdentificationService {
    private val client = LanguageIdentification.getClient(
        LanguageIdentificationOptions.Builder()
            .setConfidenceThreshold(0.5f)
            .build(),
    )

    override suspend fun identify(text: String): IdentifiedLanguage? {
        if (text.isBlank()) return null
        val code = runCatching { client.identifyLanguage(text).await() }.getOrNull() ?: return null
        if (code == "und" || code.isBlank()) {
            return LanguageDetector.guessFromText(text)
        }
        return IdentifiedLanguage(languageCode = normalizeCode(code), confidence = 0.85f)
    }

    override suspend fun identifyPossible(text: String, limit: Int): List<IdentifiedLanguage> {
        if (text.isBlank()) return emptyList()
        val possible = runCatching {
            client.identifyPossibleLanguages(text).await()
        }.getOrNull()
        if (possible == null || possible.isEmpty()) {
            return LanguageDetector.guessFromText(text)?.let { listOf(it) } ?: emptyList()
        }
        return possible
            .filter { it.languageTag != "und" }
            .sortedByDescending { it.confidence }
            .take(limit)
            .map { IdentifiedLanguage(normalizeCode(it.languageTag), it.confidence) }
    }

    private fun normalizeCode(tag: String): String = when (tag.lowercase()) {
        "zh-cn", "zh-hans" -> "zh"
        "zh-tw", "zh-hant" -> "zh-TW"
        else -> tag.lowercase().substringBefore('-')
    }
}
