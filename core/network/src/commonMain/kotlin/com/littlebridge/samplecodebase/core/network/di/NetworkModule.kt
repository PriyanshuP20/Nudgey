package com.littlebridge.samplecodebase.core.network.di

import com.littlebridge.samplecodebase.core.common.AppEnvironment
import com.littlebridge.samplecodebase.core.common.NetworkConfig
import com.littlebridge.samplecodebase.core.network.HttpClientProvider
import com.littlebridge.samplecodebase.core.network.api.PostApi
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
}
