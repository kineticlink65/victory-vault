package com.xevzoxe6.demgeb.presentation.gameover

import com.xevzoxe6.demgeb.domain.model.RunResult
import com.xevzoxe6.demgeb.domain.model.VaultStats

data class GameOverUiState(
    val result: RunResult? = null,
    val stats: VaultStats = VaultStats()
)
