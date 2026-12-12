package com.xevzoxe6.demgeb.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.domain.model.RunPhase
import com.xevzoxe6.demgeb.domain.model.RunState
import com.xevzoxe6.demgeb.domain.model.Trophy
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val RAD = 0.017453292f

@Composable
fun VaultBoard(
    run: RunState,
    markersEnabled: Boolean,
    vaultSize: Dp,
    onSteer: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val frame = 12.dp
    val inner = vaultSize - frame * 2
    val density = LocalDensity.current
    val radiusPx = with(density) { (inner / 2).toPx() }

    Surface(
        modifier = modifier.size(vaultSize),
        shape = RoundedCornerShape(24.dp),
        color = VaultPalette.Surface.copy(alpha = 0.72f),
        border = BorderStroke(2.dp, VaultPalette.Violet.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(inner)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { position -> onSteer(toUnit(position.x, radiusPx), toUnit(position.y, radiusPx)) },
                            onDrag = { change, _ ->
                                change.consume()
                                onSteer(toUnit(change.position.x, radiusPx), toUnit(change.position.y, radiusPx))
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { position ->
                            onSteer(toUnit(position.x, radiusPx), toUnit(position.y, radiusPx))
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawVault(run, markersEnabled)
                }

                run.trophies.forEach { trophy ->
                    TrophySprite(trophy = trophy, run = run, radiusPx = radiusPx)
                }

                HatchSprite(run = run, radiusPx = radiusPx)
                DroneSprite(run = run, radiusPx = radiusPx)
            }
        }
    }
}

private fun toUnit(value: Float, radiusPx: Float): Float = (value - radiusPx) / radiusPx

private fun DrawScope.drawVault(run: RunState, markersEnabled: Boolean) {
    val radius = size.minDimension / 2f
    val centre = Offset(size.width / 2f, size.height / 2f)

    for (ring in 1..14) {
        drawCircle(
            color = VaultPalette.SurfaceRaised.copy(alpha = 0.55f),
            radius = radius * ring / 14f,
            center = centre,
            style = Stroke(width = 1.dp.toPx())
        )
    }
    for (spoke in 0 until 12) {
        val angle = spoke * 30f * RAD
        drawLine(
            color = Color.White.copy(alpha = 0.08f),
            start = centre,
            end = Offset(centre.x + cos(angle) * radius, centre.y + sin(angle) * radius),
            strokeWidth = 1.dp.toPx()
        )
    }

    val innerRatio = GameConfig.BEAM_INNER_RATIO
    val annulusWidth = radius * (1f - innerRatio)
    drawCircle(
        color = VaultPalette.SurfaceCool.copy(alpha = 0.40f),
        radius = radius * (1f + innerRatio) / 2f,
        center = centre,
        style = Stroke(width = annulusWidth)
    )
    drawCircle(
        color = VaultPalette.Alert.copy(alpha = 0.25f),
        radius = radius * innerRatio,
        center = centre,
        style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
        )
    )

    val beamAlpha = if (run.mode == RunMode.PRACTICE) 0.18f else 0.55f
    drawArc(
        brush = Brush.radialGradient(
            colors = listOf(
                VaultPalette.Alert.copy(alpha = 0f),
                VaultPalette.Alert.copy(alpha = beamAlpha)
            ),
            center = centre,
            radius = radius
        ),
        startAngle = run.patrolDeg - GameConfig.BEAM_WIDTH_DEG / 2f,
        sweepAngle = GameConfig.BEAM_WIDTH_DEG,
        useCenter = true,
        topLeft = Offset(centre.x - radius, centre.y - radius),
        size = Size(radius * 2f, radius * 2f)
    )
    val leadAngle = (run.patrolDeg + GameConfig.BEAM_WIDTH_DEG / 2f) * RAD
    drawLine(
        color = VaultPalette.Alert.copy(alpha = if (run.mode == RunMode.PRACTICE) 0.25f else 0.9f),
        start = Offset(
            centre.x + cos(leadAngle) * radius * innerRatio,
            centre.y + sin(leadAngle) * radius * innerRatio
        ),
        end = Offset(centre.x + cos(leadAngle) * radius, centre.y + sin(leadAngle) * radius),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )

    val turntableRadius = radius * 0.56f
    drawCircle(
        color = VaultPalette.SurfaceRaised.copy(alpha = 0.70f),
        radius = turntableRadius,
        center = centre
    )
    drawCircle(
        color = VaultPalette.Gold.copy(alpha = 0.30f),
        radius = turntableRadius,
        center = centre,
        style = Stroke(width = 1.dp.toPx())
    )
    for (mark in 0 until 8) {
        val angle = (run.turntableDeg + mark * 45f) * RAD
        drawLine(
            color = VaultPalette.Gold.copy(alpha = 0.22f),
            start = Offset(
                centre.x + cos(angle) * turntableRadius * 0.82f,
                centre.y + sin(angle) * turntableRadius * 0.82f
            ),
            end = Offset(
                centre.x + cos(angle) * turntableRadius,
                centre.y + sin(angle) * turntableRadius
            ),
            strokeWidth = 2.dp.toPx()
        )
    }

    run.trophies.forEach { trophy ->
        val angle = (trophy.angleDeg + run.turntableDeg) * RAD
        val px = centre.x + cos(angle) * radius * GameConfig.PEDESTAL_RATIO
        val py = centre.y + sin(angle) * radius * GameConfig.PEDESTAL_RATIO
        val plinth = 22.dp.toPx()
        drawCircle(
            color = VaultPalette.SurfaceCool.copy(alpha = 0.85f),
            radius = plinth,
            center = Offset(px, py + plinth * 0.7f)
        )
        drawCircle(
            color = VaultPalette.Gold.copy(alpha = 0.45f),
            radius = plinth,
            center = Offset(px, py + plinth * 0.7f),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }

    val activeIndex = run.activeIndex
    run.trophies.forEach { trophy ->
        val angle = (trophy.angleDeg + run.turntableDeg) * RAD
        val px = centre.x + cos(angle) * radius * GameConfig.PEDESTAL_RATIO
        val py = centre.y + sin(angle) * radius * GameConfig.PEDESTAL_RATIO
        if (trophy.certified) {
            drawCircle(
                color = VaultPalette.Gold,
                radius = 30.dp.toPx(),
                center = Offset(px, py),
                style = Stroke(width = 2.dp.toPx())
            )
            val tick = 7.dp.toPx()
            drawLine(
                color = VaultPalette.Gold,
                start = Offset(px - tick, py + 22.dp.toPx()),
                end = Offset(px - tick * 0.2f, py + 22.dp.toPx() + tick * 0.7f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = VaultPalette.Gold,
                start = Offset(px - tick * 0.2f, py + 22.dp.toPx() + tick * 0.7f),
                end = Offset(px + tick, py + 22.dp.toPx() - tick * 0.7f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        } else if (trophy.index == activeIndex) {
            val pulse = sin(6.2832f * GameConfig.OUTLINE_PULSE_HZ * run.elapsedMs / 1000f + trophy.pulsePhase)
            val rx = (GameConfig.OUTLINE_RX + GameConfig.OUTLINE_PULSE * pulse) * radius
            val ry = (GameConfig.OUTLINE_RY + GameConfig.OUTLINE_PULSE * pulse * 0.7f) * radius
            val colour = if (run.contact) VaultPalette.Cyan else VaultPalette.Gold
            val width = if (run.contact) 3.dp.toPx() else 2.dp.toPx()
            rotate(degrees = trophy.outlineRotationDeg + run.turntableDeg, pivot = Offset(px, py)) {
                if (run.contact) {
                    drawOval(
                        color = VaultPalette.Cyan.copy(alpha = 0.18f),
                        topLeft = Offset(px - rx - 6f, py - ry - 6f),
                        size = Size(rx * 2f + 12f, ry * 2f + 12f)
                    )
                }
                drawOval(
                    color = colour,
                    topLeft = Offset(px - rx, py - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = width)
                )
            }
        }
    }

    if (markersEnabled) {
        run.markers.forEach { marker ->
            drawCircle(
                color = VaultPalette.Alert.copy(alpha = 0.75f),
                radius = 2.5.dp.toPx(),
                center = Offset(centre.x + marker.x * radius, centre.y + marker.y * radius)
            )
        }
    }

    run.trail.forEachIndexed { index, point ->
        drawCircle(
            color = VaultPalette.Cyan.copy(alpha = 0.30f - index * 0.09f),
            radius = (5 - index).coerceAtLeast(2).dp.toPx(),
            center = Offset(centre.x + point.x * radius, centre.y + point.y * radius)
        )
    }

    if (run.phase == RunPhase.IDLE) {
        drawCircle(
            color = VaultPalette.Cyan.copy(alpha = 0.35f),
            radius = 26.dp.toPx(),
            center = centre,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
private fun TrophySprite(trophy: Trophy, run: RunState, radiusPx: Float) {
    val angle = (trophy.angleDeg + run.turntableDeg) * RAD
    val x = cos(angle) * radiusPx * GameConfig.PEDESTAL_RATIO
    val y = sin(angle) * radiusPx * GameConfig.PEDESTAL_RATIO
    val painter = painterResource(spriteFor(trophy.spriteSlot))
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = stringResource(R.string.cd_trophy),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .size(64.dp)
                .alpha(if (trophy.certified) 1f else 0.92f)
        )
    }
}

@Composable
private fun HatchSprite(run: RunState, radiusPx: Float) {
    val angle = run.layout.hatchAngleDeg * RAD
    val x = cos(angle) * radiusPx * GameConfig.HATCH_RING_RATIO
    val y = sin(angle) * radiusPx * GameConfig.HATCH_RING_RATIO
    val accent = if (run.hatchOpen) VaultPalette.Cyan else VaultPalette.TextMuted
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val length = 14.dp.toPx()
                val stroke = 2.dp.toPx()
                val w = size.width
                val h = size.height
                drawLine(accent, Offset(0f, 0f), Offset(length, 0f), stroke)
                drawLine(accent, Offset(0f, 0f), Offset(0f, length), stroke)
                drawLine(accent, Offset(w, 0f), Offset(w - length, 0f), stroke)
                drawLine(accent, Offset(w, 0f), Offset(w, length), stroke)
                drawLine(accent, Offset(0f, h), Offset(length, h), stroke)
                drawLine(accent, Offset(0f, h), Offset(0f, h - length), stroke)
                drawLine(accent, Offset(w, h), Offset(w - length, h), stroke)
                drawLine(accent, Offset(w, h), Offset(w, h - length), stroke)
            }
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_hatch),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(40.dp)
                    .alpha(if (run.hatchOpen) 1f else 0.55f)
            )
        }
    }
}

@Composable
private fun DroneSprite(run: RunState, radiusPx: Float) {
    val x = run.drone.x * radiusPx
    val y = run.drone.y * radiusPx
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_drone),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .size(52.dp)
                .rotate(run.bankDeg)
        )
    }
}

private fun spriteFor(slot: Int): Int = when (slot) {
    2 -> R.drawable.sprite_2
    3 -> R.drawable.sprite_3
    else -> R.drawable.sprite_4
}
