package com.xevzoxe6.demgeb.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.core.di.AppViewModelFactory
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.BreakStyle
import com.xevzoxe6.demgeb.core.ui.TelemetryLine
import com.xevzoxe6.demgeb.core.ui.VaultBackground
import com.xevzoxe6.demgeb.core.ui.VaultFormat
import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.domain.model.RunPhase
import com.xevzoxe6.demgeb.presentation.dialog.PauseDialog

@Composable
fun GameRoute(
    mode: RunMode,
    onFinished: () -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(mode) {
        gameViewModel.prepare(mode)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            if (event is GameEvent.Finished) onFinished()
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onAction = gameViewModel::onActionPressed,
        onBrakeHold = gameViewModel::setBrakeHold,
        onSteer = gameViewModel::steer,
        onPause = gameViewModel::pause,
        onResume = gameViewModel::resume,
        onMenu = {
            gameViewModel.abandon()
            onMenu()
        }
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onAction: () -> Unit,
    onBrakeHold: (Boolean) -> Unit,
    onSteer: (Float, Float) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val run = state.run
    val configuration = LocalConfiguration.current
    val vaultSize = minOf(
        configuration.screenWidthDp.dp - 32.dp,
        380.dp,
        (configuration.screenHeightDp.dp - 300.dp)
    ).coerceAtLeast(220.dp)

    val scansLabel = stringResource(
        R.string.game_scans,
        run?.scans ?: 0,
        GameConfig.TROPHY_COUNT
    )

    VaultBackground(
        overlay = listOf(
            VaultPalette.Base.copy(alpha = 0.82f),
            VaultPalette.Surface.copy(alpha = 0.78f),
            VaultPalette.Base.copy(alpha = 0.90f)
        ),
        blobPrimary = VaultPalette.Cyan.copy(alpha = 0.10f),
        blobSecondary = VaultPalette.Violet.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_pause),
                        contentDescription = stringResource(R.string.cd_pause),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (state.mode == RunMode.PRACTICE) {
                        Text(
                            text = stringResource(R.string.game_practice_mode),
                            style = MaterialTheme.typography.labelSmall,
                            color = VaultPalette.TextSecondary
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(6.dp)
                                .background(VaultPalette.SurfaceRaised, RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(140.dp * (1f - (run?.patrolProgress ?: 0f)))
                                    .height(6.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(VaultPalette.Gold, VaultPalette.Alert)
                                        ),
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = stringResource(
                                R.string.game_patrol_clock,
                                VaultFormat.minutes(remainingMs(run?.elapsedMs ?: 0f)),
                                VaultFormat.seconds(remainingMs(run?.elapsedMs ?: 0f))
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = VaultPalette.TextSecondary
                        )
                    }
                }

                Text(
                    text = scansLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = VaultPalette.Cyan,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                TickerRow(state = state)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (run != null) {
                    VaultBoard(
                        run = run,
                        markersEnabled = state.markersEnabled,
                        vaultSize = vaultSize,
                        onSteer = onSteer
                    )
                }
            }

            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            )

            if (run != null) {
                ControlBar(
                    run = run,
                    onAction = onAction,
                    onBrakeHold = onBrakeHold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (state.paused && run != null && run.phase != RunPhase.FINISHED) {
        PauseDialog(
            scansLabel = scansLabel,
            onResume = onResume,
            onMenu = onMenu
        )
    }
}

@Composable
private fun TickerRow(state: GameUiState) {
    val run = state.run
    val lastBreak = run?.lastBreak
    when {
        run == null || run.phase == RunPhase.IDLE -> TelemetryLine(
            text = stringResource(R.string.game_ticker_idle),
            accent = VaultPalette.TextSecondary
        )

        run.contact -> TelemetryLine(
            text = stringResource(
                R.string.game_ticker_contact,
                VaultFormat.percent(run.activeTrophy?.charge ?: 0f)
            ),
            accent = VaultPalette.Cyan
        )

        lastBreak != null -> TelemetryLine(
            text = stringResource(
                R.string.game_ticker_break,
                stringResource(BreakStyle.label(lastBreak.cause)),
                lastBreak.chargeLostPercent
            ),
            accent = BreakStyle.colour(lastBreak.cause)
        )

        else -> TelemetryLine(
            text = stringResource(R.string.game_ticker_scanning),
            accent = VaultPalette.Gold
        )
    }
}

private fun remainingMs(elapsedMs: Float): Long =
    (GameConfig.PATROL_CIRCUIT_MS - elapsedMs).coerceAtLeast(0f).toLong()
