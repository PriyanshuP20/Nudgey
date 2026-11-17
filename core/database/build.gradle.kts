plugins {
    id("nudgey.kmp.library")
    alias(libs.plugins.sqldelight)
}

kotlin {
    android {
        namespace = "com.littlebridge.nudgey.core.database"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android.driver)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
        }
    }
}

sqldelight {
    databases {
        create("FocusDatabase") {
            packageName.set("com.littlebridge.nudgey.core.database.focus")
            srcDirs.setFrom("src/commonMain/sqldelight/focus")
        }
    }
}
