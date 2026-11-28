package com.littlebridge.nudgey.core.navigation.di

import com.littlebridge.nudgey.core.navigation.DefaultDeepLinkResolver
import com.littlebridge.nudgey.core.navigation.DeepLinkResolver
import org.koin.core.module.Module
import org.koin.dsl.module

val navigationModule: Module = module {
    single<DeepLinkResolver> { DefaultDeepLinkResolver(gate = get()) }
}
