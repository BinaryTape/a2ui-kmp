package ai.littlepress.a2ui.compat.android.content

import kotlin.test.Test
import kotlin.test.assertEquals

/** Desktop opens URLs with java.net.URI, which is stricter than Android's Uri.parse. */
class ToUriTest {
    @Test
    fun keepsValidUrls() {
        for (url in listOf(
            "https://example.com/path?query=1#fragment",
            "https://example.com/a%20b",
            "mailto:someone@example.com",
            "tel:+15555550123",
            "https://example.com/café",
        )) {
            assertEquals(url, toUri(url).toString())
        }
    }

    @Test
    fun encodesWhatJavaNetUriRejects() {
        assertEquals("https://example.com/a%20b?q=%7Bx%7D%7Cy", toUri("https://example.com/a b?q={x}|y").toString())
        assertEquals("mailto:someone@example.com?subject=hi%20there", toUri("mailto:someone@example.com?subject=hi there").toString())
        assertEquals("tel:+1%20555%20555%200123", toUri("tel:+1 555 555 0123").toString())
        assertEquals("https://example.com/100%25", toUri("https://example.com/100%").toString())
        assertEquals("https://example.com/%22%3C%3E%5C%5E%60", toUri("https://example.com/\"<>\\^`").toString())
        assertEquals("https://example.com/#a%23b", toUri("https://example.com/#a#b").toString())
    }
}
