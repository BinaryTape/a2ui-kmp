package ai.littlepress.a2ui.integration

import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.a2ui.model.catalog.A2uiFunction
import androidx.a2ui.model.catalog.A2uiFunctionDefinition
import androidx.a2ui.model.protocol.A2uiDataPath
import androidx.a2ui.model.protocol.A2uiExecutionContext
import androidx.compose.material3.a2ui.catalog.A2uiAudioPlayerRenderer
import androidx.compose.material3.a2ui.catalog.A2uiImageRenderer
import androidx.compose.material3.a2ui.catalog.A2uiVideoRenderer
import androidx.compose.material3.a2ui.catalog.MaterialA2uiBasicCatalogV1Defaults
import androidx.compose.material3.a2ui.catalog.materialA2uiBasicCatalogV1
import kotlin.test.Test
import kotlin.test.assertEquals

/** The basic catalog's openUrl as an agent calls it, from the published artifacts. */
class OpenUrlTest {
    @Test
    fun appOpenerGetsTheUrlsItGetsOnAndroid() {
        val received = mutableListOf<String>()
        val functions = object : A2uiBasicCatalogV1.Functions {
            override fun openUrl(url: String, executionContext: A2uiExecutionContext) {
                received += url
            }
        }
        val openUrl = openUrl(functions)
        val results = ANDROID_APP_OPENER_RESULTS.keys.associateWith { url ->
            received.clear()
            outcome { openUrl.execute(mapOf("url" to url), NoExecutionContext) } ?: ("gets " + received.single())
        }
        results.forEach { (url, result) -> println("A2UI-APP-OPENER ${platformName()} | $url | $result") }
        assertEquals(ANDROID_APP_OPENER_RESULTS, results)
    }

    @Test
    fun defaultOpenerRefusesWhatAndroidCannotOpen() {
        val openUrl = openUrl(basicFunctions() ?: return)
        val results = ANDROID_DEFAULT_OPENER_REJECTIONS.keys.associateWith { url ->
            // The error's class: its message describes the intent differently on each platform.
            outcome { openUrl.execute(mapOf("url" to url), NoExecutionContext) }?.substringBefore(':') ?: "opened"
        }
        results.forEach { (url, result) -> println("A2UI-DEFAULT-OPENER ${platformName()} | $url | $result") }
        assertEquals(ANDROID_DEFAULT_OPENER_REJECTIONS + knownDefaultOpenerDifferences(), results)
    }

    /** The exception's class and message, or null if [block] returns. */
    private fun outcome(block: () -> Unit): String? =
        try {
            block()
            null
        } catch (e: Exception) {
            "${e::class.simpleName}: ${e.message}"
        }

    private fun openUrl(functions: A2uiBasicCatalogV1.Functions): A2uiFunction = requireNotNull(
        materialA2uiBasicCatalogV1(
            image = MaterialA2uiBasicCatalogV1Defaults.image(A2uiImageRenderer { _, _, _, _, _ -> }),
            video = MaterialA2uiBasicCatalogV1Defaults.video(A2uiVideoRenderer { _, _, _ -> }),
            audioPlayer = MaterialA2uiBasicCatalogV1Defaults.audioPlayer(A2uiAudioPlayerRenderer { _, _, _, _ -> }),
            functions = functions,
        ).functions["openUrl"]
    )

    /** openUrl does not use its execution context. */
    private object NoExecutionContext : A2uiExecutionContext {
        override val dataPath: A2uiDataPath = A2uiDataPath("/")

        override fun evaluatePayload(payload: Any?): Any? = error("not used")

        override fun executeFunction(name: String, args: Map<String, Any>): Any? = error("not used")

        override fun <T : Any> getOrCreateFunctionScopedCache(functionDefinition: A2uiFunctionDefinition, factory: () -> T): T =
            error("not used")

        override fun resolveValue(path: A2uiDataPath): Any? = error("not used")
    }
}
