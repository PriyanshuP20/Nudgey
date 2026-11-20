package com.littlebridge.nudgey.core.featureflags.di

import com.littlebridge.nudgey.core.featureflags.DefaultFeatureFlags
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import org.koin.core.module.Module
import org.koin.dsl.module

val featureFlagsModule: Module = module {
    single<FeatureFlags> { DefaultFeatureFlags(get(), get(), get(), get()) }
}
