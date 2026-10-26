import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Shared convention for every Kotlin Multiplatform library module:
 * Android target + iOS targets, compile/target SDK, JVM target and host tests.
 *
 * Modules only declare their `namespace` and source-set dependencies.
 */
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

extensions.configure<KotlinMultiplatformExtension> {
    android {
        compileSdk = 37
        minSdk = 29
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        withHostTest {}
        // Required for Compose Multiplatform resources (packed as Android assets).
        // Off by default for com.android.kotlin.multiplatform.library modules.
        androidResources.enable = true
    }

    iosArm64()
    iosSimulatorArm64()
}
