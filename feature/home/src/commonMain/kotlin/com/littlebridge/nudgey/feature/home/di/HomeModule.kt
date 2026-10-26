package com.littlebridge.nudgey.feature.home.di

import com.littlebridge.nudgey.core.domain.usecase.ObservePostsUseCase
import com.littlebridge.nudgey.feature.home.HomeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule: Module = module {
    factoryOf(::ObservePostsUseCase)
    viewModelOf(::HomeViewModel)
}
