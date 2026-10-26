package com.littlebridge.samplecodebase.feature.settings.di

import com.littlebridge.samplecodebase.feature.settings.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule: Module = module {
    viewModelOf(::SettingsViewModel)
}
