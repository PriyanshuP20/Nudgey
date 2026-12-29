package com.littlebridge.nudgey.feature.missions.di

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.feature.missions.MissionCenter
import com.littlebridge.nudgey.feature.missions.MissionDetailViewModel
import com.littlebridge.nudgey.feature.missions.MissionsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val missionsModule: Module = module {
    single {
        MissionCenter(
            focusRepository = get(),
            store = get(),
            dayProvider = get(),
            contentRepository = get(),
            scope = CoroutineScope(SupervisorJob() + get<AppDispatchers>().default),
            featureFlags = get(),
            planProvider = get(),
        )
    }
    viewModelOf(::MissionsViewModel)
    viewModelOf(::MissionDetailViewModel)
}
