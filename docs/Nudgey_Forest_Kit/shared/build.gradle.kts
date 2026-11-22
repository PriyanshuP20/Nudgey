plugins { kotlin("multiplatform"); id("com.android.library") }
kotlin {
    androidTarget { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    jvm()
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework { baseName = "NudgeyForestShared"; isStatic = true }
    }
    sourceSets { commonTest.dependencies { implementation(kotlin("test")) } }
}
android {
    namespace = "com.nudgey.forest.shared"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
