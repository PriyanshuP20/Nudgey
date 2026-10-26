package com.littlebridge.samplecodebase.core.navigation.di

import com.littlebridge.samplecodebase.core.navigation.DefaultDeepLinkResolver
import com.littlebridge.samplecodebase.core.navigation.DeepLinkResolver
import org.koin.core.module.Module
import org.koin.dsl.module

val navigationModule: Module = module {
    single<DeepLinkResolver> { DefaultDeepLinkResolver() }
}
