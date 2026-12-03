package ai.littlepress.a2ui.compat.android.content

import java.awt.Desktop
import java.net.URI
import java.net.URISyntaxException

internal actual fun openUrl(url: String) {
    check(Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
        "Opening URLs is not supported on this desktop"
    }
    // Desktop.browse passes uri.toString(), the string toUri parsed, to the platform: macOS's
    // LaunchServices, xdg-open or gnome_url_show on Linux, the system's default browser on Windows.
    Desktop.getDesktop().browse(requireNotNull(toUri(url)) { "Not a URL: $url" })
}

internal actual fun isPlatformUrl(url: String): Boolean = toUri(url) != null

/**
 * [url] as a java.net.URI, or null if it is not one. Android's Uri.parse and iOS's NSURL take URLs
 * that java.net.URI rejects (A2UI's openUrl allows "https://example.com/a b" or "tel:+1 555 0123"),
 * so the characters it does not accept in the path, query and fragment are percent-encoded first
 * ([encodeUrl]). The host is passed on as it is: the platform that opens the URL resolves a
 * non-ASCII host (IDNA) itself, and java.net.IDN's older rules would name another domain
 * ("straße" as "strasse"). Null for what is still not a URL: nothing after the scheme ("https://",
 * "mailto:"), an empty host, a host with a space, a port that is not a number, or a malformed IPv6
 * address.
 */
internal fun toUri(url: String): URI? {
    val encoded = encodeUrl(url)
    val uri = try {
        URI(encoded)
    } catch (e: URISyntaxException) {
        return null
    }
    val authority = authorityRange(encoded)
    if (authority.isEmpty()) {
        // No authority ("mailto:x"), or "//" with nothing in it ("https:///path").
        return if (EMPTY_AUTHORITY.containsMatchIn(encoded)) null else uri
    }
    // java.net.URI takes a host it does not know as a name ("registry-based" authority, host null),
    // such as a non-ASCII host or one with "_", without checking the port: check it here.
    if (uri.host == null) {
        val hostAndPort = encoded.substring(authority.first, authority.last + 1).substringAfterLast('@')
        if (hostAndPort.isEmpty() || hostAndPort.startsWith("[")) return null
        // Bracketed IPv6 hosts are parsed by java.net.URI itself, so here the first ':' ends the host:
        // "example.com:80:90" and an unbracketed "2001:db8::7" are not URLs.
        val port = hostAndPort.substringAfter(':', "")
        if (!port.all { it in '0'..'9' } || hostAndPort.substringBefore(':').isEmpty()) return null
    }
    return uri
}

private val EMPTY_AUTHORITY = Regex("^[A-Za-z][A-Za-z0-9+.-]*://([/?#]|$)")
