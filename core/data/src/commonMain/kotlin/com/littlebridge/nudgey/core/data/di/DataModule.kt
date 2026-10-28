package com.littlebridge.nudgey.core.data.di

import com.littlebridge.nudgey.core.data.focus.FocusRepositoryImpl
import com.littlebridge.nudgey.core.data.mission.SqlDelightMissionStore
import com.littlebridge.nudgey.core.data.repository.PostRepositoryImpl
import com.littlebridge.nudgey.core.data.source.PostLocalDataSource
import com.littlebridge.nudgey.core.data.source.PostLocalDataSourceImpl
import com.littlebridge.nudgey.core.data.source.PostRemoteDataSource
import com.littlebridge.nudgey.core.data.source.PostRemoteDataSourceImpl
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.domain.repository.PostRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val dataModule: Module = module {
    single<PostRemoteDataSource> { PostRemoteDataSourceImpl(get(), get()) }
    single<PostLocalDataSource> { PostLocalDataSourceImpl(get(), get()) }
    single<PostRepository> { PostRepositoryImpl(get(), get()) }
    single { FocusRepositoryImpl(get(), get()) }
    single<FocusRepository> { get<FocusRepositoryImpl>() }
    single<FocusPreferencesRepository> { get<FocusRepositoryImpl>() }
    single { SqlDelightMissionStore(get(), get()) }
    single<MissionStore> { get<SqlDelightMissionStore>() }
}
