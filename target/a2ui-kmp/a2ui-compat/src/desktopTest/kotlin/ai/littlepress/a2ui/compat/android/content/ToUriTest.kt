package ai.littlepress.a2ui.compat.android.content

import ai.littlepress.a2ui.compat.android.net.Uri
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** Desktop opens URLs with java.net.URI, which is stricter than Android's Uri.parse. */
class ToUriTest {
    @Test
    fun validUrlsStayByteIdentical() {
        for (url in listOf(
            "https://example.com/path?query=1#fragment",
            "https://example.com/a%20b",
            "https://example.com/café",
            "https://[::1]:8080/a",
            "https://user:pass@example.com:8080/a",
            "mailto:someone@example.com",
        )) {
            assertEquals(url, toUri(url).toString())
        }
    }

    @Test
    fun encodesPathQueryAndFragment() {
        assertEquals("https://example.com/a%5Bb%5D?q=%5B1%5D#%5Bx%5D", toUri("https://example.com/a[b]?q=[1]#[x]").toString())
        val ipv6 = toUri("https://[::1]:8080/a[b]")!!
        assertEquals("https://[::1]:8080/a%5Bb%5D", ipv6.toString())
        assertEquals("[::1]", ipv6.host)
        assertEquals("https://example.com/a%C2%A0b%E3%80%80c", toUri("https://example.com/a b　c").toString())
    }

    @Test
    fun passesHostsOnAsTheyAre() {
        // The platform resolves the name: java.net.IDN would turn "straße" into "strasse", another domain.
        assertEquals("https://straße.example/", toUri("https://straße.example/").toString())
        assertEquals("https://bücher.example/a%20b", toUri("https://bücher.example/a b").toString())
        assertEquals("https://dev_preview.example/", toUri("https://dev_preview.example/").toString())
        assertEquals("https://user:pass@bücher.example:8080/", toUri("https://user:pass@bücher.example:8080/").toString())
        assertEquals("https://dev_preview.example:/", toUri("https://dev_preview.example:/").toString())
    }

    @Test
    fun extraColonsFailWithActivityNotFoundException() {
        for (url in listOf("https://example.com:80:90/", "https://2001:db8::7/")) {
            assertFailsWith<ActivityNotFoundException>(url) {
                Context().startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    @Test
    fun notAUrlOnDesktop() {
        for (url in listOf(
            "https://", "https:///path", "https://?q=1", "mailto:", "tel:",
            "http://exa mple.com", "https://example.com:notaport/", "https://dev_preview.example:80a/",
            "https://bücher.example:x/", "https://user@:80/", "https://[zz]/", "https://[::1/",
            "https://example.com:80:90/", "https://2001:db8::7/", "https://dev_preview.example:80:90/",
        )) {
            assertNull(toUri(url), url)
        }
    }
}
