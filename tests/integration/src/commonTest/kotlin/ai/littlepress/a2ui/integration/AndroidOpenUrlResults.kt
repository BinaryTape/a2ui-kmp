package ai.littlepress.a2ui.integration

/**
 * The basic catalog's openUrl with the app's own `Functions.openUrl`, on the official Android
 * artifacts (Android 15 emulator): for each URL an agent may send, the URL the app's openUrl gets, or
 * the error. The catalog only rejects an empty URL and hands every other one to the app unchanged, so
 * the app decides what to open. Desktop and iOS give the same results.
 */
val ANDROID_APP_OPENER_RESULTS: Map<String, String> = mapOf(
    "https://example.com/path?query=1#fragment" to "gets https://example.com/path?query=1#fragment",
    "HTTPS://Example.com/Path" to "gets HTTPS://Example.com/Path",
    "http://example.com" to "gets http://example.com",
    "mailto:someone@example.com?subject=hi there" to "gets mailto:someone@example.com?subject=hi there",
    "tel:+1 555 555 0123" to "gets tel:+1 555 555 0123",
    "file:///etc/hosts" to "gets file:///etc/hosts",
    "javascript:alert(1)" to "gets javascript:alert(1)",
    "example.com" to "gets example.com",
    "https://example.com/\npath" to "gets https://example.com/\npath",
    "" to "A2uiRuntimeException: Function openUrl was invoked with an empty URL",
)

/**
 * The basic catalog's openUrl with the default opener, `A2uiBasicCatalogV1.Functions(context)`, for
 * URLs that A2UI's openUrl does not allow, on the official Android artifacts (Android 15 emulator):
 * the class of the error. On Android the default opener starts an ACTION_VIEW intent in
 * CATEGORY_BROWSABLE. Android refuses to pass a `file:` URL to another app (FileUriExposedException,
 * for apps that target Android 7 or later), and no app accepts `javascript:` or a URL without a scheme
 * as a link. Only URLs whose result does not depend on the apps installed are here; allowed URLs
 * would open an app, so they are not tried.
 */
val ANDROID_DEFAULT_OPENER_REJECTIONS: Map<String, String> = mapOf(
    "file:///etc/hosts" to "FileUriExposedException",
    "javascript:alert(1)" to "ActivityNotFoundException",
    "example.com" to "ActivityNotFoundException",
)

/** Where the default opener's error differs from [ANDROID_DEFAULT_OPENER_REJECTIONS], the error here. */
expect fun knownDefaultOpenerDifferences(): Map<String, String>
