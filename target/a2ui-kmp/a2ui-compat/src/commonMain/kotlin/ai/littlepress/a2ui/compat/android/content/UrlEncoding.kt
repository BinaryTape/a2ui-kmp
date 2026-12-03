package ai.littlepress.a2ui.compat.android.content

/**
 * [url] with the characters that strict URL parsers (java.net.URI; NSURL before iOS 17) reject in its
 * path, query and fragment percent-encoded as UTF-8, as browsers do; Android's Uri.parse takes them
 * as they are. A URL that needs none of this is returned unchanged.
 *
 * Kept: the RFC 3986 unreserved and reserved characters, valid `%XX` escapes, and the whole authority
 * (`//host`, with user and port): a host is never percent-encoded, and IPv6 brackets stay. Encoded:
 * every other ASCII character (a space, `"<>\^`{|}`), `[` and `]` outside the authority, a `%` that
 * does not start an escape, every `#` after the first, and Unicode spaces and controls (U+00A0,
 * U+3000, U+0085, U+2028). Other non-ASCII characters are kept, as java.net.URI accepts them, unless
 * [encodeNonAscii] (NSURL before iOS 17 accepts ASCII only).
 */
internal fun encodeUrl(url: String, encodeNonAscii: Boolean = false): String {
    val authority = authorityRange(url)
    val out = StringBuilder(url.length)
    var fragment = false
    var i = 0
    while (i < url.length) {
        val c = url[i]
        // A character, or a surrogate pair, that is not encoded on its own.
        val length = if (c.isHighSurrogate() && i + 1 < url.length && url[i + 1].isLowSurrogate()) 2 else 1
        val keep = when {
            i in authority -> true
            c == '%' -> i + 2 < url.length && url[i + 1].isHexDigit() && url[i + 2].isHexDigit()
            c == '#' -> !fragment.also { fragment = true }
            c == '[' || c == ']' -> false
            c.code < 0x80 -> c.isLetterOrDigit() || c in KEPT_ASCII
            else -> !encodeNonAscii && !(c.isWhitespace() || c.isISOControl())
        }
        val text = url.substring(i, i + length)
        if (keep) {
            out.append(text)
        } else {
            for (byte in text.encodeToByteArray()) {
                out.append('%').append(HEX[(byte.toInt() shr 4) and 0xF]).append(HEX[byte.toInt() and 0xF])
            }
        }
        i += length
    }
    return out.toString()
}

/** Where [url]'s authority (`user@host:port` after `scheme://`) is, or an empty range if it has none. */
internal fun authorityRange(url: String): IntRange {
    val colon = url.indexOf(':')
    val scheme = if (colon > 0) url.substring(0, colon) else return IntRange.EMPTY
    if (!scheme[0].isAsciiLetter() || !scheme.all { it.isAsciiLetter() || it in "0123456789+-." }) return IntRange.EMPTY
    if (!url.startsWith("//", colon + 1)) return IntRange.EMPTY
    val start = colon + 3
    val end = url.indexOfAny(charArrayOf('/', '?', '#'), start).let { if (it < 0) url.length else it }
    return start until end
}

/** ASCII letters and digits are kept too. */
private const val KEPT_ASCII = "-._~:/?#[]@!$&'()*+,;="
private const val HEX = "0123456789ABCDEF"

private fun Char.isHexDigit(): Boolean = this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'

private fun Char.isAsciiLetter(): Boolean = this in 'a'..'z' || this in 'A'..'Z'
