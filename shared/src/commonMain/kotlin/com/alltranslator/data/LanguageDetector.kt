package com.alltranslator.data

import com.alltranslator.platform.IdentifiedLanguage

/**
 * Unicode script heuristics when ML Kit language ID is unavailable (e.g. iOS).
 */
object LanguageDetector {
    fun guessFromText(text: String): IdentifiedLanguage? {
        if (text.isBlank()) return null
        val scores = linkedMapOf<String, Int>()
        text.forEach { char ->
            if (!char.isLetter()) return@forEach
            val code = scriptToLanguage(char) ?: return@forEach
            scores[code] = scores.getOrDefault(code, 0) + 1
        }
        val best = scores.maxByOrNull { it.value } ?: return null
        if (best.value < 3) return null
        val total = scores.values.sum()
        return IdentifiedLanguage(
            languageCode = best.key,
            confidence = best.value.toFloat() / total.coerceAtLeast(1),
        )
    }

    private fun scriptToLanguage(char: Char): String? = when (char.code) {
        in 0x4E00..0x9FFF, in 0x3400..0x4DBF -> "zh"
        in 0x3040..0x30FF, in 0x31F0..0x31FF -> "ja"
        in 0xAC00..0xD7AF, in 0x1100..0x11FF -> "ko"
        in 0x0600..0x06FF, in 0x0750..0x077F -> "ar"
        in 0x0400..0x04FF -> "ru"
        in 0x0370..0x03FF -> "el"
        in 0x0590..0x05FF -> "he"
        in 0x0E00..0x0E7F -> "th"
        in 0x0900..0x097F -> "hi"
        in 0x0980..0x09FF -> "bn"
        in 0x0A80..0x0AFF -> "gu"
        in 0x0A00..0x0A7F -> "pa"
        in 0x0C80..0x0CFF -> "kn"
        in 0x0D00..0x0D7F -> "ml"
        in 0x0B80..0x0BFF -> "ta"
        in 0x0C00..0x0C7F -> "te"
        else -> if (char.code <= 0x024F) "en" else null
    }
}
