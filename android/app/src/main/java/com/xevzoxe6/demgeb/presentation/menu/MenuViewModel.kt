package com.xevzoxe6.demgeb.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xevzoxe6.demgeb.domain.repository.VaultRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(vaultRepository: VaultRepository) : ViewModel() {

    val state: StateFlow<MenuUiState> = vaultRepository.stats
        .map { stats ->
            MenuUiState(
                bestExtractionMs = stats.bestExtractionMs,
                bestCleanLocks = stats.bestCleanLocks,
                runsCompleted = stats.runsCompleted
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MenuUiState()
        )
}
