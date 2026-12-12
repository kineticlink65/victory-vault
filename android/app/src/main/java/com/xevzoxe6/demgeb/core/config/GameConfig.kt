package com.xevzoxe6.demgeb.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val TICK_MS = 16L

    const val TROPHY_COUNT = 3
    const val SCAN_CHARGE_MS = 2200f
    const val SCAN_DRAIN_MULTIPLIER = 1.6f
    const val CLEAN_LOCK_DISCOUNT = 0.15f

    const val PATROL_CIRCUIT_MS = 65000f
    const val BEAM_WIDTH_DEG = 26f
    const val BEAM_INNER_RATIO = 0.62f
    const val BEAM_DODGE_DEG = 25f
    const val HATCH_WINDOW_DEG = 75f
    const val HATCH_RING_RATIO = 0.86f
    const val HATCH_ZONE_RATIO = 0.22f

    const val PEDESTAL_RATIO = 0.45f
    const val TURNTABLE_SPIN_UP = 0.18f
    const val TURNTABLE_MIN_SPEED_DEG = 10f
    const val TURNTABLE_MAX_SPEED_DEG = 14f

    const val DRONE_ACCEL = 9.0f
    const val DRONE_DAMPING = 0.90f
    const val MAX_SPEED = 2.35f
    const val BRAKE_MAX_SPEED = 0.67f
    const val DEPLETED_MAX_SPEED = 1.23f
    const val DEPLETION_PENALTY_MS = 3000f
    const val DRONE_CLAMP_RATIO = 0.90f
    const val DRONE_BANK_MAX_DEG = 28f

    const val THRUST_DRAIN_PER_SEC = 0.28f
    const val THRUST_REFILL_PER_SEC = 0.18f
    const val THRUST_DRAIN_SPEED_RATIO = 0.60f

    const val OUTLINE_RX = 0.26f
    const val OUTLINE_RY = 0.19f
    const val OUTLINE_PULSE = 0.034f
    const val OUTLINE_PULSE_HZ = 1.1f

    const val OVERSHOOT_SPEED_RATIO = 0.70f
    const val DRIFT_SPEED_RATIO = 0.25f

    const val BRAKE_PULSE_MS = 420f
    const val MAX_BREAK_MARKERS = 12
    const val MAX_LOG_ROWS = 5
    const val TRAIL_LENGTH = 3
    const val LAYOUT_ATTEMPTS = 20
}
