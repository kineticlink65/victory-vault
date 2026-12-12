package com.xevzoxe6.demgeb.presentation.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xevzoxe6.demgeb.domain.repository.VaultRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RulesUiState(val contactMarkersEnabled: Boolean = true)

class RulesViewModel(private val vaultRepository: VaultRepository) : ViewModel() {

    val state: StateFlow<RulesUiState> = vaultRepository.contactMarkers
        .map { RulesUiState(contactMarkersEnabled = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = RulesUiState()
        )

    fun setContactMarkers(enabled: Boolean) {
        vaultRepository.setContactMarkers(enabled)
    }
}
