package ai.littlepress.a2ui.compat.android.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * iOS opens URLs as NSURL. The URL is encoded first, so the string NSURL gets is plain ASCII outside
 * the host, which NSURL accepts before iOS 17 too (this simulator runs a newer iOS).
 */
class ToNsUrlTest {
    @Test
    fun encodesPathQueryAndFragment() {
        assertEquals("https://example.com/a%5Bb%5D?q=%5B1%5D#%5Bx%5D", toNsUrl("https://example.com/a[b]?q=[1]#[x]")?.absoluteString)
        assertEquals("https://[::1]:8080/a%5Bb%5D", toNsUrl("https://[::1]:8080/a[b]")?.absoluteString)
        assertEquals("https://example.com/a%C2%A0b%E3%80%80c", toNsUrl("https://example.com/a b　c")?.absoluteString)
        assertEquals("https://example.com/caf%C3%A9", toNsUrl("https://example.com/café")?.absoluteString)
        assertEquals("https://example.com/a%20b", toNsUrl("https://example.com/a%20b")?.absoluteString)
    }

    @Test
    fun notAUrlOnIos() {
        for (url in listOf("http://exa mple.com", "https://example.com:notaport/", "https://example.com:80:90/", "https://2001:db8::7/")) {
            assertNull(toNsUrl(url), url)
        }
    }

    @Test
    fun hostsAsNsUrlTakesThem() {
        // As desktop, NSURL takes a host with "ß" or "_"; it writes non-ASCII hosts in ASCII by IDNA2008.
        assertEquals("https://xn--strae-oqa.example/", toNsUrl("https://stra\u00DFe.example/")?.absoluteString)
        assertEquals("https://dev_preview.example/", toNsUrl("https://dev_preview.example/")?.absoluteString)
        assertEquals("https://user:pass@example.com:8080/a", toNsUrl("https://user:pass@example.com:8080/a")?.absoluteString)
        // From iOS 17 NSURL writes a non-ASCII host in ASCII (IDN), as desktop does.
        assertEquals("https://xn--bcher-kva.example/a%20b", toNsUrl("https://b\u00FCcher.example/a b")?.absoluteString)
        // Unlike java.net.URI, NSURL takes a URL with nothing after the scheme, and any IPv6 brackets.
        for (url in listOf("https://", "mailto:", "tel:", "https://[zz]/")) {
            assertEquals(url, toNsUrl(url)?.absoluteString)
        }
    }
}
