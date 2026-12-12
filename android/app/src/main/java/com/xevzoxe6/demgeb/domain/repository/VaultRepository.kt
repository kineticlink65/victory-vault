package com.xevzoxe6.demgeb.domain.repository

import com.xevzoxe6.demgeb.domain.model.RunResult
import com.xevzoxe6.demgeb.domain.model.VaultStats
import kotlinx.coroutines.flow.StateFlow

interface VaultRepository {
    val stats: StateFlow<VaultStats>
    val contactMarkers: StateFlow<Boolean>
    val lastResult: StateFlow<RunResult?>

    fun publishResult(result: RunResult)
    fun commitResult(result: RunResult)
    fun setContactMarkers(enabled: Boolean)
}
