package com.littlebridge.nudgey.feature.focus.di

import com.littlebridge.nudgey.feature.focus.FocusStartRequests
import com.littlebridge.nudgey.feature.focus.FocusViewModel
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val focusModule: Module = module {
    single { FocusSessionManager(get(), get(), get()) }
    single { BreakSessionManager(get(), get()) }
    single { FocusStartRequests() }
    viewModelOf(::FocusViewModel)
}
