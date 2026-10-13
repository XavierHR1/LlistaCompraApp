buildscript {
    dependencies {
        // AGP 9 porta el Kotlin Gradle Plugin 2.2.10; l'apugem per poder
        // consumir Firebase BOM 35 (compilat amb Kotlin 2.4).
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
        classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.4.21")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
}
