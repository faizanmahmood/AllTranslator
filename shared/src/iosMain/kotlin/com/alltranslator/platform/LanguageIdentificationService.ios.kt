package com.alltranslator.platform

import com.alltranslator.data.LanguageDetector

actual fun createLanguageIdentificationService(): LanguageIdentificationService =
    object : LanguageIdentificationService {
        override suspend fun identify(text: String): IdentifiedLanguage? =
            LanguageDetector.guessFromText(text)

        override suspend fun identifyPossible(text: String, limit: Int): List<IdentifiedLanguage> =
            identify(text)?.let { listOf(it) } ?: emptyList()
    }
