package com.alltranslator.data

import com.alltranslator.domain.TranslationEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HistoryRepository(private val preferences: PreferencesStore) {
    private val _entries = MutableStateFlow(preferences.loadHistory())
    val entries: StateFlow<List<TranslationEntry>> = _entries.asStateFlow()

    fun add(entry: TranslationEntry) {
        val updated = listOf(entry) + _entries.value.filter { it.id != entry.id }
        _entries.value = updated
        preferences.saveHistory(updated)
    }

    fun delete(id: String) {
        val updated = _entries.value.filter { it.id != id }
        _entries.value = updated
        preferences.saveHistory(updated)
    }

    fun clear() {
        _entries.value = emptyList()
        preferences.saveHistory(emptyList())
    }

    fun update(id: String, newSourceText: String, newTranslatedText: String) {
        val updated = _entries.value.map { entry ->
            if (entry.id == id) {
                entry.copy(sourceText = newSourceText, translatedText = newTranslatedText)
            } else entry
        }
        _entries.value = updated
        preferences.saveHistory(updated)
    }
}
