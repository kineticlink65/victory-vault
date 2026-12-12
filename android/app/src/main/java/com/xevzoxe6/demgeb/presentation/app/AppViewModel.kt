package com.xevzoxe6.demgeb.presentation.app

import androidx.lifecycle.ViewModel
import com.xevzoxe6.demgeb.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val screenState = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = screenState.asStateFlow()

    private val backStack = ArrayDeque<Screen>()

    fun navigate(target: Screen) {
        val current = screenState.value
        if (current != Screen.Splash) backStack.addLast(current)
        screenState.value = target
    }

    fun replace(target: Screen) {
        screenState.value = target
    }

    fun home() {
        backStack.clear()
        screenState.value = Screen.Menu
    }

    fun back(): Boolean {
        if (screenState.value == Screen.Splash) return true
        val previous = backStack.removeLastOrNull() ?: return false
        screenState.value = previous
        return true
    }
}
