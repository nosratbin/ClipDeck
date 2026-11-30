package com.clipdeck.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.clipdeck.app.data.Clip
import com.clipdeck.app.data.ClipRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
    private val repository: ClipRepository,
    private val pinnedCountFlow: kotlinx.coroutines.flow.Flow<Int>,
    private val clipsFlow: kotlinx.coroutines.flow.Flow<List<Clip>>,
) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<HistoryUiState> = combine(
        clipsFlow,
        pinnedCountFlow,
    ) { clips, pinnedCount -> HistoryUiState(clips = clips, isLoading = false, pinnedCount = pinnedCount) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState(isLoading = true))

    val searchResults: StateFlow<List<Clip>> = query
        .debounce(200)
        .flatMapLatest { text ->
            if (text.isBlank()) emptyFlow() else runCatching { repository.search(text) }.getOrDefault(emptyFlow())
        }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(text: String) {
        query.value = text
    }

    companion object {
        fun factory(repository: ClipRepository, pinnedCountFlow: kotlinx.coroutines.flow.Flow<Int>, clipsFlow: kotlinx.coroutines.flow.Flow<List<Clip>>): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { HistoryViewModel(repository, pinnedCountFlow, clipsFlow) }
            }
    }
}
