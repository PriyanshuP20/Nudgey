package com.littlebridge.samplecodebase.feature.auth.di

import com.littlebridge.samplecodebase.feature.auth.LoginViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authFeatureModule: Module = module {
    viewModelOf(::LoginViewModel)
}
