package ai.littlepress.a2ui.compat.android.content

import java.awt.Desktop
import java.net.IDN
import java.net.URI
import java.net.URISyntaxException

internal actual fun openUrl(url: String) {
    check(Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
        "Opening URLs is not supported on this desktop"
    }
    Desktop.getDesktop().browse(requireNotNull(toUri(url)) { "Not a URL: $url" })
}

internal actual fun isPlatformUrl(url: String): Boolean = toUri(url) != null

/**
 * [url] as a java.net.URI, or null if it is not one. Android's Uri.parse and iOS's NSURL take URLs
 * that java.net.URI rejects (A2UI's openUrl allows "https://example.com/a b" or "tel:+1 555 0123"),
 * so the characters it does not accept in the path, query and fragment are percent-encoded first
 * ([encodeUrl]), and a host with non-ASCII letters is written in its ASCII form (IDN:
 * "bücher.example" is "xn--bcher-kva.example"), as browsers do. A URL java.net.URI accepts as it is
 * stays unchanged, apart from such a host. Null for what is still not a URL: nothing after the scheme
 * ("https://", "mailto:"), or an authority without a valid host (a host with a space, a port that is
 * not a number, a malformed IPv6 address).
 */
internal fun toUri(url: String): URI? {
    val uri = try {
        URI(withAsciiHost(encodeUrl(url)))
    } catch (e: URISyntaxException) {
        return null
    }
    // java.net.URI accepts any authority as a "registry" name, with no host.
    return if (uri.rawAuthority != null && uri.host == null) null else uri
}

private fun withAsciiHost(url: String): String {
    val authority = authorityRange(url)
    if (authority.isEmpty()) return url
    val hostStart = url.lastIndexOf('@', authority.last).let { if (it < authority.first) authority.first else it + 1 }
    if (url.startsWith("[", hostStart)) return url
    val portColon = url.lastIndexOf(':', authority.last)
    val hostEnd = if (portColon >= hostStart) portColon else authority.last + 1
    val host = url.substring(hostStart, hostEnd)
    if (host.all { it.code < 0x80 }) return url
    val ascii = try {
        IDN.toASCII(host, IDN.ALLOW_UNASSIGNED)
    } catch (e: IllegalArgumentException) {
        return url
    }
    return url.substring(0, hostStart) + ascii + url.substring(hostEnd)
}
