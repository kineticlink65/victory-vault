package com.xevzoxe6.demgeb.presentation.gameover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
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
import com.xevzoxe6.demgeb.core.ui.PrimaryButton
import com.xevzoxe6.demgeb.core.ui.SecondaryButton
import com.xevzoxe6.demgeb.core.ui.StatCard
import com.xevzoxe6.demgeb.core.ui.VaultBackground
import com.xevzoxe6.demgeb.core.ui.VaultFormat
import com.xevzoxe6.demgeb.domain.model.RunOutcome

@Composable
fun GameOverRoute(
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    GameOverScreen(state = state, onPlayAgain = onPlayAgain, onMenu = onMenu)
}

@Composable
fun GameOverScreen(
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val result = state.result
    val outcome = result?.outcome ?: RunOutcome.VAULT_SEALED
    val clean = outcome == RunOutcome.EXTRACTION_CLEAN || outcome == RunOutcome.PRACTICE_LOGGED
    val accent = if (clean) VaultPalette.Gold else VaultPalette.Alert

    val elapsed = result?.elapsedMs ?: 0L
    val scans = result?.scans ?: 0
    val cleanLocks = result?.cleanLocks ?: 0
    val visibleStats = listOf(elapsed > 0L, scans > 0, cleanLocks > 0).count { it }

    VaultBackground(
        overlay = listOf(
            VaultPalette.Base.copy(alpha = 0.80f),
            VaultPalette.Surface.copy(alpha = 0.88f)
        ),
        blobPrimary = accent.copy(alpha = 0.18f),
        blobSecondary = VaultPalette.Violet.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(headlineFor(outcome)),
                style = MaterialTheme.typography.displaySmall,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(subtitleFor(outcome)),
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (visibleStats >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (elapsed > 0L) {
                        StatCard(
                            label = stringResource(R.string.stat_time),
                            value = stringResource(
                                R.string.value_clock,
                                VaultFormat.minutes(elapsed),
                                VaultFormat.seconds(elapsed)
                            ),
                            accent = VaultPalette.Gold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (scans > 0) {
                        StatCard(
                            label = stringResource(R.string.stat_scans),
                            value = stringResource(
                                R.string.value_fraction,
                                scans,
                                GameConfig.TROPHY_COUNT
                            ),
                            accent = VaultPalette.Cyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (cleanLocks > 0) {
                        StatCard(
                            label = stringResource(R.string.stat_clean_locks),
                            value = stringResource(R.string.value_number, cleanLocks),
                            accent = VaultPalette.Violet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            ContactLogCard(
                breaks = result?.breaks.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(modifier = Modifier.height(18.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_scan_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = null,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun headlineFor(outcome: RunOutcome): Int = when (outcome) {
    RunOutcome.EXTRACTION_CLEAN -> R.string.outcome_clean
    RunOutcome.SPOTTED -> R.string.outcome_spotted
    RunOutcome.VAULT_SEALED -> R.string.outcome_sealed
    RunOutcome.PRACTICE_LOGGED -> R.string.outcome_practice
}

private fun subtitleFor(outcome: RunOutcome): Int = when (outcome) {
    RunOutcome.EXTRACTION_CLEAN -> R.string.outcome_clean_note
    RunOutcome.SPOTTED -> R.string.outcome_spotted_note
    RunOutcome.VAULT_SEALED -> R.string.outcome_sealed_note
    RunOutcome.PRACTICE_LOGGED -> R.string.outcome_practice_note
}
