plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    // The Android library that ../androidApp, the Android app, shows.
    android {
        namespace = "sample.shared"
        compileSdk {
            version = release(libs.versions.androidCompileSdk.get().toInt()) {
                minorApiLevel = libs.versions.androidCompileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.androidMinSdk.get().toInt()
    }
    jvm("desktop")
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        // The framework the Xcode project in ../iosApp links (embedAndSignAppleFrameworkForXcode).
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.a2ui.material3.kmp)
            implementation(libs.a2ui.compose.ui.kmp)
            implementation(libs.compose.material3)
            implementation(libs.kotlinx.coroutines.core)
        }
        named("desktopMain").dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
        named("desktopTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
        }
    }
}

// The UI test saves its screenshots there (build/screenshots/desktop-<tab>.png); declared so that
// Gradle runs the test again when they are missing.
tasks.named<Test>("desktopTest") {
    outputs.dir(layout.buildDirectory.dir("screenshots"))
}

compose.desktop {
    application {
        mainClass = "sample.MainKt"
    }
}
