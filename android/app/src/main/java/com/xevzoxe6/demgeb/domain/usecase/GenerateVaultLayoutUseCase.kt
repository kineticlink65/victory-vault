package com.xevzoxe6.demgeb.domain.usecase

import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.domain.model.Trophy
import com.xevzoxe6.demgeb.domain.model.TrophyProfile
import com.xevzoxe6.demgeb.domain.model.VaultLayout
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GenerateVaultLayoutUseCase(private val catalogue: List<TrophyProfile>) {

    operator fun invoke(runIndex: Int, attempt: Int): VaultLayout {
        val seed = (runIndex.toLong() * 7919L) xor (attempt.toLong() * 104729L)
        val random = Random(seed)
        repeat(GameConfig.LAYOUT_ATTEMPTS) {
            val candidate = draw(seed, random)
            if (isSolvable(candidate)) return candidate
        }
        return fallback(seed)
    }

    private fun draw(seed: Long, random: Random): VaultLayout {
        val base = random.nextFloat() * 360f
        val order = catalogue.indices.shuffled(random)
        val trophies = order.mapIndexed { slot, catalogueIndex ->
            val profile = catalogue[catalogueIndex]
            Trophy(
                index = slot,
                kind = profile.kind,
                spriteSlot = profile.spriteSlot,
                chargeWeight = profile.chargeWeight,
                angleDeg = normalize(base + slot * 120f + (random.nextFloat() - 0.5f) * 36f),
                outlineRotationDeg = random.nextFloat() * 180f,
                pulsePhase = random.nextFloat() * 6.2832f
            )
        }
        val speed = GameConfig.TURNTABLE_MIN_SPEED_DEG +
            random.nextFloat() * (GameConfig.TURNTABLE_MAX_SPEED_DEG - GameConfig.TURNTABLE_MIN_SPEED_DEG)
        return VaultLayout(
            seed = seed,
            trophies = trophies,
            turntableSpeedDeg = speed,
            turntableDirection = if (random.nextBoolean()) 1 else -1,
            patrolStartDeg = normalize(random.nextFloat() * 360f),
            hatchAngleDeg = normalize(random.nextFloat() * 360f),
            fallback = false
        )
    }

    private fun isSolvable(layout: VaultLayout): Boolean {
        val angles = layout.trophies.map { it.angleDeg }
        angles.forEach { if (delta(it, layout.hatchAngleDeg) < 20f) return false }
        for (i in angles.indices) {
            for (j in i + 1 until angles.size) {
                if (delta(angles[i], angles[j]) < 60f) return false
            }
        }
        val windowFraction = (360f - 2f * GameConfig.HATCH_WINDOW_DEG) / 360f
        if (windowFraction < 0.5f) return false
        val chargeMs = GameConfig.TROPHY_COUNT * GameConfig.SCAN_CHARGE_MS
        return chargeMs + travelMs(layout) < 0.55f * GameConfig.PATROL_CIRCUIT_MS
    }

    private fun travelMs(layout: VaultLayout): Float {
        var distance = 0f
        var fromX = 0f
        var fromY = 0f
        layout.trophies.forEach { trophy ->
            val rad = trophy.angleDeg * RAD
            val x = cos(rad) * GameConfig.PEDESTAL_RATIO
            val y = sin(rad) * GameConfig.PEDESTAL_RATIO
            distance += hypotenuse(x - fromX, y - fromY)
            fromX = x
            fromY = y
        }
        val hatchRad = layout.hatchAngleDeg * RAD
        distance += hypotenuse(
            cos(hatchRad) * GameConfig.HATCH_RING_RATIO - fromX,
            sin(hatchRad) * GameConfig.HATCH_RING_RATIO - fromY
        )
        return distance / GameConfig.MAX_SPEED * 1000f * 1.6f
    }

    private fun fallback(seed: Long): VaultLayout {
        val trophies = catalogue.mapIndexed { slot, profile ->
            Trophy(
                index = slot,
                kind = profile.kind,
                spriteSlot = profile.spriteSlot,
                chargeWeight = profile.chargeWeight,
                angleDeg = slot * 120f,
                outlineRotationDeg = slot * 37f,
                pulsePhase = slot * 1.7f
            )
        }
        return VaultLayout(
            seed = seed,
            trophies = trophies,
            turntableSpeedDeg = 11f,
            turntableDirection = 1,
            patrolStartDeg = 90f,
            hatchAngleDeg = 270f,
            fallback = true
        )
    }

    private fun hypotenuse(dx: Float, dy: Float): Float = kotlin.math.sqrt(dx * dx + dy * dy)

    private fun normalize(angle: Float): Float {
        var value = angle % 360f
        if (value < 0f) value += 360f
        return value
    }

    private fun delta(a: Float, b: Float): Float {
        var diff = (a - b) % 360f
        if (diff < -180f) diff += 360f
        if (diff > 180f) diff -= 360f
        return abs(diff)
    }

    private companion object {
        const val RAD = 0.017453292f
    }
}
