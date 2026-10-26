package com.littlebridge.samplecodebase.core.localization.di

import com.littlebridge.samplecodebase.core.localization.DefaultLocaleController
import com.littlebridge.samplecodebase.core.localization.LocaleController
import org.koin.core.module.Module
import org.koin.dsl.module

val localizationModule: Module = module {
    single<LocaleController> { DefaultLocaleController(get()) }
}
