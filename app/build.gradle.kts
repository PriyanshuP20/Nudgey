plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)

    // Declared but NOT applied by default; applied below only when telemetry=firebase.
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
}

val telemetryMode = (providers.gradleProperty("nudgey.telemetry").orNull ?: "none").lowercase()
val firebaseTelemetryEnabled = telemetryMode == "firebase"
val authMode = (providers.gradleProperty("nudgey.authMode").orNull ?: "open").lowercase()
val firebaseAuthEnabled = authMode == "provider"
val firebaseEnabled = firebaseTelemetryEnabled || firebaseAuthEnabled

// Task 8 R-21: never fall back to a placeholder API host.
val debugApiBaseUrl = providers.gradleProperty("nudgey.apiBaseUrl").orNull
    ?: error("Missing nudgey.apiBaseUrl (set it in gradle.properties or pass -Pnudgey.apiBaseUrl=...)")
val releaseApiBaseUrl = providers.gradleProperty("nudgey.apiBaseUrlRelease").orNull
    ?: error("Missing nudgey.apiBaseUrlRelease (set it in gradle.properties or pass -Pnudgey.apiBaseUrlRelease=...)")

// Release signing is supplied by the protected release pipeline (env vars), never
// committed. When absent, assembleRelease still produces an unsigned artifact so
// local verification keeps working.
val releaseStorePath = providers.environmentVariable("NUDGEY_RELEASE_STORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("NUDGEY_RELEASE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("NUDGEY_RELEASE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("NUDGEY_RELEASE_KEY_PASSWORD").orNull
val releaseSigningConfigured = listOf(
    releaseStorePath,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

if (firebaseEnabled) {
    apply(plugin = "com.google.gms.google-services")
    // Crashlytics is on the classpath via :core:analytics-firebase, so the
    // plugin must generate its build ID whenever Firebase initializes.
    apply(plugin = "com.google.firebase.crashlytics")
}

android {
    namespace = "com.littlebridge.nudgey"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.littlebridge.nudgey"
        minSdk = 29
        targetSdk = 37
        versionCode = providers.gradleProperty("nudgey.versionCode").orNull?.toIntOrNull() ?: 1
        versionName = providers.gradleProperty("nudgey.versionName").orNull ?: "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Auth mode flag: open | on_device | provider (override with -Pnudgey.authMode=...)
        buildConfigField(
            "String",
            "AUTH_MODE",
            "\"${providers.gradleProperty("nudgey.authMode").orNull ?: "open"}\"",
        )

        // Telemetry flag: none | firebase (override with -Pnudgey.telemetry=...)
        buildConfigField(
            "String",
            "TELEMETRY",
            "\"$telemetryMode\"",
        )
    }

    signingConfigs {
        // Project-local debug keystore: the machine-wide debug cert is bound to
        // an OAuth client on the legacy Firebase project (littlebridge-nudgey),
        // which blocks registering the same (package, cert) pair on
        // nudgey-littlebridge. Release signing is configured separately.
        getByName("debug") {
            storeFile = rootProject.file("keystores/debug.keystore")
        }
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = file(releaseStorePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"$debugApiBaseUrl\"",
            )
        }
        release {
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"$releaseApiBaseUrl\"",
            )
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            optimization {
                // packageScope is experimental: it applies aggressive R8
                // optimizations that override library consumer keep rules and
                // broke Kotlin facades and WorkManager/Room at runtime. Use
                // standard full-mode R8 (default scope) instead.
                enable = true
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

// Crashlytics mapping upload needs network + credentials; opt in explicitly so
// local/offline release builds stay reproducible.
tasks.matching { it.name.startsWith("uploadCrashlyticsMappingFile") }.configureEach {
    enabled = providers.gradleProperty("nudgey.uploadCrashlyticsMapping").orNull == "true"
}

dependencies {    implementation(project(":core:common"))
    implementation(project(":core:domain"))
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
    implementation(project(":feature:focus"))
    implementation(project(":feature:missions"))
    implementation(project(":feature:progress"))
    implementation(project(":feature:activities"))
    implementation(project(":feature:notifications"))
    implementation(project(":feature:appgate"))
    implementation(project(":feature:forest"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)

    implementation(libs.filament.android)
    implementation(libs.gltfio.android)
    implementation(libs.filament.utils.android)

    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.play.app.update)
    implementation(libs.coil.compose)
    implementation(libs.profileinstaller)
    implementation(libs.coil.network.ktor3)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    if (firebaseEnabled) {
        implementation(platform(libs.firebase.bom))
        implementation(libs.firebase.auth)
        implementation(libs.firebase.messaging)
        implementation(libs.kotlinx.coroutines.play.services)
    }

    if (firebaseTelemetryEnabled) {
        implementation(libs.firebase.analytics)
        implementation(libs.firebase.crashlytics)
    }

    // HTTP inspector: Chucker (real) in debug, identical-API no-op in release.
    // api_base_url's OkHttp engine types come from core:network via ktor.
    implementation(libs.okhttp)
    debugImplementation(libs.chucker)
    releaseImplementation(libs.chucker.noop)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.tooling.preview)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.activity.compose)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Living Forest art gate: release assemblies must not ship while mandatory
// production artwork or licences are missing. Debug/internal builds remain
// available for engineering with classified prototype assets.
tasks.matching { it.name == "bundleRelease" || it.name == "assembleRelease" }.configureEach {
    dependsOn(rootProject.tasks.named("forestAssetReleaseGate"))
}
