plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)

    // Declared but NOT applied by default; applied below only when telemetry=firebase.
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
}

val telemetryMode = (providers.gradleProperty("samplecodebase.telemetry").orNull ?: "none").lowercase()
val firebaseTelemetryEnabled = telemetryMode == "firebase"

if (firebaseTelemetryEnabled) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

android {
    namespace = "com.littlebridge.samplecodebase"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.littlebridge.samplecodebase"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // Auth mode flag: open | on_device | provider (override with -Psamplecodebase.authMode=...)
        buildConfigField(
            "String",
            "AUTH_MODE",
            "\"${providers.gradleProperty("samplecodebase.authMode").orNull ?: "open"}\"",
        )

        // Telemetry flag: none | firebase (override with -Psamplecodebase.telemetry=...)
        buildConfigField(
            "String",
            "TELEMETRY",
            "\"$telemetryMode\"",
        )
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${providers.gradleProperty("samplecodebase.apiBaseUrl").orNull ?: "https://jsonplaceholder.typicode.com"}\"",
            )
        }
        release {
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${providers.gradleProperty("samplecodebase.apiBaseUrlRelease").orNull ?: "https://jsonplaceholder.typicode.com"}\"",
            )
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    bundle {
        language {
            // In-app language switching needs every locale available at runtime.
            enableSplit = false
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))
    implementation(project(":core:notification"))
    implementation(project(":core:auth"))
    implementation(project(":core:analytics"))
    implementation(project(":core:analytics-firebase"))
    implementation(project(":core:featureflags"))
    implementation(project(":core:localization"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:home"))
    implementation(project(":feature:settings"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)

    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(compose.ui)

    if (firebaseTelemetryEnabled) {
        implementation(platform(libs.firebase.bom))
        implementation(libs.firebase.analytics)
        implementation(libs.firebase.crashlytics)
    }

    testImplementation(libs.junit)
}
