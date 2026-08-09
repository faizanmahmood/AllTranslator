package com.alltranslator.data

import com.alltranslator.domain.Language
import com.alltranslator.domain.TranslationEntry
import com.alltranslator.domain.TranslationMode
import com.alltranslator.domain.AppThemeMode
import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PreferencesStore(private val settings: Settings) {
    private val json = Json { ignoreUnknownKeys = true }

    var sourceLanguageCode: String
        get() = settings.getStringOrNull(KEY_SOURCE)?.ifBlank { "en" } ?: "en"
        set(value) { settings[KEY_SOURCE] = value }

    var targetLanguageCode: String
        get() = settings.getStringOrNull(KEY_TARGET)?.ifBlank { "es" } ?: "es"
        set(value) { settings[KEY_TARGET] = value }

    var translationMode: TranslationMode
        get() = settings.getStringOrNull(KEY_MODE)?.let {
            runCatching { TranslationMode.valueOf(it) }.getOrNull()
        } ?: TranslationMode.Auto
        set(value) { settings[KEY_MODE] = value.name }

    var onboardingComplete: Boolean
        get() = settings.getBoolean(KEY_ONBOARDING, false)
        set(value) { settings[KEY_ONBOARDING] = value }

    var allowMobileDataDownloads: Boolean
        get() = settings.getBoolean(KEY_MOBILE_DATA, true)
        set(value) { settings[KEY_MOBILE_DATA] = value }

    var appThemeMode: AppThemeMode
        get() = settings.getStringOrNull(KEY_THEME)?.let {
            runCatching { AppThemeMode.valueOf(it) }.getOrNull()
        } ?: AppThemeMode.Dark
        set(value) { settings[KEY_THEME] = value.name }

    fun loadHistory(): List<TranslationEntry> {
        val raw = settings.getStringOrNull(KEY_HISTORY) ?: return emptyList()
        return runCatching { json.decodeFromString<List<TranslationEntry>>(raw) }.getOrDefault(emptyList())
    }

    fun saveHistory(entries: List<TranslationEntry>) {
        settings[KEY_HISTORY] = json.encodeToString(entries.take(MAX_HISTORY))
    }

    fun downloadedLanguageCodes(): Set<String> {
        val raw = settings.getStringOrNull(KEY_DOWNLOADED) ?: return emptySet()
        return runCatching { json.decodeFromString<List<String>>(raw).toSet() }.getOrDefault(emptySet())
    }

    fun markLanguageDownloaded(code: String) {
        val updated = downloadedLanguageCodes() + code
        settings[KEY_DOWNLOADED] = json.encodeToString(updated.toList())
    }

    fun loadProfileImageBytes(): ByteArray? {
        val raw = settings.getStringOrNull(KEY_PROFILE_IMAGE) ?: return null
        if (raw.isBlank()) return null
        return runCatching { raw.decodeProfileImageBase64() }.getOrNull()
    }

    fun saveProfileImageBytes(bytes: ByteArray) {
        settings[KEY_PROFILE_IMAGE] = bytes.encodeProfileImageBase64()
    }

    fun clearProfileImage() {
        settings.remove(KEY_PROFILE_IMAGE)
    }

    companion object {
        private const val KEY_SOURCE = "source_lang"
        private const val KEY_TARGET = "target_lang"
        private const val KEY_MODE = "translation_mode"
        private const val KEY_ONBOARDING = "onboarding_done"
        private const val KEY_MOBILE_DATA = "mobile_data_downloads"
        private const val KEY_HISTORY = "translation_history"
        private const val KEY_DOWNLOADED = "downloaded_langs"
        private const val KEY_PROFILE_IMAGE = "profile_image"
        private const val KEY_THEME = "app_theme_mode"
        private const val MAX_HISTORY = 200
    }
}
