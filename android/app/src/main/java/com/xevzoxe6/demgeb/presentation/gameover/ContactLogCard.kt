package com.xevzoxe6.demgeb.presentation.gameover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.BreakStyle
import com.xevzoxe6.demgeb.core.ui.HudCard
import com.xevzoxe6.demgeb.core.ui.TelemetryLine
import com.xevzoxe6.demgeb.domain.model.BreakEvent

@Composable
fun ContactLogCard(
    breaks: List<BreakEvent>,
    modifier: Modifier = Modifier
) {
    HudCard(
        modifier = modifier,
        containerColor = VaultPalette.Surface.copy(alpha = 0.85f),
        borderColor = VaultPalette.Alert.copy(alpha = 0.30f),
        bracketColor = VaultPalette.Alert.copy(alpha = 0.28f),
        corner = 18.dp,
        bracketLength = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.log_title),
                style = MaterialTheme.typography.labelSmall,
                color = VaultPalette.TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (breaks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.log_empty),
                        style = MaterialTheme.typography.labelSmall,
                        color = VaultPalette.Cyan
                    )
                }
            } else {
                breaks.asReversed().take(GameConfig.MAX_LOG_ROWS).forEach { event ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelemetryLine(
                            text = stringResource(
                                R.string.log_row,
                                stringResource(BreakStyle.kindLabel(event.kind)),
                                stringResource(BreakStyle.label(event.cause)),
                                event.chargeLostPercent
                            ),
                            accent = BreakStyle.colour(event.cause)
                        )
                    }
                }
            }
        }
    }
}
