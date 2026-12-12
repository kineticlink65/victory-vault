package com.xevzoxe6.demgeb.presentation.rules

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.di.AppViewModelFactory
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.HudCard
import com.xevzoxe6.demgeb.core.ui.SecondaryButton
import com.xevzoxe6.demgeb.core.ui.VaultBackground

@Composable
fun RulesRoute(onMenu: () -> Unit) {
    val rulesViewModel: RulesViewModel = viewModel(factory = AppViewModelFactory.factory)
    val state by rulesViewModel.state.collectAsStateWithLifecycle()
    RulesScreen(
        state = state,
        onToggleMarkers = rulesViewModel::setContactMarkers,
        onMenu = onMenu
    )
}

@Composable
fun RulesScreen(
    state: RulesUiState,
    onToggleMarkers: (Boolean) -> Unit,
    onMenu: () -> Unit
) {
    val markersOn = stringResource(R.string.state_markers_on)
    val markersOff = stringResource(R.string.state_markers_off)

    VaultBackground(
        overlay = listOf(
            VaultPalette.SurfaceCool.copy(alpha = 0.84f),
            VaultPalette.Base.copy(alpha = 0.90f)
        ),
        blobPrimary = VaultPalette.Cyan.copy(alpha = 0.14f),
        blobSecondary = VaultPalette.Violet.copy(alpha = 0.10f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            RuleCard(
                step = stringResource(R.string.rules_step_one),
                body = stringResource(R.string.rules_body_one),
                accent = VaultPalette.Cyan,
                glyph = RuleGlyph.PILOT
            )
            Spacer(modifier = Modifier.height(12.dp))
            RuleCard(
                step = stringResource(R.string.rules_step_two),
                body = stringResource(R.string.rules_body_two),
                accent = VaultPalette.Gold,
                glyph = RuleGlyph.SCAN
            )
            Spacer(modifier = Modifier.height(12.dp))
            RuleCard(
                step = stringResource(R.string.rules_step_three),
                body = stringResource(R.string.rules_body_three),
                accent = VaultPalette.Alert,
                glyph = RuleGlyph.EXIT
            )

            Spacer(modifier = Modifier.height(18.dp))

            HudCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                containerColor = VaultPalette.Surface.copy(alpha = 0.82f),
                borderColor = VaultPalette.Violet.copy(alpha = 0.30f),
                bracketColor = VaultPalette.Violet.copy(alpha = 0.26f),
                corner = 16.dp,
                bracketLength = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.rules_markers_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = VaultPalette.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.rules_markers_caption),
                            style = MaterialTheme.typography.labelSmall,
                            color = VaultPalette.TextMuted
                        )
                    }
                    Switch(
                        checked = state.contactMarkersEnabled,
                        onCheckedChange = onToggleMarkers,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VaultPalette.Base,
                            checkedTrackColor = VaultPalette.Cyan,
                            uncheckedThumbColor = VaultPalette.TextMuted,
                            uncheckedTrackColor = VaultPalette.SurfaceRaised
                        ),
                        modifier = Modifier.semantics {
                            stateDescription = if (state.contactMarkersEnabled) markersOn else markersOff
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private enum class RuleGlyph { PILOT, SCAN, EXIT }

@Composable
private fun RuleCard(
    step: String,
    body: String,
    accent: Color,
    glyph: RuleGlyph
) {
    HudCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp),
        containerColor = VaultPalette.Surface.copy(alpha = 0.80f),
        borderColor = accent.copy(alpha = 0.25f),
        bracketColor = accent.copy(alpha = 0.26f),
        corner = 16.dp,
        bracketLength = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(40.dp)) {
                    val stroke = 2.dp.toPx()
                    val centre = Offset(size.width / 2f, size.height / 2f)
                    when (glyph) {
                        RuleGlyph.PILOT -> {
                            drawCircle(accent, radius = size.minDimension / 2.6f, center = centre, style = Stroke(stroke))
                            drawLine(accent, Offset(centre.x, centre.y), Offset(size.width, 0f), stroke, StrokeCap.Round)
                        }

                        RuleGlyph.SCAN -> {
                            drawOval(
                                color = accent,
                                topLeft = Offset(2f, size.height / 3f),
                                size = androidx.compose.ui.geometry.Size(size.width - 4f, size.height / 3f),
                                style = Stroke(stroke)
                            )
                            drawCircle(accent, radius = 3.dp.toPx(), center = centre)
                        }

                        RuleGlyph.EXIT -> {
                            drawArc(
                                color = accent,
                                startAngle = 200f,
                                sweepAngle = 140f,
                                useCenter = false,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                            drawLine(
                                accent,
                                Offset(centre.x, size.height * 0.55f),
                                Offset(centre.x, size.height),
                                stroke,
                                StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column {
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VaultPalette.TextSecondary
                )
            }
        }
    }
}
