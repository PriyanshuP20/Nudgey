package com.littlebridge.nudgey.core.network.di

import com.littlebridge.nudgey.core.common.AppEnvironment
import com.littlebridge.nudgey.core.common.NetworkConfig
import com.littlebridge.nudgey.core.network.HttpClientProvider
import com.littlebridge.nudgey.core.network.api.PostApi
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module

val networkModule: Module = module {
    single<HttpClient> {
        get<HttpClientProvider>().create(
            enableLogging = get<AppEnvironment>().debug,
            tokenProvider = get(),
        )
    }
    single { PostApi(client = get(), baseUrl = get<NetworkConfig>().baseUrl) }
    single { NudgeyApi(client = get(), baseUrl = get<NetworkConfig>().baseUrl) }
}
