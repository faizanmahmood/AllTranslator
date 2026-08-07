package com.alltranslator.presentation.settings

import androidx.lifecycle.ViewModel
import com.alltranslator.data.PreferencesStore
import com.alltranslator.domain.TranslationMode
import com.alltranslator.domain.AppThemeMode
import com.alltranslator.ui.theme.AppThemeController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsUiState(
    val mode: TranslationMode = TranslationMode.Auto,
    val allowMobileDataDownloads: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.Dark,
)

class SettingsViewModel(
    preferences: PreferencesStore,
    private val themeController: AppThemeController,
) : ViewModel() {
    private val _state = MutableStateFlow(
        SettingsUiState(
            mode = preferences.translationMode,
            allowMobileDataDownloads = preferences.allowMobileDataDownloads,
            themeMode = preferences.appThemeMode,
        ),
    )
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val prefs = preferences

    fun setMode(mode: TranslationMode) {
        prefs.translationMode = mode
        _state.value = _state.value.copy(mode = mode)
    }

    fun setMobileDataDownloads(allowed: Boolean) {
        prefs.allowMobileDataDownloads = allowed
        _state.value = _state.value.copy(allowMobileDataDownloads = allowed)
    }

    fun setThemeMode(mode: AppThemeMode) {
        themeController.setThemeMode(mode)
        _state.value = _state.value.copy(themeMode = mode)
    }
}
