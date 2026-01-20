// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false

    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

val kotlinVersion = libs.versions.kotlin.get()

subprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") {
                useVersion(kotlinVersion)
                because("Align Kotlin artifacts with Kotlin Gradle Plugin $kotlinVersion")
            }
        }
    }
}
