plugins {
    id("samplecodebase.kmp.library")
}

kotlin {
    android {
        namespace = "com.littlebridge.samplecodebase.core.notification"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
        }
    }
}
