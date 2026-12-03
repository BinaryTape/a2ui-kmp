package ai.littlepress.a2ui.integration

import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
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

/**
 * The basic catalog's openUrl as an agent calls it, from the published artifacts: which URLs reach
 * the platform, in what form, and which fail ([ANDROID_OPEN_URL_RESULTS]).
 */
class OpenUrlTest {
    @Test
    fun opensTheUrlsAndroidOpens() {
        val started = mutableListOf<String>()
        val functions = urlRecordingFunctions(started) ?: return
        val openUrl = requireNotNull(catalog(functions).functions["openUrl"])
        val results = ANDROID_OPEN_URL_RESULTS.keys.associateWith { url ->
            started.clear()
            try {
                openUrl.execute(mapOf("url" to url), NoExecutionContext)
                "opens " + started.single()
            } catch (e: Exception) {
                "${e::class.simpleName}: ${e.message}"
            }
        }
        results.forEach { (url, result) -> println("A2UI-OPEN-URL ${platformName()} | $url | $result") }
        assertEquals(ANDROID_OPEN_URL_RESULTS + knownOpenUrlDifferences(), results)
    }

    private fun catalog(functions: A2uiBasicCatalogV1.Functions) = materialA2uiBasicCatalogV1(
        image = MaterialA2uiBasicCatalogV1Defaults.image(A2uiImageRenderer { _, _, _, _, _ -> }),
        video = MaterialA2uiBasicCatalogV1Defaults.video(A2uiVideoRenderer { _, _, _ -> }),
        audioPlayer = MaterialA2uiBasicCatalogV1Defaults.audioPlayer(A2uiAudioPlayerRenderer { _, _, _, _ -> }),
        functions = functions,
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
