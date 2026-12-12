package com.xevzoxe6.demgeb.core.di

import android.content.Context
import com.xevzoxe6.demgeb.data.local.VaultPreferences
import com.xevzoxe6.demgeb.data.repository.VaultRepositoryImpl
import com.xevzoxe6.demgeb.data.sample.SampleData
import com.xevzoxe6.demgeb.domain.repository.VaultRepository
import com.xevzoxe6.demgeb.domain.usecase.AdvanceRunUseCase
import com.xevzoxe6.demgeb.domain.usecase.GenerateVaultLayoutUseCase
import com.xevzoxe6.demgeb.domain.usecase.SaveRunResultUseCase

object ServiceLocator {

    private var repository: VaultRepository? = null

    fun init(context: Context) {
        if (repository == null) {
            repository = VaultRepositoryImpl(VaultPreferences(context.applicationContext))
        }
    }

    val vaultRepository: VaultRepository
        get() = requireNotNull(repository)

    val generateVaultLayout: GenerateVaultLayoutUseCase by lazy {
        GenerateVaultLayoutUseCase(SampleData.vaultCatalogue)
    }

    val advanceRun: AdvanceRunUseCase by lazy { AdvanceRunUseCase() }

    val saveRunResult: SaveRunResultUseCase by lazy { SaveRunResultUseCase(vaultRepository) }
}
