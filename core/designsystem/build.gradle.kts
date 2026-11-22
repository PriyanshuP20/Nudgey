plugins {
    id("nudgey.kmp.library")
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    android {
        namespace = "com.littlebridge.nudgey.core.designsystem"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:localization"))
            implementation(project(":core:domain"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.koin.core)
            api(libs.backdrop)
        }
        androidMain.dependencies {
            implementation(libs.androidx.window)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

compose.resources {
    packageOfResClass = "com.littlebridge.nudgey.core.designsystem.resources"
}
