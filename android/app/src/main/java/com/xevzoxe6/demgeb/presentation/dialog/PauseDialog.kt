package com.xevzoxe6.demgeb.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.core.ui.PrimaryButton
import com.xevzoxe6.demgeb.core.ui.SecondaryButton

@Composable
fun PauseDialog(
    scansLabel: String,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        shape = RoundedCornerShape(20.dp),
        containerColor = VaultPalette.Surface,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.TextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.pause_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = VaultPalette.TextSecondary
                )
                Text(
                    text = scansLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = VaultPalette.Cyan
                )
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.cta_resume),
                    onClick = onResume,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    )
}
