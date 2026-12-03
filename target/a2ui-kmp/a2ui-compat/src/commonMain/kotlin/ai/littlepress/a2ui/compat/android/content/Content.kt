package ai.littlepress.a2ui.compat.android.content

import ai.littlepress.a2ui.compat.android.net.Uri

/**
 * Stands in for android.content.Context on desktop and iOS, where upstream only uses it to open
 * URLs: `startActivity` with an ACTION_VIEW [Intent] opens the URL with the platform (the default
 * browser on desktop, UIApplication on iOS). Create one with `Context()`.
 *
 * Only the URLs that A2UI's `openUrl` allows are opened: http, https, mailto and tel, without
 * control characters (see [isOpenableUrl]). On Android, upstream's intent only reaches activities
 * that accept links from untrusted sources (CATEGORY_BROWSABLE); here nothing filters what the
 * platform does with a URL, so any other URL fails with [ActivityNotFoundException], as an intent
 * that no activity handles does on Android. So does a URL the platform cannot represent (see
 * [isPlatformUrl]), such as "https://" on desktop or a host with a space.
 *
 * It is not android.content.Context: on Android, common code cannot pass it to the official
 * artifacts, so call APIs that take a Context from Android code there.
 */
public open class Context {
    public open val applicationContext: Context
        get() = this

    public open fun startActivity(intent: Intent) {
        require(intent.action == Intent.ACTION_VIEW) { "Only ACTION_VIEW intents are supported: ${intent.action}" }
        val url = requireNotNull(intent.data) { "ACTION_VIEW intent without a URL" }.toString()
        if (!isOpenableUrl(url) || !isPlatformUrl(url)) throw ActivityNotFoundException("No activity found to handle $intent")
        openUrl(url)
    }
}

/** Opens [url] with the platform; [isPlatformUrl] is true for it. */
internal expect fun openUrl(url: String)

/**
 * Whether the platform can open [url] as a URL: desktop as a java.net.URI with a host if it has an
 * authority, iOS as an NSURL (both after [encodeUrl]).
 */
internal expect fun isPlatformUrl(url: String): Boolean

/**
 * Whether [url] is one that upstream's `A2uiOpenUrlFunction` (a2ui-model, 1.0.0-alpha03) opens,
 * with the same checks: not empty, no control characters, and a scheme (the text before the first
 * ':') that is http, https, mailto or tel in any case.
 */
internal fun isOpenableUrl(url: String): Boolean {
    if (url.isEmpty() || url.any { it.isISOControl() }) return false
    val scheme = url.substringBefore(':', missingDelimiterValue = "")
    return scheme.isNotEmpty() && scheme.lowercase() in OPENABLE_SCHEMES
}

/** The schemes of the A2UI basic catalog implementation guide, as in `A2uiOpenUrlFunction`. */
private val OPENABLE_SCHEMES = setOf("https", "http", "mailto", "tel")

/** Stands in for android.content.ActivityNotFoundException: no activity handles an [Intent]. */
public class ActivityNotFoundException(message: String) : RuntimeException(message)

/** The part of android.content.Intent that upstream uses. */
public class Intent(public val action: String, public val data: Uri?) {
    private val categories = mutableSetOf<String>()
    private var flags = 0

    public fun addCategory(category: String): Intent = apply { categories += category }

    public fun addFlags(flags: Int): Intent = apply { this.flags = this.flags or flags }

    override fun toString(): String = "Intent { act=$action cat=$categories dat=$data }"

    public companion object {
        public const val ACTION_VIEW: String = "android.intent.action.VIEW"
        public const val CATEGORY_BROWSABLE: String = "android.intent.category.BROWSABLE"
        public const val FLAG_ACTIVITY_NEW_TASK: Int = 0x10000000
    }
}
