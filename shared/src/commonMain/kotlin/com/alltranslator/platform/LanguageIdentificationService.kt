package com.alltranslator.platform

data class IdentifiedLanguage(
    val languageCode: String,
    val confidence: Float,
)

interface LanguageIdentificationService {
    suspend fun identify(text: String): IdentifiedLanguage?

    suspend fun identifyPossible(text: String, limit: Int = 3): List<IdentifiedLanguage>
}

expect fun createLanguageIdentificationService(): LanguageIdentificationService
