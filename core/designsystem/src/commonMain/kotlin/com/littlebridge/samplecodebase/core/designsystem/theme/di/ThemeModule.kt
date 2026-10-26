package com.littlebridge.samplecodebase.core.designsystem.theme.di

import com.littlebridge.samplecodebase.core.designsystem.theme.DefaultThemeController
import com.littlebridge.samplecodebase.core.designsystem.theme.ThemeController
import org.koin.core.module.Module
import org.koin.dsl.module

val themeModule: Module = module {
    single<ThemeController> { DefaultThemeController(get()) }
}
