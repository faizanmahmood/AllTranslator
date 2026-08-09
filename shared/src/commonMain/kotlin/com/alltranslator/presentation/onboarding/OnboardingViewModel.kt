package com.alltranslator.presentation.onboarding

import androidx.lifecycle.ViewModel
import com.alltranslator.data.PreferencesStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OnboardingUiState(val page: Int = 0)

class OnboardingViewModel(
    private val preferences: PreferencesStore,
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun nextPage() {
        _state.value = _state.value.copy(page = (_state.value.page + 1).coerceAtMost(2))
    }

    fun complete() {
        preferences.onboardingComplete = true
    }

    fun isComplete(): Boolean = preferences.onboardingComplete
}
