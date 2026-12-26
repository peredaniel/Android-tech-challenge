// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.spotless)
}

// Code style: `./gradlew spotlessCheck` reports violations, `./gradlew spotlessApply` fixes them.
// ktlint reads its rules from .editorconfig.
spotless {
    val ktlintVersion = libs.versions.ktlint.get()
    val editorConfig = rootProject.file(".editorconfig")

    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint(ktlintVersion).setEditorConfigPath(editorConfig)
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**")
        ktlint(ktlintVersion).setEditorConfigPath(editorConfig)
    }
    format("misc") {
        target("**/*.md", "**/*.toml", "**/*.yml", "**/.gitignore", ".editorconfig")
        targetExclude("**/build/**", ".gradle/**", ".kotlin/**")
        trimTrailingWhitespace()
        endWithNewline()
    }
}
