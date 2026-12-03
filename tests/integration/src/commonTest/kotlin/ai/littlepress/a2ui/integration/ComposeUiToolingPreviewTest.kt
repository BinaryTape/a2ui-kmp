package ai.littlepress.a2ui.integration

import androidx.a2ui.compose.ui.A2uiCatalog
import androidx.a2ui.compose.ui.tooling.preview.A2uiPreviewParameterProvider
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * compose-ui-tooling-preview resolves and links from its published artifacts (upstream's own tests,
 * which render the surfaces, run on desktop in target/a2ui-kmp).
 */
class ComposeUiToolingPreviewTest {
    private val catalog = A2uiCatalog("https://example.com/preview-catalog.json", emptyList())
    private val messages = listOf(
        """{"version": "v0.9", "createSurface": {"surfaceId": "preview", "catalogId": "${catalog.id}"}}""",
    )

    @Test
    fun namedSurfaces() {
        val provider = A2uiPreviewParameterProvider(catalog, mapOf("First" to messages, "Second" to messages))
        assertEquals(2, provider.values.count())
        assertEquals(listOf("First", "Second"), List(2) { provider.getDisplayName(it) })
    }

    @Test
    fun oneSurfaceHasNoName() {
        val provider = A2uiPreviewParameterProvider(catalogProvider = { catalog }, jsonMessages = messages)
        assertEquals(1, provider.values.count())
        assertEquals(null, provider.getDisplayName(0))
    }
}
