package ai.littlepress.a2ui.compat.android.content

import ai.littlepress.a2ui.compat.android.net.Uri
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** How URLs are made acceptable to java.net.URI (desktop) and NSURL (iOS), and which ones cannot be. */
class UrlEncodingTest {
    @Test
    fun keepsValidUrlsAsTheyAre() {
        for (url in VALID) {
            assertEquals(url, encodeUrl(url), url)
        }
    }

    @Test
    fun encodesBracketsOutsideTheHost() {
        assertEquals(
            "https://example.com/a%5Bb%5D?q=%5B1%5D#%5Bx%5D",
            encodeUrl("https://example.com/a[b]?q=[1]#[x]"),
        )
        assertEquals("https://[::1]:8080/a%5Bb%5D", encodeUrl("https://[::1]:8080/a[b]"))
    }

    @Test
    fun encodesSpacesAndControlsOfEveryKind() {
        assertEquals("https://example.com/a%20b%C2%A0c%E3%80%80d", encodeUrl("https://example.com/a b c　d"))
        assertEquals("https://example.com/%C2%85%E2%80%A8%E2%80%A9", encodeUrl("https://example.com/\u0085\u2028\u2029"))
        assertEquals("tel:+1%20555%20555%200123", encodeUrl("tel:+1 555 555 0123"))
        assertEquals("mailto:someone@example.com?subject=hi%20there", encodeUrl("mailto:someone@example.com?subject=hi there"))
    }

    @Test
    fun encodesOtherAsciiStrayPercentAndSecondHash() {
        assertEquals("https://example.com/%22%3C%3E%5C%5E%60%7B%7C%7D", encodeUrl("https://example.com/\"<>\\^`{|}"))
        assertEquals("https://example.com/100%25?p=%252", encodeUrl("https://example.com/100%?p=%2"))
        assertEquals("https://example.com/#a%23b", encodeUrl("https://example.com/#a#b"))
    }

    @Test
    fun nonAsciiIsKeptForJavaAndEncodedForOldNsUrl() {
        assertEquals("https://example.com/café", encodeUrl("https://example.com/café"))
        assertEquals("https://example.com/caf%C3%A9", encodeUrl("https://example.com/café", encodeNonAscii = true))
        assertEquals("https://example.com/%F0%9F%98%80", encodeUrl("https://example.com/😀", encodeNonAscii = true))
    }

    @Test
    fun neverEncodesTheHost() {
        assertEquals("https://bücher.example/a%20b", encodeUrl("https://bücher.example/a b", encodeNonAscii = true))
        assertEquals("http://exa mple.com/x%20y", encodeUrl("http://exa mple.com/x y"))
        assertEquals("https://us er@example.com:80/", encodeUrl("https://us er@example.com:80/"))
    }

    @Test
    fun everyTrickyAllowedUrlIsAPlatformUrl() {
        for (url in VALID + TRICKY) {
            assertTrue(isOpenableUrl(url), url)
            assertTrue(isPlatformUrl(url), url)
        }
    }

    @Test
    fun urlsNoPlatformCanRepresentFailLikeDisallowedOnes() {
        for (url in listOf("http://exa mple.com", "https://example.com:notaport/")) {
            assertTrue(isOpenableUrl(url), url)
            assertFalse(isPlatformUrl(url), url)
            assertFailsWith<ActivityNotFoundException>(url) {
                Context().startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url).normalizeScheme()))
            }
        }
    }

    private companion object {
        val VALID = listOf(
            "https://example.com",
            "https://example.com/path?query=1#fragment",
            "https://example.com/a%20b?q=%E2%82%AC#x%5B",
            "https://user:pass@example.com:8080/a/b;c=d?e=f&g=h#i",
            "https://[::1]:8080/a",
            "https://[2001:db8::7]/",
            "http://example.com/~a-b_c.d!$&'()*+,;=:@/?/",
            "mailto:someone@example.com",
            "tel:+15555550123",
        )

        /** Allowed by A2UI's openUrl, but not accepted by java.net.URI, or NSURL before iOS 17, as they are. */
        val TRICKY = listOf(
            "https://example.com/a b",
            "https://example.com/a[b]?q=[1]#[x]",
            "https://[::1]:8080/a[b]",
            "https://example.com/a b",
            "https://example.com/a　b",
            "https://example.com/\u2028\u2029",
            "https://example.com/café",
            "https://example.com/😀",
            "https://example.com/\"<>\\^`{|}",
            "https://example.com/100%",
            "https://example.com/%zz",
            "https://example.com/#a#b#c",
            "HTTPS://example.com/A B",
            "https://example.com?q=a b&r=[]",
            "mailto:someone@example.com?subject=hi there",
            "tel:+1 555 555 0123",
        )
    }
}
