plugins {
    id("nudgey.kmp.library")
}

kotlin {
    android {
        namespace = "com.littlebridge.nudgey.core.analytics"
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
