package com.xevzoxe6.demgeb.domain.model

import com.xevzoxe6.demgeb.core.config.GameConfig

enum class RunMode { PATROL, PRACTICE }

enum class RunPhase { IDLE, PLAYING, FINISHED }

enum class TrophyKind { CUP, PLATE, MEDALLION }

enum class BreakCause { OVERSHOT, DRIFT, SPIN_LOSS, BEAM_DODGE }

enum class RunOutcome { EXTRACTION_CLEAN, SPOTTED, VAULT_SEALED, PRACTICE_LOGGED }

data class Point(val x: Float, val y: Float)

data class TrophyProfile(
    val kind: TrophyKind,
    val spriteSlot: Int,
    val chargeWeight: Float
)

data class Trophy(
    val index: Int,
    val kind: TrophyKind,
    val spriteSlot: Int,
    val chargeWeight: Float,
    val angleDeg: Float,
    val outlineRotationDeg: Float,
    val pulsePhase: Float,
    val certified: Boolean = false,
    val charge: Float = 0f,
    val cleanSoFar: Boolean = true
)

data class VaultLayout(
    val seed: Long,
    val trophies: List<Trophy>,
    val turntableSpeedDeg: Float,
    val turntableDirection: Int,
    val patrolStartDeg: Float,
    val hatchAngleDeg: Float,
    val fallback: Boolean
)

data class BreakEvent(
    val trophyIndex: Int,
    val kind: TrophyKind,
    val cause: BreakCause,
    val chargeLostPercent: Int
)

data class RunResult(
    val outcome: RunOutcome,
    val mode: RunMode,
    val elapsedMs: Long,
    val scans: Int,
    val cleanLocks: Int,
    val breaks: List<BreakEvent>
)

data class VaultStats(
    val bestExtractionMs: Long = 0L,
    val bestCleanLocks: Int = 0,
    val runsCompleted: Int = 0
)

data class RunState(
    val layout: VaultLayout,
    val mode: RunMode,
    val phase: RunPhase,
    val elapsedMs: Float,
    val drone: Point,
    val velocity: Point,
    val target: Point,
    val bankDeg: Float,
    val trail: List<Point>,
    val thrust: Float,
    val depletedMs: Float,
    val brakeHold: Boolean,
    val brakePulseMs: Float,
    val turntableDeg: Float,
    val turntableSpeedDeg: Float,
    val patrolDeg: Float,
    val trophies: List<Trophy>,
    val activeIndex: Int,
    val scans: Int,
    val cleanLocks: Int,
    val breaks: List<BreakEvent>,
    val markers: List<Point>,
    val contact: Boolean,
    val lastBreak: BreakEvent?,
    val hatchOpen: Boolean,
    val inHatchZone: Boolean,
    val outcome: RunOutcome?
) {
    val activeTrophy: Trophy?
        get() = trophies.getOrNull(activeIndex)?.takeIf { !it.certified }

    val extractReady: Boolean
        get() = scans >= trophies.size && hatchOpen && inHatchZone

    val patrolProgress: Float
        get() = if (mode == RunMode.PRACTICE) 0f else
            (elapsedMs / GameConfig.PATROL_CIRCUIT_MS).coerceIn(0f, 1f)

    companion object {
        fun initial(layout: VaultLayout, mode: RunMode): RunState = RunState(
            layout = layout,
            mode = mode,
            phase = RunPhase.IDLE,
            elapsedMs = 0f,
            drone = Point(0f, 0f),
            velocity = Point(0f, 0f),
            target = Point(0f, 0f),
            bankDeg = 0f,
            trail = emptyList(),
            thrust = 1f,
            depletedMs = 0f,
            brakeHold = false,
            brakePulseMs = 0f,
            turntableDeg = 0f,
            turntableSpeedDeg = layout.turntableSpeedDeg,
            patrolDeg = layout.patrolStartDeg,
            trophies = layout.trophies,
            activeIndex = 0,
            scans = 0,
            cleanLocks = 0,
            breaks = emptyList(),
            markers = emptyList(),
            contact = false,
            lastBreak = null,
            hatchOpen = mode == RunMode.PRACTICE,
            inHatchZone = false,
            outcome = null
        )
    }
}
