package com.littlebridge.nudgey.feature.settings.di

import com.littlebridge.nudgey.feature.settings.FocusSettingsViewModel
import com.littlebridge.nudgey.feature.settings.JournalViewModel
import com.littlebridge.nudgey.feature.settings.ProfileViewModel
import com.littlebridge.nudgey.feature.settings.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule: Module = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::FocusSettingsViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::JournalViewModel)
}
