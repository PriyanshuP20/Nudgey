package com.littlebridge.nudgey.core.auth.di

import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.auth.repository.DefaultAuthRepository
import com.littlebridge.nudgey.core.auth.repository.NoAuthRepository
import com.littlebridge.nudgey.core.common.SessionDataCleaner
import com.littlebridge.nudgey.core.common.TokenProvider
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
            AuthMode.ON_DEVICE, AuthMode.PROVIDER -> DefaultAuthRepository(get(), get(), get(), getOrNull())
        }
    }
    single<TokenProvider> { get<AuthRepository>() }
}
