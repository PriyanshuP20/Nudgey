package com.littlebridge.nudgey.feature.appgate.di

import com.littlebridge.nudgey.feature.appgate.AppLimitsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appGateModule: Module = module {
    viewModelOf(::AppLimitsViewModel)
}
