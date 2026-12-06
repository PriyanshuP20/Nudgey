package com.littlebridge.nudgey.feature.notifications.di

import com.littlebridge.nudgey.feature.notifications.NotificationPreferencesViewModel
import com.littlebridge.nudgey.feature.notifications.NotificationsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val notificationsModule: Module = module {
    viewModelOf(::NotificationsViewModel)
    viewModelOf(::NotificationPreferencesViewModel)
}
