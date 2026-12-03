package sample.android

import android.graphics.Bitmap
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.services.storage.TestStorage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The Form tab on Android, as a user would use it: press Book, and the event for the agent appears. */
@RunWith(AndroidJUnit4::class)
class FormTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun bookSendsTheFormToTheAgent() {
        compose.onNode(hasText("Form")).performClick()
        waitForText("Book")
        compose.onNode(hasText("Book")).performClick()
        // The event the app would send to its agent, with the field's value in its context.
        waitForText("book_table from submit on booking: {guest=Ada, party=[2]}")
        compose.waitForIdle()

        // The whole screen, like the iOS UI test's. The connected test task copies it to
        // build/outputs/connected_android_test_additional_output/ (scripts/verify-samples.sh).
        val screenshot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: error("No screenshot")
        TestStorage().openOutputFile("android-form.png").use { screenshot.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitForText(text: String) =
        compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
}
