package com.alltranslator.ui.theme

import com.alltranslator.data.PreferencesStore
import com.alltranslator.domain.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppThemeController(
    private val preferences: PreferencesStore,
) {
    private val _themeMode = MutableStateFlow(preferences.appThemeMode)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        preferences.appThemeMode = mode
        _themeMode.value = mode
    }
}
