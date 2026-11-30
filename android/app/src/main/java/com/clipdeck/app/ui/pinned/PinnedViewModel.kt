package com.clipdeck.app.ui.pinned

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.clipdeck.app.data.ClipDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PinnedViewModel(private val clipDao: ClipDao) : ViewModel() {
    val uiState: StateFlow<PinnedUiState> = clipDao.observePinned()
        .map { PinnedUiState(clips = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PinnedUiState(isLoading = true))

    companion object {
        fun factory(clipDao: ClipDao): ViewModelProvider.Factory = viewModelFactory {
            initializer { PinnedViewModel(clipDao) }
        }
    }
}
