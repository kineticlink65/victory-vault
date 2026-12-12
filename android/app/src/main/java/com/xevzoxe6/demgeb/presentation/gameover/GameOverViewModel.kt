package com.xevzoxe6.demgeb.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xevzoxe6.demgeb.domain.repository.VaultRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class GameOverViewModel(vaultRepository: VaultRepository) : ViewModel() {

    val state: StateFlow<GameOverUiState> =
        combine(vaultRepository.lastResult, vaultRepository.stats) { result, stats ->
            GameOverUiState(result = result, stats = stats)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameOverUiState()
        )
}
