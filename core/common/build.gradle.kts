plugins {
    id("samplecodebase.kmp.library")
}

kotlin {
    android {
        namespace = "com.littlebridge.samplecodebase.core.common"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
        }
    }
}
