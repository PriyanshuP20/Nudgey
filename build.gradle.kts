// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.sqldelight) apply false
}

tasks.register<Exec>("motionAudit") {
    group = "verification"
    description = "Audits animated composables for reduced-motion coverage."
    workingDir = rootDir
    commandLine("bash", "scripts/audit_motion.sh")
}

tasks.register<Exec>("forestAssetAudit") {
    group = "verification"
    description = "Audits Living Forest runtime assets and reports production art gaps."
    workingDir = rootDir
    commandLine("python3", "scripts/forest_asset_audit.py", "--root", rootDir.absolutePath)
}

tasks.register<Exec>("forestAssetReleaseGate") {
    group = "verification"
    description = "Fails until Living Forest production artwork and licences are approved."
    workingDir = rootDir
    commandLine("python3", "scripts/forest_asset_audit.py", "--root", rootDir.absolutePath, "--release")
}
