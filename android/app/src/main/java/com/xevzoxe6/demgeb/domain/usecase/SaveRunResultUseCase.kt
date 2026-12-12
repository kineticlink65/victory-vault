package com.xevzoxe6.demgeb.domain.usecase

import com.xevzoxe6.demgeb.domain.model.RunResult
import com.xevzoxe6.demgeb.domain.repository.VaultRepository

class SaveRunResultUseCase(private val repository: VaultRepository) {
    operator fun invoke(result: RunResult) {
        repository.publishResult(result)
        repository.commitResult(result)
    }
}
