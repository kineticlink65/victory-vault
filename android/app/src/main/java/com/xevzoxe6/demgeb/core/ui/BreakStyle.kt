package com.xevzoxe6.demgeb.core.ui

import androidx.compose.ui.graphics.Color
import com.xevzoxe6.demgeb.R
import com.xevzoxe6.demgeb.core.theme.VaultPalette
import com.xevzoxe6.demgeb.domain.model.BreakCause
import com.xevzoxe6.demgeb.domain.model.TrophyKind

object BreakStyle {

    fun label(cause: BreakCause): Int = when (cause) {
        BreakCause.OVERSHOT -> R.string.cause_overshot
        BreakCause.DRIFT -> R.string.cause_drift
        BreakCause.SPIN_LOSS -> R.string.cause_spin_loss
        BreakCause.BEAM_DODGE -> R.string.cause_beam_dodge
    }

    fun colour(cause: BreakCause): Color = when (cause) {
        BreakCause.OVERSHOT -> VaultPalette.Alert
        BreakCause.DRIFT -> VaultPalette.Gold
        BreakCause.SPIN_LOSS -> VaultPalette.Violet
        BreakCause.BEAM_DODGE -> VaultPalette.Cyan
    }

    fun kindLabel(kind: TrophyKind): Int = when (kind) {
        TrophyKind.CUP -> R.string.trophy_cup
        TrophyKind.PLATE -> R.string.trophy_plate
        TrophyKind.MEDALLION -> R.string.trophy_medallion
    }
}
