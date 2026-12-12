package com.xevzoxe6.demgeb.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.PrimaryButton
import com.xevzoxe6.demgeb.core.ui.ScanRing
import com.xevzoxe6.demgeb.core.ui.VaultFormat
import com.xevzoxe6.demgeb.domain.model.RunPhase
import com.xevzoxe6.demgeb.domain.model.RunState

@Composable
fun ControlBar(
    run: RunState,
    onAction: () -> Unit,
    onBrakeHold: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val flying = run.phase == RunPhase.PLAYING && !run.extractReady

    LaunchedEffect(pressed, flying) {
        onBrakeHold(pressed && flying)
    }

    val actionText = when {
        run.phase == RunPhase.IDLE -> stringResource(R.string.cta_go)
        run.extractReady -> stringResource(R.string.cta_extract)
        else -> stringResource(R.string.cta_brake)
    }
    val brakeState = stringResource(R.string.state_brake_engaged)
    val readyState = stringResource(R.string.state_brake_ready)
    val charge = run.activeTrophy?.charge ?: 1f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp),
        shape = RoundedCornerShape(22.dp),
        color = VaultPalette.Surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, VaultPalette.Cyan.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ThrustMeter(thrust = run.thrust, depleted = run.depletedMs > 0f)

            PrimaryButton(
                text = actionText,
                onClick = onAction,
                interactionSource = interactionSource,
                gradient = if (run.extractReady) {
                    listOf(VaultPalette.Gold, VaultPalette.Gold)
                } else {
                    listOf(VaultPalette.Violet, VaultPalette.Cyan)
                },
                contentColor = if (run.extractReady) VaultPalette.Base else VaultPalette.TextPrimary,
                glow = if (run.extractReady) VaultPalette.Gold else VaultPalette.Violet,
                modifier = Modifier
                    .width(140.dp)
                    .semantics {
                        stateDescription = if (pressed && flying) brakeState else readyState
                    }
            )

            ScanRing(
                progress = charge,
                accent = if (run.contact) VaultPalette.Cyan else VaultPalette.Gold,
                label = stringResource(R.string.value_percent, VaultFormat.percent(charge)),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

@Composable
private fun ThrustMeter(thrust: Float, depleted: Boolean) {
    val accent = if (depleted) VaultPalette.Alert else VaultPalette.Cyan
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxHeight()
    ) {
        Box(
            modifier = Modifier
                .width(10.dp)
                .height(46.dp)
                .background(VaultPalette.SurfaceRaised, RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height((46f * thrust.coerceIn(0f, 1f)).dp)
                    .background(accent, RoundedCornerShape(5.dp))
            )
        }
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = stringResource(R.string.label_thrust),
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}
