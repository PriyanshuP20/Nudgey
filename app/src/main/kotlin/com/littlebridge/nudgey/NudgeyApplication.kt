package com.littlebridge.nudgey

import android.app.Application
import com.littlebridge.nudgey.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class NudgeyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@NudgeyApplication)
            modules(appModules)
        }
    }
}
