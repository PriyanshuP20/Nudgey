plugins {
    id("samplecodebase.kmp.library")
    alias(libs.plugins.sqldelight)
}

kotlin {
    android {
        namespace = "com.littlebridge.samplecodebase.core.database"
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
        create("PostDatabase") {
            packageName.set("com.littlebridge.samplecodebase.core.database")
        }
    }
}
