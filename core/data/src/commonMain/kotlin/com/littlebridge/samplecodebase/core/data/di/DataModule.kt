package com.littlebridge.samplecodebase.core.data.di

import com.littlebridge.samplecodebase.core.data.repository.PostRepositoryImpl
import com.littlebridge.samplecodebase.core.data.source.PostLocalDataSource
import com.littlebridge.samplecodebase.core.data.source.PostLocalDataSourceImpl
import com.littlebridge.samplecodebase.core.data.source.PostRemoteDataSource
import com.littlebridge.samplecodebase.core.data.source.PostRemoteDataSourceImpl
import com.littlebridge.samplecodebase.core.domain.repository.PostRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val dataModule: Module = module {
    single<PostRemoteDataSource> { PostRemoteDataSourceImpl(get(), get()) }
    single<PostLocalDataSource> { PostLocalDataSourceImpl(get(), get()) }
    single<PostRepository> { PostRepositoryImpl(get(), get()) }
}
