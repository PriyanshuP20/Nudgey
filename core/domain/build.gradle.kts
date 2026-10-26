plugins {
    id("nudgey.kmp.library")
}

kotlin {
    android {
        namespace = "com.littlebridge.nudgey.core.domain"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
