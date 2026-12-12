package com.xevzoxe6.demgeb.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xevzoxe6.demgeb.core.di.AppViewModelFactory
import com.xevzoxe6.demgeb.core.navigation.Screen
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.presentation.game.GameRoute
import com.xevzoxe6.demgeb.presentation.gameover.GameOverRoute
import com.xevzoxe6.demgeb.presentation.menu.MenuRoute
import com.xevzoxe6.demgeb.presentation.rules.RulesRoute
import com.xevzoxe6.demgeb.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultPalette.Base)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(320)) + scaleIn(initialScale = 0.98f, animationSpec = tween(320)))
                    .togetherWith(fadeOut(tween(240)) + scaleOut(targetScale = 1.04f, animationSpec = tween(240)))
            },
            label = "app_screen"
        ) { current ->
            when (current) {
                Screen.Splash -> SplashRoute(
                    onFinished = { appViewModel.replace(Screen.Menu) }
                )

                Screen.Menu -> MenuRoute(
                    onPlay = { appViewModel.navigate(Screen.Game(RunMode.PATROL)) },
                    onPractice = { appViewModel.navigate(Screen.Game(RunMode.PRACTICE)) },
                    onRules = { appViewModel.navigate(Screen.Rules) }
                )

                is Screen.Game -> GameRoute(
                    mode = current.mode,
                    onFinished = { appViewModel.replace(Screen.GameOver(current.mode)) },
                    onMenu = { appViewModel.home() }
                )

                is Screen.GameOver -> GameOverRoute(
                    onPlayAgain = { appViewModel.replace(Screen.Game(current.mode)) },
                    onMenu = { appViewModel.home() }
                )

                Screen.Rules -> RulesRoute(
                    onMenu = { appViewModel.home() }
                )
            }
        }
    }
}
