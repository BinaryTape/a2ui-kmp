package ai.littlepress.a2ui.compat.android.content

import java.awt.Desktop
import java.net.URI

internal actual fun openUrl(url: String) {
    check(Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
        "Opening URLs is not supported on this desktop"
    }
    Desktop.getDesktop().browse(toUri(url))
}

/**
 * [url] as a java.net.URI. Android's Uri.parse and iOS's NSURL take URLs that java.net.URI rejects
 * (A2UI's openUrl allows "https://example.com/a b" or "tel:+1 555 0123"), so the characters it does
 * not accept are percent-encoded (UTF-8) first, as browsers do: a space, `"<>\^`{|}`, a `%` that
 * does not start an escape, and every `#` after the first.
 */
internal fun toUri(url: String): URI {
    val out = StringBuilder()
    var fragment = false
    for ((i, c) in url.withIndex()) {
        val encode = when (c) {
            '%' -> !(i + 2 < url.length && url[i + 1].isHexDigit() && url[i + 2].isHexDigit())
            '#' -> fragment.also { fragment = true }
            else -> c in " \"<>\\^`{|}"
        }
        if (encode) c.toString().encodeToByteArray().forEach { out.append('%').append(HEX[(it.toInt() shr 4) and 0xF]).append(HEX[it.toInt() and 0xF]) }
        else out.append(c)
    }
    return URI(out.toString())
}

private const val HEX = "0123456789ABCDEF"

private fun Char.isHexDigit(): Boolean = this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
