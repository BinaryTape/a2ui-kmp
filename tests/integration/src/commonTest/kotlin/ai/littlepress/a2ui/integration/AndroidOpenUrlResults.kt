package ai.littlepress.a2ui.integration

import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1

/**
 * A2uiBasicCatalogV1.Functions(context) whose context records the URL of every intent it is asked
 * to start instead of starting it; null where there is no Context (Android local unit tests). On
 * desktop and iOS this replaces Context.startActivity, so the check a2ui-compat makes there before
 * opening a URL is not part of the results (a2ui-compat's own tests cover it).
 */
expect fun urlRecordingFunctions(startedUrls: MutableList<String>): A2uiBasicCatalogV1.Functions?

/** The URLs whose openUrl result here differs from [ANDROID_OPEN_URL_RESULTS], with the result here. */
expect fun knownOpenUrlDifferences(): Map<String, String>

/**
 * The basic catalog's openUrl with the official Android artifacts (Android 15 emulator): for each URL,
 * the URL of the intent its Context is asked to start, or the error. On Android every URL that is not
 * empty reaches the Context, as an ACTION_VIEW intent in CATEGORY_BROWSABLE with the scheme in lower
 * case: Android then opens it with an installed app that accepts links from untrusted sources.
 */
val ANDROID_OPEN_URL_RESULTS: Map<String, String> = mapOf(
    "https://example.com/path?query=1#fragment" to "opens https://example.com/path?query=1#fragment",
    "HTTPS://Example.com/Path" to "opens https://Example.com/Path",
    "http://example.com" to "opens http://example.com",
    "mailto:someone@example.com?subject=hi there" to "opens mailto:someone@example.com?subject=hi there",
    "tel:+1 555 555 0123" to "opens tel:+1 555 555 0123",
    "file:///etc/hosts" to "opens file:///etc/hosts",
    "javascript:alert(1)" to "opens javascript:alert(1)",
    "example.com" to "opens example.com",
    "https://example.com/\npath" to "opens https://example.com/\npath",
    "" to "A2uiRuntimeException: Function openUrl was invoked with an empty URL",
)

/**
 * What the basic catalog's openUrl gives on desktop and iOS where it differs from Android: it checks
 * URLs with upstream's A2uiOpenUrlFunction, which allows http, https, mailto and tel only (Android's
 * 1.0.0-alpha03 basic catalog only rejects an empty URL and leaves the rest to CATEGORY_BROWSABLE).
 */
val OPEN_URL_DIFFERENCES_OUTSIDE_ANDROID: Map<String, String> = mapOf(
    "file:///etc/hosts" to "A2uiRuntimeException: Function openUrl was invoked with the unsupported URL scheme 'file'. Allowed schemes: https, http, mailto, tel",
    "javascript:alert(1)" to "A2uiRuntimeException: Function openUrl was invoked with the unsupported URL scheme 'javascript'. Allowed schemes: https, http, mailto, tel",
    "example.com" to "A2uiRuntimeException: Function openUrl was invoked with a URL that has no scheme",
    "https://example.com/\npath" to "A2uiRuntimeException: Function openUrl was invoked with a URL with control characters",
)
