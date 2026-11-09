package com.littlebridge.nudgey.core.data.di

import com.littlebridge.nudgey.core.data.account.AccountLifecycleManager
import com.littlebridge.nudgey.core.data.account.ExportManager
import com.littlebridge.nudgey.core.data.activity.SqlDelightActivityStore
import com.littlebridge.nudgey.core.data.content.BackendUpdatePolicyRepository
import com.littlebridge.nudgey.core.data.content.SqlDelightActivityContentRepository
import com.littlebridge.nudgey.core.data.content.SqlDelightStaticContentRepository
import com.littlebridge.nudgey.core.data.backup.SqlDelightUserDataManager
import com.littlebridge.nudgey.core.data.focus.FocusRepositoryImpl
import com.littlebridge.nudgey.core.data.mission.SqlDelightMissionStore
import com.littlebridge.nudgey.core.data.notification.SqlDelightNotificationHistoryRepository
import com.littlebridge.nudgey.core.data.repository.PostRepositoryImpl
import com.littlebridge.nudgey.core.data.source.PostLocalDataSource
import com.littlebridge.nudgey.core.data.source.PostLocalDataSourceImpl
import com.littlebridge.nudgey.core.data.source.PostRemoteDataSource
import com.littlebridge.nudgey.core.data.source.PostRemoteDataSourceImpl
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.data.sync.SyncScheduler
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.domain.focus.BreakRepository
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.domain.repository.PostRepository
import org.koin.core.module.Module
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val dataModule: Module = module {
    single { Json { ignoreUnknownKeys = true; isLenient = true } }
    single { SyncStore(get(), get(), get(), get()) }
    single { ExportManager(get(), get(), get()) }
    single { AccountLifecycleManager(get(), get(), get(), get(), get()) }
    single { SyncCoordinator(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    single<SyncScheduler> { get<SyncCoordinator>() }

    single<PostRemoteDataSource> { PostRemoteDataSourceImpl(get(), get()) }
    single<ActivityContentRepository> { SqlDelightActivityContentRepository(get(), get(), get()) }
    single<StaticContentRepository> { SqlDelightStaticContentRepository(get(), get(), get()) }
    single<UpdatePolicyRepository> { BackendUpdatePolicyRepository(get(), get()) }
    single<PostLocalDataSource> { PostLocalDataSourceImpl(get(), get()) }
    single<PostRepository> { PostRepositoryImpl(get(), get()) }
    single { FocusRepositoryImpl(get(), get(), get(), { get() }, get()) }
    single<FocusRepository> { get<FocusRepositoryImpl>() }
    single<FocusPreferencesRepository> { get<FocusRepositoryImpl>() }
    single<BreakRepository> { get<FocusRepositoryImpl>() }
    single { SqlDelightMissionStore(get(), get(), get(), { get() }, get()) }
    single<MissionStore> { get<SqlDelightMissionStore>() }
    single { SqlDelightActivityStore(get(), get(), get(), { get() }, get()) }
    single<ActivityStore> { get<SqlDelightActivityStore>() }
    single { SqlDelightNotificationHistoryRepository(get(), get()) }
    single<NotificationHistoryRepository> { get<SqlDelightNotificationHistoryRepository>() }
    single { SqlDelightUserDataManager(get(), get(), get()) }
    single<UserDataManager> { get<SqlDelightUserDataManager>() }
}
