package com.littlebridge.nudgey.feature.progress.di

import com.littlebridge.nudgey.feature.progress.ProgressViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val progressModule: Module = module {
    viewModelOf(::ProgressViewModel)
}
