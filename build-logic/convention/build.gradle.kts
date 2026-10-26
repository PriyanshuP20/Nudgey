plugins {
    `kotlin-dsl`
}

group = "com.littlebridge.samplecodebase.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}
