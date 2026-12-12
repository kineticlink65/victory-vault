package com.xevzoxe6.demgeb.data.sample

import com.xevzoxe6.demgeb.domain.model.TrophyKind
import com.xevzoxe6.demgeb.domain.model.TrophyProfile

object SampleData {

    val vaultCatalogue: List<TrophyProfile> = listOf(
        TrophyProfile(kind = TrophyKind.CUP, spriteSlot = 2, chargeWeight = 1.00f),
        TrophyProfile(kind = TrophyKind.PLATE, spriteSlot = 3, chargeWeight = 1.08f),
        TrophyProfile(kind = TrophyKind.MEDALLION, spriteSlot = 4, chargeWeight = 0.94f)
    )
}
