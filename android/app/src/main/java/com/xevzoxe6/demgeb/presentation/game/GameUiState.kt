package com.xevzoxe6.demgeb.presentation.game

import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.domain.model.RunState

data class GameUiState(
    val run: RunState? = null,
    val mode: RunMode = RunMode.PATROL,
    val paused: Boolean = false,
    val markersEnabled: Boolean = true
)

sealed interface GameEvent {
    data object Finished : GameEvent
}
