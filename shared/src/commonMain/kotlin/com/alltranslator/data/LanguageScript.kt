package com.alltranslator.data

import com.alltranslator.platform.IdentifiedLanguage

object LanguageScript {
    private val latinLanguageCodes = setOf(
        "en", "es", "fr", "de", "it", "pt", "nl", "sv", "da", "fi", "no", "pl", "cs", "ro",
        "hu", "tr", "vi", "id", "ms", "sw", "af", "ca", "eu", "gl", "ga", "cy", "is", "lv",
        "lt", "et", "hr", "sk", "sl", "sq", "bs", "mt", "tl", "haw", "la", "eo", "co", "fy",
        "ht", "lb", "mg", "sm", "gd", "ny", "st", "sn", "so", "su", "ceb", "hmn", "jw", "mi",
    )

    fun isLatinLanguage(code: String): Boolean =
        code.lowercase().substringBefore('-') in latinLanguageCodes

    fun dominantScript(text: String): IdentifiedLanguage? = LanguageDetector.guessFromText(text)

    /** True if extracted text plausibly matches the given language code. */
    fun textMatchesLanguage(text: String, languageCode: String): Boolean {
        val code = languageCode.lowercase().substringBefore('-')
        val dominant = dominantScript(text) ?: return true
        if (dominant.confidence < 0.45f) return true
        val dominantCode = dominant.languageCode
        if (code == dominantCode) return true
        if (isLatinLanguage(code) && isLatinLanguage(dominantCode)) return true
        return false
    }

    fun shouldOverrideSource(
        userSelectedCode: String,
        proposedCode: String,
        text: String,
    ): Boolean {
        if (userSelectedCode.equals(proposedCode, ignoreCase = true)) return false
        if (!textMatchesLanguage(text, proposedCode)) return false
        val dominant = dominantScript(text) ?: return false
        return dominant.languageCode == proposedCode.lowercase().substringBefore('-') &&
            dominant.confidence >= 0.5f
    }
}
