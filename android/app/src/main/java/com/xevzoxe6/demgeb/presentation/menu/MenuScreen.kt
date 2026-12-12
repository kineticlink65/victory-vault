package com.xevzoxe6.demgeb.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.core.di.AppViewModelFactory
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.HudCard
import com.xevzoxe6.demgeb.core.ui.PrimaryButton
import com.xevzoxe6.demgeb.core.ui.SecondaryButton
import com.xevzoxe6.demgeb.core.ui.StatCard
import com.xevzoxe6.demgeb.core.ui.VaultBackground
import com.xevzoxe6.demgeb.core.ui.VaultFormat

@Composable
fun MenuRoute(
    onPlay: () -> Unit,
    onPractice: () -> Unit,
    onRules: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    MenuScreen(state = state, onPlay = onPlay, onPractice = onPractice, onRules = onRules)
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onPractice: () -> Unit,
    onRules: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "menu_loop")
    val bracketAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.80f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menu_bracket"
    )

    VaultBackground(
        overlay = listOf(
            VaultPalette.Base.copy(alpha = 0.70f),
            VaultPalette.SurfaceRaised.copy(alpha = 0.76f),
            VaultPalette.SurfaceCool.copy(alpha = 0.84f)
        ),
        blobPrimary = VaultPalette.Violet.copy(alpha = 0.18f),
        blobSecondary = VaultPalette.Cyan.copy(alpha = 0.10f)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = VaultPalette.TextPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VaultPalette.SurfaceRaised.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, VaultPalette.Violet.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = stringResource(R.string.menu_clearance),
                        style = MaterialTheme.typography.labelSmall,
                        color = VaultPalette.Gold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            HudCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp),
                borderColor = VaultPalette.Violet.copy(alpha = 0.40f),
                bracketColor = VaultPalette.Cyan.copy(alpha = bracketAlpha)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 14.dp)
                        .size(92.dp)
                        .alpha(0.18f)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.menu_tile_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = VaultPalette.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.menu_tile_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = VaultPalette.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryButton(
                        text = stringResource(R.string.cta_play),
                        onClick = onPlay,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (state.showStats) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best_time),
                        value = stringResource(
                            R.string.value_clock,
                            VaultFormat.minutes(state.bestExtractionMs),
                            VaultFormat.seconds(state.bestExtractionMs)
                        ),
                        accent = VaultPalette.Gold,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_clean_locks),
                        value = stringResource(
                            R.string.value_fraction,
                            state.bestCleanLocks,
                            GameConfig.TROPHY_COUNT
                        ),
                        accent = VaultPalette.Cyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModeTile(
                    caption = stringResource(R.string.menu_practice_hint),
                    buttonText = stringResource(R.string.cta_practice),
                    accent = VaultPalette.Cyan,
                    onClick = onPractice,
                    modifier = Modifier.weight(1f)
                )
                ModeTile(
                    caption = stringResource(R.string.menu_rules_hint),
                    buttonText = stringResource(R.string.cta_rules),
                    accent = VaultPalette.Gold,
                    onClick = onRules,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.menu_footer),
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextMuted,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ModeTile(
    caption: String,
    buttonText: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HudCard(
        modifier = modifier.height(116.dp),
        containerColor = VaultPalette.Surface.copy(alpha = 0.78f),
        borderColor = accent.copy(alpha = 0.32f),
        bracketColor = accent.copy(alpha = 0.30f),
        corner = 18.dp,
        bracketLength = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = buttonText,
                onClick = onClick,
                accent = accent,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
