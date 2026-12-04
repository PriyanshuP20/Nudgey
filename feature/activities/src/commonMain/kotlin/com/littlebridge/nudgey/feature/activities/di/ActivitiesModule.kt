package com.littlebridge.nudgey.feature.activities.di

import com.littlebridge.nudgey.feature.activities.ActivityCompletionViewModel
import com.littlebridge.nudgey.feature.activities.ActivityDetailViewModel
import com.littlebridge.nudgey.feature.activities.ActivityLandingViewModel
import com.littlebridge.nudgey.feature.activities.ActivitySessionViewModel
import com.littlebridge.nudgey.feature.activities.ActivityStartOptions
import com.littlebridge.nudgey.feature.activities.AllActivitiesViewModel
import com.littlebridge.nudgey.feature.activities.session.ActivitySessionManager
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val activitiesModule: Module = module {
    single { ActivitySessionManager(get(), get(), get()) }
    single { ActivityStartOptions() }
    viewModelOf(::ActivityLandingViewModel)
    viewModelOf(::AllActivitiesViewModel)
    viewModelOf(::ActivityDetailViewModel)
    viewModelOf(::ActivitySessionViewModel)
    viewModelOf(::ActivityCompletionViewModel)
}
