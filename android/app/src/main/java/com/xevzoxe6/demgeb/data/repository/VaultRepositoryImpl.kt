package com.xevzoxe6.demgeb.data.repository

import com.xevzoxe6.demgeb.data.local.VaultPreferences
import com.xevzoxe6.demgeb.domain.model.RunMode
import com.xevzoxe6.demgeb.domain.model.RunOutcome
import com.xevzoxe6.demgeb.domain.model.RunResult
import com.xevzoxe6.demgeb.domain.model.VaultStats
import com.xevzoxe6.demgeb.domain.repository.VaultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VaultRepositoryImpl(private val preferences: VaultPreferences) : VaultRepository {

    private val statsState = MutableStateFlow(
        VaultStats(
            bestExtractionMs = preferences.bestExtractionMs,
            bestCleanLocks = preferences.bestCleanLocks,
            runsCompleted = preferences.runsCompleted
        )
    )
    override val stats: StateFlow<VaultStats> = statsState.asStateFlow()

    private val contactMarkersState = MutableStateFlow(preferences.contactMarkersEnabled)
    override val contactMarkers: StateFlow<Boolean> = contactMarkersState.asStateFlow()

    private val lastResultState = MutableStateFlow<RunResult?>(null)
    override val lastResult: StateFlow<RunResult?> = lastResultState.asStateFlow()

    override fun publishResult(result: RunResult) {
        lastResultState.value = result
    }

    override fun commitResult(result: RunResult) {
        if (result.mode == RunMode.PRACTICE) return

        val runs = preferences.runsCompleted + 1
        preferences.runsCompleted = runs

        if (result.cleanLocks > preferences.bestCleanLocks) {
            preferences.bestCleanLocks = result.cleanLocks
        }
        if (result.outcome == RunOutcome.EXTRACTION_CLEAN) {
            val previous = preferences.bestExtractionMs
            if (previous == 0L || result.elapsedMs < previous) {
                preferences.bestExtractionMs = result.elapsedMs
            }
        }

        statsState.value = VaultStats(
            bestExtractionMs = preferences.bestExtractionMs,
            bestCleanLocks = preferences.bestCleanLocks,
            runsCompleted = preferences.runsCompleted
        )
    }

    override fun setContactMarkers(enabled: Boolean) {
        preferences.contactMarkersEnabled = enabled
        contactMarkersState.value = enabled
    }
}
