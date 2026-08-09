package com.alltranslator.domain

import kotlinx.serialization.Serializable

@Serializable
data class TranslationEntry(
    val id: String,
    val sourceText: String,
    val translatedText: String,
    val sourceLanguageCode: String,
    val targetLanguageCode: String,
    val timestampMillis: Long,
    val wasOffline: Boolean = false,
)
