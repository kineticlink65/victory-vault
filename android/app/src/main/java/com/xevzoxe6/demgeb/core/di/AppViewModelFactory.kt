package com.xevzoxe6.demgeb.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xevzoxe6.demgeb.presentation.app.AppViewModel
import com.xevzoxe6.demgeb.presentation.game.GameViewModel
import com.xevzoxe6.demgeb.presentation.gameover.GameOverViewModel
import com.xevzoxe6.demgeb.presentation.menu.MenuViewModel
import com.xevzoxe6.demgeb.presentation.rules.RulesViewModel
import com.xevzoxe6.demgeb.presentation.splash.SplashViewModel

object AppViewModelFactory {

    val factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AppViewModel() }
        initializer { SplashViewModel() }
        initializer { MenuViewModel(ServiceLocator.vaultRepository) }
        initializer {
            GameViewModel(
                vaultRepository = ServiceLocator.vaultRepository,
                generateVaultLayout = ServiceLocator.generateVaultLayout,
                advanceRun = ServiceLocator.advanceRun,
                saveRunResult = ServiceLocator.saveRunResult
            )
        }
        initializer { GameOverViewModel(ServiceLocator.vaultRepository) }
        initializer { RulesViewModel(ServiceLocator.vaultRepository) }
    }
}
