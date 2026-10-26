package com.littlebridge.nudgey.core.localization.di

import com.littlebridge.nudgey.core.localization.DefaultLocaleController
import com.littlebridge.nudgey.core.localization.LocaleController
import org.koin.core.module.Module
import org.koin.dsl.module

val localizationModule: Module = module {
    single<LocaleController> { DefaultLocaleController(get()) }
}
