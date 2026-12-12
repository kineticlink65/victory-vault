package com.xevzoxe6.demgeb.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.di.AppViewModelFactory
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.VaultBackground

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory.factory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    SplashScreen(finished = finished, onFinished = onFinished)
}

@Composable
fun SplashScreen(finished: Boolean, onFinished: () -> Unit) {
    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    val transition = rememberInfiniteTransition(label = "splash_loop")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_pulse"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_breathe"
    )

    VaultBackground(
        overlay = listOf(
            VaultPalette.Base.copy(alpha = 0.94f),
            VaultPalette.Surface.copy(alpha = 0.90f),
            VaultPalette.Base.copy(alpha = 0.97f)
        ),
        blobPrimary = VaultPalette.Violet.copy(alpha = 0.12f),
        blobSecondary = VaultPalette.Cyan.copy(alpha = 0.06f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerStroke = 2.dp.toPx()
                    val innerStroke = 1.dp.toPx()
                    drawCircle(
                        color = VaultPalette.Violet.copy(alpha = 0.22f),
                        radius = size.minDimension / 2f - outerStroke,
                        style = Stroke(width = outerStroke)
                    )
                    drawCircle(
                        color = VaultPalette.Cyan.copy(alpha = 0.35f),
                        radius = size.minDimension / 2f - 22.dp.toPx(),
                        style = Stroke(width = innerStroke)
                    )
                    val inset = outerStroke * 2f
                    drawArc(
                        color = VaultPalette.Cyan,
                        startAngle = sweepAngle,
                        sweepAngle = 48f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(75.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    VaultPalette.Violet.copy(alpha = 0.30f),
                                    VaultPalette.Base.copy(alpha = 0f)
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(136.dp)
                        .alpha(0.70f + pulse * 0.30f)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displayLarge,
                color = VaultPalette.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(40.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp),
                color = VaultPalette.Cyan,
                trackColor = VaultPalette.SurfaceRaised
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextMuted,
                modifier = Modifier.alpha(pulse)
            )

            Spacer(modifier = Modifier.height(26.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                val span = 26.dp.toPx() * breathe
                val stroke = 2.dp.toPx()
                val colour = VaultPalette.Cyan.copy(alpha = 0.40f)
                drawLine(colour, Offset(0f, 0f), Offset(span, 0f), stroke)
                drawLine(colour, Offset(0f, 0f), Offset(0f, span), stroke)
                drawLine(colour, Offset(size.width, 0f), Offset(size.width - span, 0f), stroke)
                drawLine(colour, Offset(size.width, 0f), Offset(size.width, span), stroke)
            }
        }
    }
}
