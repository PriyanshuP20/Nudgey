plugins {
    id("samplecodebase.kmp.library")
}

kotlin {
    android {
        namespace = "com.littlebridge.samplecodebase.core.analytics"
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
