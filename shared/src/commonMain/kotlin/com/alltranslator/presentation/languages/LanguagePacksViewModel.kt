package com.alltranslator.presentation.languages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alltranslator.data.LanguageCatalog
import com.alltranslator.data.PreferencesStore
import com.alltranslator.data.TranslationRepository
import com.alltranslator.domain.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LanguagePackItem(
    val language: Language,
    val isDownloaded: Boolean,
    val isDownloading: Boolean,
    val progress: Float,
    val error: String? = null,
)

data class LanguagePacksUiState(
    val items: List<LanguagePackItem> = emptyList(),
    val filter: String = "",
    val allowMobileData: Boolean = true,
)

class LanguagePacksViewModel(
    private val repository: TranslationRepository,
    private val preferences: PreferencesStore,
) : ViewModel() {
    private val _state = MutableStateFlow(LanguagePacksUiState())
    val state: StateFlow<LanguagePacksUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun setFilter(query: String) {
        _state.update { it.copy(filter = query) }
    }

    fun setAllowMobileData(allowed: Boolean) {
        preferences.allowMobileDataDownloads = allowed
        _state.update { it.copy(allowMobileData = allowed) }
    }

    fun refresh() {
        viewModelScope.launch {
            val offlineLanguages = LanguageCatalog.all.filter { it.supportsOffline }
            val items = offlineLanguages.map { lang ->
                LanguagePackItem(
                    language = lang,
                    isDownloaded = repository.isDownloaded(lang.code),
                    isDownloading = false,
                    progress = 0f,
                )
            }
            _state.update {
                it.copy(
                    items = items,
                    allowMobileData = preferences.allowMobileDataDownloads,
                )
            }
        }
    }

    fun download(code: String) {
        viewModelScope.launch {
            updateItem(code) { it.copy(isDownloading = true, progress = 0.1f, error = null) }
            runCatching {
                repository.downloadLanguage(code) { progress ->
                    updateItem(code) { it.copy(progress = progress) }
                }
            }.onSuccess {
                updateItem(code) {
                    it.copy(isDownloading = false, isDownloaded = true, progress = 1f)
                }
            }.onFailure { e ->
                updateItem(code) {
                    it.copy(isDownloading = false, error = e.message ?: "Download failed")
                }
            }
        }
    }

    private fun updateItem(code: String, transform: (LanguagePackItem) -> LanguagePackItem) {
        _state.update { state ->
            state.copy(
                items = state.items.map { item ->
                    if (item.language.code == code) transform(item) else item
                },
            )
        }
    }
}
