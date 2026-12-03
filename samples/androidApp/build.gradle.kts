// The Android app: the screens of ../composeApp in an Activity. On Android the ai.littlepress.a2ui
// packages resolve to Google's androidx.a2ui artifacts (their Gradle module metadata says so).
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "sample.android"
    compileSdk {
        version = release(libs.versions.androidCompileSdk.get().toInt()) {
            minorApiLevel = libs.versions.androidCompileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "ai.littlepress.a2ui.sample"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        targetSdk = libs.versions.androidTargetSdk.get().toInt()
        versionCode = 1
        versionName = libs.versions.a2ui.get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // The UI test saves its screenshot with TestStorage; the connected test task copies it to
        // build/outputs/connected_android_test_additional_output/.
        testInstrumentationRunnerArguments["useTestStorageService"] = "true"
    }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(libs.androidx.activity.compose)

    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.storage)
    androidTestUtil(libs.androidx.test.services)
}
