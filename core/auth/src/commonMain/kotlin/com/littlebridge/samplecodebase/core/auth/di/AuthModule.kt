package com.littlebridge.samplecodebase.core.auth.di

import com.littlebridge.samplecodebase.core.auth.AuthMode
import com.littlebridge.samplecodebase.core.auth.repository.AuthRepository
import com.littlebridge.samplecodebase.core.auth.repository.DefaultAuthRepository
import com.littlebridge.samplecodebase.core.auth.repository.NoAuthRepository
import com.littlebridge.samplecodebase.core.common.TokenProvider
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Binds the app-facing [AuthRepository] according to the selected [AuthMode], and
 * exposes it as [TokenProvider] for the network layer.
 */
fun authModule(mode: AuthMode): Module = module {
    single<AuthRepository> {
        when (mode) {
            AuthMode.OPEN -> NoAuthRepository()
            AuthMode.ON_DEVICE, AuthMode.PROVIDER -> DefaultAuthRepository(get(), get(), get())
        }
    }
    single<TokenProvider> { get<AuthRepository>() }
}
