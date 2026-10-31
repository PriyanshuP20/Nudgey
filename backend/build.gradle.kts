plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
    application
}

group = "com.littlebridge.nudgey"
version = "0.1.0"

// Version family aligned with the app's Ktor client (libs.versions.toml ktor = "3.6.0").
val ktorVersion = "3.6.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    implementation("org.slf4j:slf4j-simple:2.0.17")

    testImplementation(kotlin("test"))
    testImplementation("io.ktor:ktor-server-test-host:$ktorVersion")
}

kotlin {
    jvmToolchain(21)
}

// Task 9 fills routes/plugins per architecture.md §5 (render-deployed, Docker runtime).
application {
    mainClass.set("com.littlebridge.nudgey.api.ApplicationKt")
}
