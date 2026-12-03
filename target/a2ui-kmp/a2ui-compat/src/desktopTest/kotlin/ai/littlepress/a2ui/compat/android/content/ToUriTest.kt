package ai.littlepress.a2ui.compat.android.content

import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun writesANonAsciiHostInAscii() {
        val uri = toUri("https://bücher.example/a b")!!
        assertEquals("https://xn--bcher-kva.example/a%20b", uri.toString())
        assertEquals("xn--bcher-kva.example", uri.host)
        assertEquals("https://user@xn--bcher-kva.example:8080/", toUri("https://user@bücher.example:8080/").toString())
    }

    @Test
    fun notAUrlOnDesktop() {
        for (url in listOf("https://", "mailto:", "tel:", "http://exa mple.com", "https://example.com:notaport/", "https://[zz]/")) {
            assertNull(toUri(url), url)
        }
    }
}
