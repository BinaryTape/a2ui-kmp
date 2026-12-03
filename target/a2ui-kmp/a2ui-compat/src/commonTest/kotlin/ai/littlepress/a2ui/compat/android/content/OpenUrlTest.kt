package ai.littlepress.a2ui.compat.android.content

import ai.littlepress.a2ui.compat.android.net.Uri
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The URLs Context opens on desktop and iOS: those upstream's A2uiOpenUrlFunction (a2ui-model
 * 1.0.0-alpha03) allows, checked the same way (its test cases are among these).
 */
class OpenUrlTest {
    @Test
    fun opensHttpHttpsMailtoAndTel() {
        for (url in listOf(
            "https://example.com",
            "https://example.com/path?query=1#fragment",
            "https://example.com/a b?q={x}|y",
            "http://example.com",
            "HTTP://example.com",
            "mailto:someone@example.com?subject=hi there",
            "tel:+1 555 555 0123",
        )) {
            assertTrue(isOpenableUrl(url), url)
        }
    }

    @Test
    fun schemeInAnyCaseIsTheSameScheme() {
        assertTrue(isOpenableUrl("HTTPS://example.com"))
        assertTrue(isOpenableUrl("Https://example.com"))
        // upstream's IntentUrlOpener normalizes the scheme before the Context sees it.
        assertEquals("https://Example.com/A", Uri.parse("HTTPS://Example.com/A").normalizeScheme().toString())
    }

    @Test
    fun rejectsOtherSchemes() {
        for (url in listOf(
            "file:///etc/passwd",
            "FILE:///etc/passwd",
            "javascript:alert(1)",
            "JavaScript:alert(1)",
            "data:text/html,<script>alert(1)</script>",
            "intent://example.com#Intent;scheme=https;end",
            "ftp://example.com",
            "sms:+15555550123",
            "https+evil://example.com",
            " https://example.com",
        )) {
            assertFalse(isOpenableUrl(url), url)
        }
    }

    @Test
    fun rejectsUrlsWithoutScheme() {
        for (url in listOf("", "example.com", "/relative/path", "//example.com/path", ":https://example.com", "?q=https://x")) {
            assertFalse(isOpenableUrl(url), url)
        }
    }

    @Test
    fun rejectsControlCharacters() {
        for (url in listOf(
            "https://example.com/\npath",
            "https://example.com/\rpath",
            "https://example.com/\tpath",
            "https://exa\u0000mple.com",
            "https://example.com/\u007F",
            "https://example.com/\u0085",
            "java\nscript:alert(1)",
        )) {
            assertFalse(isOpenableUrl(url), url)
        }
    }

    @Test
    fun startActivityRefusesUrlsItDoesNotOpen() {
        for (url in listOf("file:///etc/passwd", "javascript:alert(1)", "example.com", "https://example.com/\n")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url).normalizeScheme())
                .addCategory(Intent.CATEGORY_BROWSABLE)
            assertFailsWith<ActivityNotFoundException>(url) { Context().startActivity(intent) }
        }
    }
}
