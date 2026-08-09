package com.alltranslator.presentation.history

import androidx.lifecycle.ViewModel
import com.alltranslator.data.HistoryRepository
import com.alltranslator.domain.TranslationEntry
import kotlinx.coroutines.flow.StateFlow

class HistoryViewModel(
    private val historyRepository: HistoryRepository,
) : ViewModel() {
    val entries: StateFlow<List<TranslationEntry>> = historyRepository.entries

    fun delete(id: String) = historyRepository.delete(id)

    fun clearAll() = historyRepository.clear()
}
