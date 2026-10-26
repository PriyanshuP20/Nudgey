package com.littlebridge.samplecodebase.core.database.di

import com.littlebridge.samplecodebase.core.database.DatabaseDriverFactory
import com.littlebridge.samplecodebase.core.database.PostDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

val databaseModule: Module = module {
    single<PostDatabase> { PostDatabase(get<DatabaseDriverFactory>().createDriver()) }
}
