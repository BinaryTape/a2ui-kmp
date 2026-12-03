plugins {
    kotlin("multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("a2ui.publish")
}

a2uiPublishing {
    androidArtifact = "androidx.a2ui.compose:compose-ui-tooling-preview"
}

kotlin {
    a2uiTargets()
    upstreamSources(this, "a2ui/compose/compose-ui-tooling-preview")
    upstreamUiTestsOnDesktop(this, "a2ui/compose/compose-ui-tooling-preview")

    sourceSets {
        commonMain {
            dependencies {
                api(project(":a2ui-model"))
                api(project(":compose-runtime"))
                api(project(":compose-ui"))
                api(libs.compose.runtime)
                // PreviewParameterProvider: Compose Multiplatform has it in common code.
                api(libs.compose.ui.tooling.preview)
                implementation(project(":a2ui-engine"))
            }
        }
        named("desktopTest") {
            // runComposeUiTest is still experimental in Compose Multiplatform 1.12.
            languageSettings.optIn("androidx.compose.ui.test.ExperimentalTestApi")
            dependencies {
                implementation(project(":compose-ui-testing"))
                implementation(libs.compose.foundation)
                implementation(libs.compose.ui.test)
                implementation(desktopRuntime(libs.versions.composeMultiplatform.get()))
                implementation(kotlin("test"))
                implementation(libs.junit)
                implementation(libs.truth)
            }
        }
    }
}
