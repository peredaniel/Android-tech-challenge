plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.kover)
}

kotlin {
    jvmToolchain(21)
}

android {
    namespace = "com.prietomartinez.techchallenge"
    compileSdk {
        // Compose 1.13 needs the 37.1 APIs or later.
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.prietomartinez.techchallenge"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // Runs the instrumented tests in a HiltTestApplication.
        testInstrumentationRunner = "com.prietomartinez.techchallenge.testing.HiltTestRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    testOptions {
        // Android APIs such as android.util.Log return default values in JVM unit tests instead of throwing.
        unitTests.isReturnDefaultValues = true
        // Robolectric, which the snapshot tests run on, needs the app's resources.
        unitTests.isIncludeAndroidResources = true
        // Names the snapshots `<test class>.<test method>.png`.
        unitTests.all { it.systemProperty("roborazzi.record.namingStrategy", "testClassAndMethod") }
    }
    buildFeatures {
        compose = true
    }
    lint {
        warningsAsErrors = true
        // These checks look up the newest releases online, so their result changes without any
        // change in the repository: a new library release would break CI. Versions are updated on
        // purpose instead, and some are held back on purpose (see CLAUDE.md).
        disable +=
            setOf(
                "AndroidGradlePluginVersion",
                "GradleDependency",
                "NewerVersionAvailable",
            )
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.lifecycle.viewmodel.testing)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.kotlinx.serialization.json)
    androidTestImplementation(libs.okhttp.mockwebserver)
    kspAndroidTest(libs.hilt.compiler)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Snapshot tests: `./gradlew recordRoborazziDebug` records the reference images,
// `./gradlew verifyRoborazziDebug` compares against them.
roborazzi {
    outputDir.set(file("src/test/snapshots"))
}

// Code coverage of the unit and snapshot tests: `./gradlew koverHtmlReportDebug` (to read) or
// `koverXmlReportDebug` (for Coveralls), in app/build/reports/kover/. Only the app's own code
// counts: the code Hilt and the Compose compiler generate is left out.
kover {
    reports {
        filters {
            excludes {
                classes(
                    // Hilt and Dagger
                    "dagger.hilt.internal.aggregatedroot.codegen.*",
                    "hilt_aggregated_deps.*",
                    "*.Hilt_*",
                    "*_HiltModules*",
                    "*_HiltComponents*",
                    "*_ComponentTreeDeps",
                    "*_GeneratedInjector",
                    "*_Factory",
                    "*_Factory\$*",
                    "*_Provide*Factory",
                    "*_Provide*Factory\$*",
                    "*_Impl",
                    "*_MembersInjector",
                    "*.Dagger*",
                    // The Compose compiler
                    "*.ComposableSingletons*",
                    // Android
                    "*.BuildConfig",
                )
            }
        }
    }
}
