package com.littlebridge.nudgey.feature.home.di

import com.littlebridge.nudgey.feature.home.HomeCheckInViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule: Module = module {
    viewModelOf(::HomeCheckInViewModel)
}
