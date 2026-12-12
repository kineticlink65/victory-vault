package com.xevzoxe6.demgeb.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xevzoxe6.demgeb.core.config.GameConfig
import com.xevzoxe6.demgeb.domain.model.Point
import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.domain.model.RunOutcome
import com.xevzoxe6.demgeb.domain.model.RunPhase
import com.xevzoxe6.demgeb.domain.model.RunResult
import com.xevzoxe6.demgeb.domain.model.RunState
import com.xevzoxe6.demgeb.domain.repository.VaultRepository
import com.xevzoxe6.demgeb.domain.usecase.AdvanceRunUseCase
import com.xevzoxe6.demgeb.domain.usecase.GenerateVaultLayoutUseCase
import com.xevzoxe6.demgeb.domain.usecase.SaveRunResultUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val vaultRepository: VaultRepository,
    private val generateVaultLayout: GenerateVaultLayoutUseCase,
    private val advanceRun: AdvanceRunUseCase,
    private val saveRunResult: SaveRunResultUseCase
) : ViewModel() {

    private val uiState = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = uiState.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    private var loop: Job? = null
    private var runIndex = 0
    private var attempt = 0
    private var delivered = false

    fun prepare(mode: RunMode) {
        loop?.cancel()
        loop = null
        delivered = false
        runIndex += 1
        attempt += 1
        val layout = generateVaultLayout(runIndex, attempt)
        uiState.value = GameUiState(
            run = RunState.initial(layout, mode),
            mode = mode,
            paused = false,
            markersEnabled = vaultRepository.contactMarkers.value
        )
    }

    fun onActionPressed() {
        val current = uiState.value.run ?: return
        when {
            current.phase == RunPhase.IDLE -> launchRun()
            current.extractReady -> extract()
            else -> uiState.update { it.copy(run = it.run?.copy(brakePulseMs = GameConfig.BRAKE_PULSE_MS)) }
        }
    }

    fun setBrakeHold(held: Boolean) {
        uiState.update { current ->
            current.copy(run = current.run?.copy(brakeHold = held))
        }
    }

    fun steer(x: Float, y: Float) {
        uiState.update { current ->
            val run = current.run ?: return@update current
            current.copy(run = run.copy(target = Point(x, y)))
        }
    }

    fun pause() {
        if (uiState.value.run?.phase == RunPhase.FINISHED) return
        uiState.update { it.copy(paused = true, run = it.run?.copy(brakeHold = false)) }
    }

    fun resume() {
        uiState.update { it.copy(paused = false) }
    }

    fun abandon() {
        loop?.cancel()
        loop = null
        uiState.update { it.copy(paused = false) }
    }

    private fun launchRun() {
        uiState.update { current ->
            current.copy(run = current.run?.copy(phase = RunPhase.PLAYING), paused = false)
        }
        startLoop()
    }

    private fun extract() {
        val current = uiState.value.run ?: return
        val outcome = if (current.mode == RunMode.PRACTICE) {
            RunOutcome.PRACTICE_LOGGED
        } else {
            RunOutcome.EXTRACTION_CLEAN
        }
        finish(current.copy(phase = RunPhase.FINISHED, outcome = outcome))
    }

    private fun startLoop() {
        loop?.cancel()
        loop = viewModelScope.launch {
            var previous = System.nanoTime()
            while (isActive) {
                delay(GameConfig.TICK_MS)
                val now = System.nanoTime()
                val frameMs = ((now - previous) / 1_000_000L).toFloat().coerceIn(1f, 50f)
                previous = now
                val snapshot = uiState.value
                val run = snapshot.run ?: break
                if (snapshot.paused || run.phase != RunPhase.PLAYING) continue
                val next = advanceRun(run, frameMs)
                uiState.update { it.copy(run = next) }
                if (next.outcome != null) {
                    finish(next)
                    break
                }
            }
        }
    }

    private fun finish(finalState: RunState) {
        if (delivered) return
        delivered = true
        loop?.cancel()
        loop = null
        uiState.update { it.copy(run = finalState, paused = false) }
        saveRunResult(
            RunResult(
                outcome = finalState.outcome ?: RunOutcome.VAULT_SEALED,
                mode = finalState.mode,
                elapsedMs = finalState.elapsedMs.toLong(),
                scans = finalState.scans,
                cleanLocks = finalState.cleanLocks,
                breaks = finalState.breaks
            )
        )
        eventChannel.trySend(GameEvent.Finished)
    }
}
