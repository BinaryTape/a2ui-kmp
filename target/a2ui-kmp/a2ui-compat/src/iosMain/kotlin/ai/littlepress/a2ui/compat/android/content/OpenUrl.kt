package ai.littlepress.a2ui.compat.android.content

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

internal actual fun openUrl(url: String) {
    val nsUrl = requireNotNull(toNsUrl(url)) { "Not a URL: $url" }
    UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
}

internal actual fun isPlatformUrl(url: String): Boolean = toNsUrl(url) != null

/**
 * [url] as an NSURL, or null if it is not one. From iOS 17 NSURL percent-encodes what it does not
 * accept itself ("a b", "a[b]", U+00A0); before, it returns nil for such a URL and for any non-ASCII
 * character. So the path, query and fragment are encoded first ([encodeUrl], non-ASCII included),
 * the same on every iOS version. A host is never encoded: one with a space, or one with non-ASCII
 * letters before iOS 17, is not a URL.
 */
internal fun toNsUrl(url: String): NSURL? = NSURL.URLWithString(encodeUrl(url, encodeNonAscii = true))
