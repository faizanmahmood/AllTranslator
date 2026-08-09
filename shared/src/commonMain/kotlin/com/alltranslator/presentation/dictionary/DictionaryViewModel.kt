package com.alltranslator.presentation.dictionary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alltranslator.data.remote.DictionaryApi
import com.alltranslator.domain.DictionaryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DictionaryUiState(
    val query: String = "",
    val entry: DictionaryEntry? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class DictionaryViewModel(
    private val api: DictionaryApi,
) : ViewModel() {
    private val _state = MutableStateFlow(DictionaryUiState())
    val state: StateFlow<DictionaryUiState> = _state.asStateFlow()

    fun setQuery(text: String) {
        _state.update { it.copy(query = text, error = null) }
    }

    fun lookup() {
        val word = _state.value.query.trim()
        if (word.isBlank()) {
            _state.update { it.copy(error = "Enter a word") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, entry = null) }
            runCatching { api.lookup(word) }
                .onSuccess { entry ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            entry = entry,
                            error = if (entry == null) "No definition found (English only)" else null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "Lookup failed")
                    }
                }
        }
    }
}
