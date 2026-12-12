package com.xevzoxe6.demgeb.core.navigation

import com.xevzoxe6.demgeb.domain.model.RunMode

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val mode: RunMode) : Screen
    data class GameOver(val mode: RunMode) : Screen
    data object Rules : Screen
}
