package com.littlebridge.nudgey.core.database.di

import com.littlebridge.nudgey.core.database.DatabaseDriverFactory
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.database.PostDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

val databaseModule: Module = module {
    single<PostDatabase> { PostDatabase(get<DatabaseDriverFactory>().createDriver()) }
    single<FocusDatabase> { FocusDatabase(get<DatabaseDriverFactory>().createFocusDriver()) }
}
