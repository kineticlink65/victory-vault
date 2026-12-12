package com.xevzoxe6.demgeb.domain.usecase

import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.domain.model.BreakCause
import com.xevzoxe6.demgeb.domain.model.BreakEvent
import com.xevzoxe6.demgeb.domain.model.Point
import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.domain.model.RunOutcome
import com.xevzoxe6.demgeb.domain.model.RunPhase
import com.xevzoxe6.demgeb.domain.model.RunState
import com.xevzoxe6.demgeb.domain.model.Trophy
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class AdvanceRunUseCase {

    operator fun invoke(state: RunState, dtMs: Float): RunState {
        if (state.phase != RunPhase.PLAYING) return state
        val dt = dtMs / 1000f
        val elapsed = state.elapsedMs + dtMs

        val braking = state.brakeHold || state.brakePulseMs > 0f
        val brakePulse = (state.brakePulseMs - dtMs).coerceAtLeast(0f)

        var vx = state.velocity.x + (state.target.x - state.drone.x) * GameConfig.DRONE_ACCEL * dt
        var vy = state.velocity.y + (state.target.y - state.drone.y) * GameConfig.DRONE_ACCEL * dt
        val damping = if (braking) 0.82f else GameConfig.DRONE_DAMPING
        val decay = damping.pow(dt * 60f)
        vx *= decay
        vy *= decay

        val ceiling = when {
            braking -> GameConfig.BRAKE_MAX_SPEED
            state.depletedMs > 0f -> GameConfig.DEPLETED_MAX_SPEED
            else -> GameConfig.MAX_SPEED
        }
        var speed = sqrt(vx * vx + vy * vy)
        if (speed > ceiling && speed > 0f) {
            val factor = ceiling / speed
            vx *= factor
            vy *= factor
            speed = ceiling
        }

        var px = state.drone.x + vx * dt
        var py = state.drone.y + vy * dt
        val radius = sqrt(px * px + py * py)
        if (radius > GameConfig.DRONE_CLAMP_RATIO && radius > 0f) {
            val factor = GameConfig.DRONE_CLAMP_RATIO / radius
            px *= factor
            py *= factor
            vx *= 0.4f
            vy *= 0.4f
        }
        val drone = Point(px, py)

        val bank = (vx / GameConfig.MAX_SPEED * GameConfig.DRONE_BANK_MAX_DEG)
            .coerceIn(-GameConfig.DRONE_BANK_MAX_DEG, GameConfig.DRONE_BANK_MAX_DEG)
        val trail = (listOf(drone) + state.trail).take(GameConfig.TRAIL_LENGTH)

        var thrust = state.thrust
        val speedRatio = speed / GameConfig.MAX_SPEED
        thrust += if (!braking && speedRatio > GameConfig.THRUST_DRAIN_SPEED_RATIO) {
            -GameConfig.THRUST_DRAIN_PER_SEC * dt
        } else {
            GameConfig.THRUST_REFILL_PER_SEC * dt
        }
        thrust = thrust.coerceIn(0f, 1f)
        var depleted = state.depletedMs
        if (thrust <= 0f && depleted <= 0f) depleted = GameConfig.DEPLETION_PENALTY_MS
        depleted = (depleted - dtMs).coerceAtLeast(0f)

        val turntable = normalize(
            state.turntableDeg + state.layout.turntableDirection * state.turntableSpeedDeg * dt
        )
        val patrol = if (state.mode == RunMode.PRACTICE) {
            state.patrolDeg
        } else {
            normalize(state.patrolDeg + 360f * dtMs / GameConfig.PATROL_CIRCUIT_MS)
        }

        val activeIndex = nearestPending(state.trophies, drone, turntable)
        val active = state.trophies.getOrNull(activeIndex)

        var contact = false
        var trophies = state.trophies
        var scans = state.scans
        var cleanLocks = state.cleanLocks
        var turntableSpeed = state.turntableSpeedDeg
        var breaks = state.breaks
        var markers = state.markers
        var lastBreak = state.lastBreak

        if (active != null && !active.certified) {
            val centre = outlineCentre(active, turntable)
            contact = isInsideOutline(drone, active, centre, turntable, elapsed)
            val chargeMs = (GameConfig.SCAN_CHARGE_MS * active.chargeWeight *
                (1f - GameConfig.CLEAN_LOCK_DISCOUNT * cleanLocks)).coerceAtLeast(900f)
            var charge = active.charge
            var clean = active.cleanSoFar
            if (contact) {
                charge += dtMs / chargeMs
            } else {
                charge -= dtMs * GameConfig.SCAN_DRAIN_MULTIPLIER / chargeMs
            }
            charge = charge.coerceIn(0f, 1.2f)

            if (state.contact && !contact && state.activeIndex == activeIndex) {
                val event = BreakEvent(
                    trophyIndex = active.index,
                    kind = active.kind,
                    cause = classify(drone, speed, patrol),
                    chargeLostPercent = (active.charge * 100f).toInt().coerceIn(1, 100)
                )
                breaks = breaks + event
                lastBreak = event
                clean = false
                markers = (markers + drone).takeLast(GameConfig.MAX_BREAK_MARKERS)
            }

            if (charge >= 1f) {
                scans += 1
                if (clean) cleanLocks += 1
                turntableSpeed *= (1f + GameConfig.TURNTABLE_SPIN_UP)
                trophies = trophies.map {
                    if (it.index == active.index) {
                        it.copy(certified = true, charge = 1f, cleanSoFar = clean)
                    } else {
                        it
                    }
                }
                contact = false
            } else {
                trophies = trophies.map {
                    if (it.index == active.index) it.copy(charge = charge, cleanSoFar = clean) else it
                }
            }
        }

        val hatchRad = state.layout.hatchAngleDeg * RAD
        val hatchPoint = Point(
            cos(hatchRad) * GameConfig.HATCH_RING_RATIO,
            sin(hatchRad) * GameConfig.HATCH_RING_RATIO
        )
        val hatchOpen = state.mode == RunMode.PRACTICE ||
            delta(patrol, state.layout.hatchAngleDeg) > GameConfig.HATCH_WINDOW_DEG
        val inHatchZone = distance(drone, hatchPoint) <= GameConfig.HATCH_ZONE_RATIO

        var outcome: RunOutcome? = null
        if (state.mode == RunMode.PATROL) {
            val droneRadius = sqrt(drone.x * drone.x + drone.y * drone.y)
            val droneAngle = angleOf(drone)
            if (droneRadius >= GameConfig.BEAM_INNER_RATIO &&
                delta(droneAngle, patrol) <= GameConfig.BEAM_WIDTH_DEG / 2f
            ) {
                outcome = RunOutcome.SPOTTED
            } else if (elapsed >= GameConfig.PATROL_CIRCUIT_MS) {
                outcome = RunOutcome.VAULT_SEALED
            }
        }

        return state.copy(
            phase = if (outcome != null) RunPhase.FINISHED else RunPhase.PLAYING,
            elapsedMs = elapsed,
            drone = drone,
            velocity = Point(vx, vy),
            bankDeg = bank,
            trail = trail,
            thrust = thrust,
            depletedMs = depleted,
            brakePulseMs = brakePulse,
            turntableDeg = turntable,
            turntableSpeedDeg = turntableSpeed,
            patrolDeg = patrol,
            trophies = trophies,
            activeIndex = activeIndex,
            scans = scans,
            cleanLocks = cleanLocks,
            breaks = breaks,
            markers = markers,
            contact = contact,
            lastBreak = lastBreak,
            hatchOpen = hatchOpen,
            inHatchZone = inHatchZone,
            outcome = outcome
        )
    }

    fun outlineCentre(trophy: Trophy, turntableDeg: Float): Point {
        val rad = (trophy.angleDeg + turntableDeg) * RAD
        return Point(cos(rad) * GameConfig.PEDESTAL_RATIO, sin(rad) * GameConfig.PEDESTAL_RATIO)
    }

    fun outlineRadii(trophy: Trophy, elapsedMs: Float): Point {
        val pulse = sin(6.2832f * GameConfig.OUTLINE_PULSE_HZ * elapsedMs / 1000f + trophy.pulsePhase)
        return Point(
            GameConfig.OUTLINE_RX + GameConfig.OUTLINE_PULSE * pulse,
            GameConfig.OUTLINE_RY + GameConfig.OUTLINE_PULSE * pulse * 0.7f
        )
    }

    private fun isInsideOutline(
        drone: Point,
        trophy: Trophy,
        centre: Point,
        turntableDeg: Float,
        elapsedMs: Float
    ): Boolean {
        val rot = (trophy.outlineRotationDeg + turntableDeg) * RAD
        val dx = drone.x - centre.x
        val dy = drone.y - centre.y
        val lx = dx * cos(rot) + dy * sin(rot)
        val ly = -dx * sin(rot) + dy * cos(rot)
        val radii = outlineRadii(trophy, elapsedMs)
        val nx = lx / radii.x
        val ny = ly / radii.y
        return nx * nx + ny * ny <= 1f
    }

    private fun nearestPending(trophies: List<Trophy>, drone: Point, turntableDeg: Float): Int {
        var best = -1
        var bestDistance = Float.MAX_VALUE
        trophies.forEach { trophy ->
            if (!trophy.certified) {
                val centre = outlineCentre(trophy, turntableDeg)
                val d = distance(drone, centre)
                if (d < bestDistance) {
                    bestDistance = d
                    best = trophy.index
                }
            }
        }
        return if (best >= 0) best else trophies.size
    }

    private fun classify(drone: Point, speed: Float, patrolDeg: Float): BreakCause {
        val droneAngle = angleOf(drone)
        val ratio = speed / GameConfig.MAX_SPEED
        return when {
            delta(droneAngle, patrolDeg) <= GameConfig.BEAM_DODGE_DEG -> BreakCause.BEAM_DODGE
            ratio >= GameConfig.OVERSHOOT_SPEED_RATIO -> BreakCause.OVERSHOT
            ratio <= GameConfig.DRIFT_SPEED_RATIO -> BreakCause.DRIFT
            else -> BreakCause.SPIN_LOSS
        }
    }

    private fun angleOf(point: Point): Float = normalize(atan2(point.y, point.x) / RAD)

    private fun distance(a: Point, b: Point): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return sqrt(dx * dx + dy * dy)
    }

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
