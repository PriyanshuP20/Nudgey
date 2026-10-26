plugins {
    `kotlin-dsl`
}

group = "com.littlebridge.nudgey.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}
