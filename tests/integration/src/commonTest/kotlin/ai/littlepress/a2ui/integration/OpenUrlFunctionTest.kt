package ai.littlepress.a2ui.integration

import androidx.a2ui.model.catalog.functions.A2uiOpenUrlFunction
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * a2ui-model's A2uiOpenUrlFunction, from the published artifacts in both runs: the alpha03 rules for
 * which URLs it hands to its A2uiUrlOpener (http, https, mailto and tel, without control characters),
 * the same on every platform as on Android.
 */
class OpenUrlFunctionTest {
    @Test
    fun opensOnlyTheUrlsA2uiAllows() {
        val opened = mutableListOf<String>()
        val function = A2uiOpenUrlFunction { opened += it }
        val results = EXPECTED.keys.associateWith { url ->
            opened.clear()
            try {
                function.execute(mapOf("url" to url), NoExecutionContext)
                "opens " + opened.single()
            } catch (e: Exception) {
                "${e::class.simpleName}: ${e.message}"
            }
        }
        assertEquals(EXPECTED, results)
    }

    private companion object {
        const val ALLOWED = "Allowed schemes: https, http, mailto, tel"
        val EXPECTED = mapOf(
            "https://example.com/a b" to "opens https://example.com/a b",
            "HTTPS://example.com" to "opens HTTPS://example.com",
            "http://example.com" to "opens http://example.com",
            "mailto:someone@example.com" to "opens mailto:someone@example.com",
            "tel:+1 555 0123" to "opens tel:+1 555 0123",
            "file:///etc/hosts" to "A2uiRuntimeException: Function openUrl was invoked with the unsupported URL scheme 'file'. $ALLOWED",
            "javascript:alert(1)" to "A2uiRuntimeException: Function openUrl was invoked with the unsupported URL scheme 'javascript'. $ALLOWED",
            "example.com" to "A2uiRuntimeException: Function openUrl was invoked with a URL that has no scheme",
            "https://example.com/\tpath" to "A2uiRuntimeException: Function openUrl was invoked with a URL with control characters",
            "" to "A2uiRuntimeException: Function openUrl was invoked with an empty URL",
        )
    }
}
