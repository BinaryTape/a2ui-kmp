# Changelog

## 1.0.0-alpha03

Upstream: androidx.a2ui 1.0.0-alpha03 (2026-12-02), commit `5086ec67fb0e`. Synced 2026-12-03.

### Upstream changes since `e0a272dcae2b`

What changes for an app moving from 1.0.0-alpha02 (the same on every platform):

- Renamed and moved APIs, after Google's API council review:
  - The catalog contract moved from `a2ui-engine` to `a2ui-model`: `A2uiCoreCatalog` is now
    `androidx.a2ui.model.catalog.A2uiCatalogDefinition`, and `A2uiCoreComponentDefinition` and
    `A2uiCoreComponentDefinitionCollection` are `A2uiComponentDefinition` and
    `A2uiComponentDefinitionCollection` in that package. `A2uiCoreCatalogSerializer` is
    `A2uiCoreCatalogDefinitionSerializer`.
  - One factory for the Compose message processor:
    `androidx.a2ui.compose.runtime.A2uiMessageProcessor(catalogs)`.
    `androidx.a2ui.compose.ui.A2uiMessageProcessor`, `a2uiRuntimeMessageProcessor` and
    `A2uiRuntimeCatalog` are gone. `A2uiCatalog` is an `A2uiCatalogDefinition`, and `A2uiCatalog(...)`
    takes an optional `title` and `description`.
  - `A2uiProperty.dynamicValue` is `dynamicAny`; `nested` and `nestedList` are `nestedObject` and
    `nestedObjectList`.
- `A2uiOpenUrlFunction` opens only http, https, mailto and tel URLs. For any other scheme, a URL
  without a scheme or one with control characters it throws `A2uiRuntimeException`. The basic
  catalog's `openUrl` does not use these rules in alpha03: it only rejects an empty URL.
- The basic catalog's components no longer crash when the data behind a required binding goes away
  while their content is still animating out: they draw nothing instead.
- A new package, `compose-ui-tooling-preview`: `A2uiPreviewParameterProvider` and
  `rememberA2uiPreviewSurface` show A2UI JSON messages in Compose `@Preview`s.
- On Android, the official artifacts from `compose-runtime` up need Android Gradle Plugin 9.3.1
  (9.1.0 before). compileSdk (37.1) and their dependencies are unchanged.

Files:

- `source/a2ui/`: 75 files
  - M `source/a2ui/a2ui-engine/api/current.txt`
  - M `source/a2ui/a2ui-engine/api/restricted_current.txt`
  - D `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalog.kt`
  - R `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogAdapter.kt -> source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogDefinitionAdapter.kt`
  - R `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogSerializer.kt -> source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogDefinitionSerializer.kt`
  - M `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/model/A2uiCoreExecutionContext.kt`
  - M `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/model/A2uiCoreSurfaceModel.kt`
  - M `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/processor/A2uiCoreMessageProcessor.kt`
  - M `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/processor/A2uiCoreSurfaceActor.kt`
  - M `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/schema/A2uiCoreSchemaValidator.kt`
  - R `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogAdapterTest.kt -> source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogDefinitionAdapterTest.kt`
  - R `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogTest.kt -> source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogDefinitionJsonSchemaTest.kt`
  - R `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogSerializerTest.kt -> source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreCatalogDefinitionSerializerTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/model/A2uiCoreDynamicEvaluatorTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/model/A2uiCoreExecutionContextTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/model/A2uiCoreSurfaceGroupModelTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/model/A2uiCoreSurfaceModelTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/processor/A2uiActionHandlerTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/processor/A2uiCoreMessageProcessorTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/processor/A2uiCoreSurfaceActorTest.kt`
  - M `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/schema/A2UiCoreSchemaValidatorTest.kt`
  - M `source/a2ui/a2ui-model/api/current.txt`
  - M `source/a2ui/a2ui-model/api/restricted_current.txt`
  - A `source/a2ui/a2ui-model/src/main/kotlin/androidx/a2ui/model/catalog/A2uiCatalogDefinition.kt`
  - R `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreComponentDefinition.kt -> source/a2ui/a2ui-model/src/main/kotlin/androidx/a2ui/model/catalog/A2uiComponentDefinition.kt`
  - R `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreComponentDefinitionCollection.kt -> source/a2ui/a2ui-model/src/main/kotlin/androidx/a2ui/model/catalog/A2uiComponentDefinitionCollection.kt`
  - R `source/a2ui/a2ui-engine/src/main/kotlin/androidx/a2ui/engine/catalog/A2uiCoreComponentDefinitionSerializer.kt -> source/a2ui/a2ui-model/src/main/kotlin/androidx/a2ui/model/catalog/A2uiComponentDefinitionSerializer.kt`
  - M `source/a2ui/a2ui-model/src/main/kotlin/androidx/a2ui/model/catalog/functions/A2uiOpenUrlFunction.kt`
  - A `source/a2ui/a2ui-model/src/test/kotlin/androidx/a2ui/model/catalog/A2uiCatalogDefinitionTest.kt`
  - R `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreComponentDefinitionCollectionTest.kt -> source/a2ui/a2ui-model/src/test/kotlin/androidx/a2ui/model/catalog/A2uiComponentDefinitionCollectionTest.kt`
  - R `source/a2ui/a2ui-engine/src/test/kotlin/androidx/a2ui/engine/catalog/A2uiCoreComponentDefinitionTest.kt -> source/a2ui/a2ui-model/src/test/kotlin/androidx/a2ui/model/catalog/A2uiComponentDefinitionTest.kt`
  - M `source/a2ui/a2ui-model/src/test/kotlin/androidx/a2ui/model/catalog/functions/A2uiOpenUrlFunctionTest.kt`
  - M `source/a2ui/compose/compose-runtime/api/current.txt`
  - M `source/a2ui/compose/compose-runtime/api/restricted_current.txt`
  - M `source/a2ui/compose/compose-runtime/build.gradle`
  - A `source/a2ui/compose/compose-runtime/samples/build.gradle`
  - A `source/a2ui/compose/compose-runtime/samples/src/main/kotlin/androidx/a2ui/compose/runtime/samples/A2uiComponentReferenceSamples.kt`
  - A `source/a2ui/compose/compose-runtime/samples/src/main/kotlin/androidx/a2ui/compose/runtime/samples/A2uiComponentScopeSamples.kt`
  - A `source/a2ui/compose/compose-runtime/samples/src/main/kotlin/androidx/a2ui/compose/runtime/samples/A2uiMessageProcessorSamples.kt`
  - A `source/a2ui/compose/compose-runtime/samples/src/main/kotlin/androidx/a2ui/compose/runtime/samples/A2uiPropertySamples.kt`
  - M `source/a2ui/compose/compose-runtime/src/androidTest/kotlin/androidx/a2ui/compose/runtime/A2uiComponentScopeImplTest.kt`
  - M `source/a2ui/compose/compose-runtime/src/androidTest/kotlin/androidx/a2ui/compose/runtime/A2uiComponentStateObservationTest.kt`
  - M `source/a2ui/compose/compose-runtime/src/main/kotlin/androidx/a2ui/compose/runtime/A2uiComponentReference.kt`
  - M `source/a2ui/compose/compose-runtime/src/main/kotlin/androidx/a2ui/compose/runtime/A2uiComponentScope.kt`
  - A `source/a2ui/compose/compose-runtime/src/main/kotlin/androidx/a2ui/compose/runtime/A2uiMessageProcessor.kt`
  - M `source/a2ui/compose/compose-runtime/src/main/kotlin/androidx/a2ui/compose/runtime/A2uiProperty.kt`
  - D `source/a2ui/compose/compose-runtime/src/main/kotlin/androidx/a2ui/compose/runtime/A2uiRuntimeCatalog.kt`
  - D `source/a2ui/compose/compose-runtime/src/main/kotlin/androidx/a2ui/compose/runtime/A2uiRuntimeMessageProcessor.kt`
  - M `source/a2ui/compose/compose-runtime/src/test/kotlin/androidx/a2ui/compose/runtime/A2uiComponentModelTest.kt`
  - M `source/a2ui/compose/compose-runtime/src/test/kotlin/androidx/a2ui/compose/runtime/A2uiComponentPropertiesTest.kt`
  - M `source/a2ui/compose/compose-runtime/src/test/kotlin/androidx/a2ui/compose/runtime/A2uiComponentStateTest.kt`
  - R `source/a2ui/compose/compose-runtime/src/test/kotlin/androidx/a2ui/compose/runtime/A2uiRuntimeMessageProcessorTest.kt -> source/a2ui/compose/compose-runtime/src/test/kotlin/androidx/a2ui/compose/runtime/A2uiMessageProcessorTest.kt`
  - M `source/a2ui/compose/compose-runtime/src/test/kotlin/androidx/a2ui/compose/runtime/A2uiPropertyTest.kt`
  - M `source/a2ui/compose/compose-ui-testing/api/restricted_current.txt`
  - M `source/a2ui/compose/compose-ui-testing/samples/build.gradle`
  - M `source/a2ui/compose/compose-ui-testing/src/androidTest/kotlin/androidx/a2ui/compose/ui/testing/A2uiTestSurfaceTest.kt`
  - M `source/a2ui/compose/compose-ui-testing/src/main/kotlin/androidx/a2ui/compose/ui/testing/A2uiTestControllerImpl.kt`
  - A `source/a2ui/compose/compose-ui-tooling-preview/api/current.txt`
  - A `source/a2ui/compose/compose-ui-tooling-preview/api/res-current.txt`
  - A `source/a2ui/compose/compose-ui-tooling-preview/api/restricted_current.txt`
  - A `source/a2ui/compose/compose-ui-tooling-preview/build.gradle`
  - A `source/a2ui/compose/compose-ui-tooling-preview/src/androidTest/AndroidManifest.xml`
  - A `source/a2ui/compose/compose-ui-tooling-preview/src/androidTest/kotlin/androidx/a2ui/compose/ui/tooling/preview/A2uiPreviewTest.kt`
  - A `source/a2ui/compose/compose-ui-tooling-preview/src/main/kotlin/androidx/a2ui/compose/ui/tooling/preview/A2uiPreview.kt`
  - M `source/a2ui/compose/compose-ui/api/current.txt`
  - M `source/a2ui/compose/compose-ui/api/restricted_current.txt`
  - M `source/a2ui/compose/compose-ui/src/androidTest/kotlin/androidx/a2ui/compose/ui/A2uiCatalogReadinessTest.kt`
  - M `source/a2ui/compose/compose-ui/src/androidTest/kotlin/androidx/a2ui/compose/ui/A2uiComponentTest.kt`
  - A `source/a2ui/compose/compose-ui/src/androidTest/kotlin/androidx/a2ui/compose/ui/catalog/A2uiBasicCatalogV1ExitingContentUiTest.kt`
  - M `source/a2ui/compose/compose-ui/src/main/kotlin/androidx/a2ui/compose/ui/A2uiCatalog.kt`
  - M `source/a2ui/compose/compose-ui/src/main/kotlin/androidx/a2ui/compose/ui/A2uiComponent.kt`
  - D `source/a2ui/compose/compose-ui/src/main/kotlin/androidx/a2ui/compose/ui/A2uiMessageProcessor.kt`
  - M `source/a2ui/compose/compose-ui/src/main/kotlin/androidx/a2ui/compose/ui/catalog/A2uiBasicCatalogV1.kt`
  - M `source/a2ui/compose/compose-ui/src/test/kotlin/androidx/a2ui/compose/ui/A2uiCatalogTest.kt`
  - D `source/a2ui/compose/compose-ui/src/test/kotlin/androidx/a2ui/compose/ui/A2uiMessageProcessorTest.kt`
- `source/material3-a2ui/`: 6 files
  - M `source/material3-a2ui/api/restricted_current.txt`
  - M `source/material3-a2ui/samples/build.gradle`
  - M `source/material3-a2ui/samples/src/main/kotlin/androidx/compose/material3/a2ui/samples/A2uiSurfaceSamples.kt`
  - M `source/material3-a2ui/src/androidTest/kotlin/androidx/compose/material3/a2ui/A2uiSurfaceTest.kt`
  - M `source/material3-a2ui/src/androidTest/kotlin/androidx/compose/material3/a2ui/catalog/MaterialA2uiBasicCatalogV1ColumnTest.kt`
  - M `source/material3-a2ui/src/main/kotlin/androidx/compose/material3/a2ui/A2uiSurface.kt`

### Port changes

- Name the project as Google does: Agent-to-UI renderer for Jetpack Compose (A2UI)
- README: list every package in the dependency example, each with what it is for
- Use the released artifacts from Maven Central in the README and sample (#2)
- Split CI into parallel jobs and skip the builds for docs-only changes (#3)
- Pick an iOS simulator the selected Xcode can build for, and make the iOS UI test diagnosable (#5)
- Open an issue for each new upstream or Compose Multiplatform release (#4)
- docs: a figure of how the upstream sources are split (#6)
- Skip the builds for images in docs/ and screenshots, not only PNG (#7)
- Clarify supported A2UI protocol versions (#9)
- ci: run desktop and Android host tests on Linux (#10)
- Read Compose release metadata from the Apache Maven Central endpoint (#11)
- Read Compose releases from GitHub and retry busy servers in the release watch (#12)
- Upgrade Gradle wrappers to 9.9.2 (#13)
- Wait for the iOS sample app to draw (#14)
- tests/integration and the sample app use the alpha03 APIs; tests/integration builds with Android
  Gradle Plugin 9.3.1, which the official artifacts now require (#16).
- New package `ai.littlepress.a2ui:compose-ui-tooling-preview` for desktop and iOS, built like the
  others: upstream's file compiles unchanged against Compose Multiplatform's common
  `PreviewParameterProvider` (`ui-tooling-preview` 1.12.2), so it needs what `compose-ui` needs
  (Kotlin 2.3, Compose Multiplatform 1.12). On Android it resolves to Google's
  `androidx.a2ui.compose:compose-ui-tooling-preview` (#16).
- The default URL opener on desktop and iOS opens only what A2UI allows (#16). An agent can ask the app to
  open a URL (`openUrl`). The basic catalog hands the URL to the app's `Functions.openUrl`, or, with
  `A2uiBasicCatalogV1.Functions(context)`, to the default opener. On Android the default opener
  hands it to the system as a link from an untrusted source, which only apps that accept such links
  (browsers, mail, phone) can open: a `file:` URL, `javascript:` or a URL without a scheme fails.
  Our default opener on desktop and iOS had no such filter: the URL went straight to the default
  browser (desktop) or to `UIApplication` (iOS), so on desktop an agent could have a local `file:`
  URL opened, for example. Now:
  - If your app uses the default opener (`Context()`), it opens only http, https, mailto and tel URLs
    (in any letter case) without control characters, the rules of upstream's `A2uiOpenUrlFunction`.
    Any other URL fails with `ActivityNotFoundException`, as an intent no app handles does on
    Android, and nothing is opened.
  - If your app has its own `Functions.openUrl`, nothing changes: as on Android, it gets every URL
    that is not empty, unchanged, and decides what to open.
  - Before the default opener opens a URL, the characters that `java.net.URI` (desktop) and NSURL
    before iOS 17 reject in its path, query or fragment are percent-encoded (UTF-8), as browsers
    do: spaces of every kind (a non-breaking space too), `"<>\^`{|}`, `[` and `]` outside an IPv6
    host, a `%` that does not start an escape, and every `#` after the first; on iOS also other
    non-ASCII characters. So `https://example.com/a b` or `tel:+1 555 0123` opens instead of
    failing. The host is never changed: a non-ASCII host (`straße.example`) or one with `_` is
    passed on as it is, and the system that opens the URL resolves it (desktop hands
    `java.net.URI`'s string to the OS; NSURL from iOS 17 writes such a host in ASCII by IDNA2008).
    A URL that needs none of this is opened exactly as given.
  - A URL the platform still cannot open fails with `ActivityNotFoundException` too, like a URL A2UI
    does not allow: on both, a host with a space or a port that is not a number; on desktop also
    an empty host (`https://`, `https:///path`), nothing after the scheme (`mailto:`) or a malformed
    IPv6 host.
- material3-a2ui on desktop and iOS is built with Compose Multiplatform 1.13.0, the stable release,
  instead of 1.13.0-beta01 (#15, #16); on Android it still resolves to Google's material3-a2ui. It
  still needs Kotlin 2.4. The sample app uses it too.
- Dependencies, otherwise unchanged: the six packages of `target/a2ui-kmp` keep Kotlin 2.3.21,
  Compose runtime 1.12.1 and Compose Multiplatform 1.12.2; material3-a2ui keeps Kotlin 2.4.0. On
  Android every package resolves to Google's 1.0.0-alpha03 artifact, whose dependencies are those of
  alpha02 (#16).

### How each upstream file is built

| Package | Kotlin files | As-is | Generated overlay | Hand-made overlay | Not built yet | Built for KMP |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| a2ui-model | 70 | 20 | 50 | 0 | 0 | 70/70 (100.0%) |
| a2ui-engine | 16 | 11 | 5 | 0 | 0 | 16/16 (100.0%) |
| compose-runtime | 13 | 8 | 5 | 0 | 0 | 13/13 (100.0%) |
| compose-ui | 5 | 2 | 3 | 0 | 0 | 5/5 (100.0%) |
| compose-ui-testing | 4 | 3 | 1 | 0 | 0 | 4/4 (100.0%) |
| compose-ui-tooling-preview | 1 | 1 | 0 | 0 | 0 | 1/1 (100.0%) |
| material3-a2ui | 83 | 78 | 4 | 1 | 0 | 83/83 (100.0%) |
| **Total** | **192** | **123** | **68** | **1** | **0** | **192/192 (100.0%)** |

Generated overlays by rule (a file can have several):

- `class-java-simple-name`: 1
- `compose-imports`: 4
- `jvm-default-imports`: 8
- `kotlin-jvm-imports`: 50
- `locale-constants`: 5
- `platform-imports`: 20
- `platform-locale`: 1

Our adapter code (`a2ui-compat`, in `target/a2ui-kmp`), which the overlays import, maintained by us (and data our
scripts generate or record, not edited by hand):

- commonMain: 28 files, 2288 lines (+ 4 data files, 2272 lines)
- desktopMain: 13 files, 287 lines
- iosMain: 14 files, 669 lines
- total: 55 files, 3244 lines (+ 4 data files, 2272 lines)

In the modules, besides overlays:

- material3-a2ui: 1 files, 27 lines of ours; 1 files, 989 lines generated from upstream resources

### Verified

- Upstream unit tests on desktop (JDK 21), unchanged: a2ui-model 531, a2ui-engine 240,
  compose-runtime 258, compose-ui 384, all passing.
- Compiles for iosArm64 and iosSimulatorArm64. The upstream tests are JVM-only and do not run on iOS.
- Upstream's instrumented tests run unchanged on desktop with Compose Multiplatform's
  `runComposeUiTest` (`tests/android-test-stand-ins`): 529 of material3-a2ui's (with Compose
  Multiplatform 1.13.0), all 57 of compose-ui-testing's and all 13 of compose-ui-tooling-preview's
  pass, as do material3-a2ui's 36 and compose-ui-testing's 6 unit tests. As in alpha02, four
  material3-a2ui tests that press Android's back key are skipped, and four that use
  `StateRestorationTester` are excluded by name.
- `a2ui-compat` tests on desktop (22) and the iOS simulator (20): which URLs `Context` opens (http,
  https, mailto and tel in any case; not `file:`, `javascript:`, other schemes, URLs without a
  scheme or with control characters); the encoding of URLs (brackets in path, query and fragment,
  IPv6 hosts, non-breaking and ideographic spaces, Unicode controls, stray `%` and `#`, URLs already
  encoded or valid left byte for byte); that 25 tricky URLs A2UI allows all become a
  `java.net.URI` on desktop and an NSURL on iOS; hosts with `ß`, other non-ASCII letters or `_`
  passed on unchanged (desktop) and as IDNA2008 (NSURL); that URLs the platform cannot
  represent fail with `ActivityNotFoundException`; and the fair lock.
- `tests/integration`, from the published artifacts only, both runs (`minimum`: the six packages of
  `target/a2ui-kmp` with Kotlin 2.3.21; `all`: every package with Kotlin 2.4.0), on desktop, Android
  local JVM, iOS simulator and an Android 15 emulator (API 35, official artifacts): all of alpha02's
  checks (formatting, plural messages, JSON parsing, identifier characters, resource locales,
  catalog schemas), and new:
  - compose-ui-tooling-preview resolves on every platform and its `A2uiPreviewParameterProvider`
    names the surfaces it is given.
  - `A2uiOpenUrlFunction`'s alpha03 rules, in both runs: ten URLs give the same result everywhere.
  - The basic catalog's `openUrl`, against the official artifacts on the emulator: with the app's own
    `Functions.openUrl`, ten URLs (http, https, an upper-case `HTTPS:` scheme, mailto, tel, `file:`,
    `javascript:`, no scheme, a line break, empty) reach it exactly as on Android; with the default
    opener, `file:`, `javascript:` and a URL without a scheme fail on every platform.
- The sample app builds and runs on desktop (its UI test) and on the iOS simulator (iPhone 18 Pro,
  iOS 27.0, Xcode 27.2; its UI test presses Book on the Form tab), with Compose Multiplatform 1.13.0.
- Known differences from Android, each pinned to its exact result in the tests:
  - The default URL opener: on Android, what it opens depends on the apps installed, and a `file:`
    URL fails with `FileUriExposedException`. On desktop and iOS it opens http, https, mailto and tel
    URLs only, and any other URL, `file:` included, fails with `ActivityNotFoundException`.
  - Desktop uses the JDK's date formatter: `S`, five-letter `E`/`L`/`M`, `ZZZZ`/`ZZZZZ` differ, and
    `b`, `B` and `c` throw.
  - iOS names UTC "Greenwich Mean Time" for `zzzz`; Android says "Coordinated Universal Time".
  - Number separators: desktop for pa-PK and az-IR, iOS for sd-PK and uz-Latn-AF; and the yen sign
    in ja-JP on iOS ("¥" for Android's "￥").
  - On iOS, JSON written from upstream HashMaps (catalog schemas, data model) has the same content
    as on Android with keys in another order (Kotlin/Native HashMaps keep insertion order).
  - Date patterns were compared in UTC and at one instant; other time zones were not.
- Reference device: Android 15 emulator (API 35) with ICU 75.1, CLDR 45, Unicode 15.1.
- Android apps using the official 1.0.0-alpha03 artifacts need compileSdk 37.1 and, from
  `compose-runtime` up, Android Gradle Plugin 9.3.1.

## 1.0.0-alpha02

Upstream: androidx.a2ui 1.0.0-alpha02 (2026-10-21), commit `e0a272dcae2b`. Synced 2026-10-29.

### Upstream changes

- Initial sync of `source/a2ui/` and `source/material3-a2ui/`.

### Port changes

- First build of every upstream module for desktop JVM, iosArm64 and iosSimulatorArm64:
  `a2ui-model`, `a2ui-engine`, `compose-runtime`, `compose-ui`, `compose-ui-testing` and
  `material3-a2ui`.
- Requirements (README "Requirements"): `a2ui-model`, `a2ui-engine`, `compose-runtime`, `compose-ui`
  and `compose-ui-testing` are built with Kotlin 2.3, Compose runtime 1.12.1 and Compose
  Multiplatform 1.12.2, a verified baseline: they compile and pass upstream's tests with these, and
  earlier versions were not tried (upstream builds with Kotlin 2.2 and Compose 1.13.0-alpha03). `material3-a2ui` needs Compose Multiplatform
  1.13.0-beta01 and so Kotlin 2.4, and is built separately (`target/material3-a2ui-kmp`).
- compose-ui uses JetBrains Compose Multiplatform for Compose UI on desktop and iOS.
  Its pluralize formatting (ICU MessageFormat on Android) uses our MessageFormat with CLDR 45
  plural rules; on iOS, numbers use CLDR's default numbering system, as ICU does.
- material3-a2ui uses JetBrains Compose Multiplatform's material3 1.13.0-beta01 (Google's material3
  1.5.0-beta01 on Android; upstream builds with 1.5.0-alpha28). Its `DatePickerDialog` is
  experimental in that build for desktop and iOS, so the module opts in to `ExperimentalMaterial3Api`.
- material3-a2ui's string resources (11 strings in 85 locales) are generated from upstream's
  `res/values*/strings.xml`. The locale is chosen as Android chooses resource directories: a port of
  AOSP's resource locale matching with its likely-script, region-parent and representative-locale
  tables (`scripts/generate-android-locale-data.py`, Android 15).
- `java.text.DateFormat` and `java.util.Calendar` for DateTimeInput: the MEDIUM date and SHORT time
  patterns of every locale are Android 15's, recorded on an emulator
  (`scripts/record-android-date-patterns.py`); `android.text.format.DateFormat.is24HourFormat` uses
  the user's setting on iOS and the default locale on desktop.
- One hand-made overlay: `ShimmerIndicator.kt`. Android changes a shader's local matrix each frame;
  Skia shaders cannot change, so it draws a gradient made for the frame.
  `scripts/generate-overlays.py` records the upstream file's hash and fails when it changes.
- `A2uiBasicCatalogV1.Functions(context)`: on desktop and iOS the Context is ours and opens URLs
  with the platform; on Android it is android.content.Context, so common code cannot call it there.
- Android variants forward to Google's artifacts. `a2ui-compat` supplies `Locale`
  for common code.

### How each upstream file is built
| Package | Kotlin files | As-is | Generated overlay | Hand-made overlay | Not built yet | Built for KMP |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| a2ui-model | 66 | 19 | 47 | 0 | 0 | 66/66 (100.0%) |
| a2ui-engine | 20 | 12 | 8 | 0 | 0 | 20/20 (100.0%) |
| compose-runtime | 14 | 9 | 5 | 0 | 0 | 14/14 (100.0%) |
| compose-ui | 6 | 3 | 3 | 0 | 0 | 6/6 (100.0%) |
| compose-ui-testing | 4 | 3 | 1 | 0 | 0 | 4/4 (100.0%) |
| material3-a2ui | 83 | 78 | 4 | 1 | 0 | 83/83 (100.0%) |
| **Total** | **193** | **124** | **68** | **1** | **0** | **193/193 (100.0%)** |

Generated overlays by rule (a file can have several):

- `class-java-simple-name`: 1
- `compose-imports`: 4
- `jvm-default-imports`: 8
- `kotlin-jvm-imports`: 50
- `locale-constants`: 5
- `platform-imports`: 20
- `platform-locale`: 1

Our adapter code (`a2ui-compat`, in `target/a2ui-kmp`), which the overlays import, maintained by us (and data our
scripts generate or record, not edited by hand):

- commonMain: 27 files, 2192 lines (+ 4 data files, 2272 lines)
- desktopMain: 13 files, 245 lines
- iosMain: 14 files, 658 lines
- total: 54 files, 3095 lines (+ 4 data files, 2272 lines)

In the modules, besides overlays:

- material3-a2ui: 1 files, 27 lines of ours; 1 files, 989 lines generated from upstream resources

### Verified

- Upstream unit tests on desktop (JDK 21), unchanged: a2ui-model 499, a2ui-engine 266,
  compose-runtime 258, compose-ui 381, all passing. compose-runtime's two Robolectric classes run under plain JUnit.
- Compiles for iosArm64 and iosSimulatorArm64. The upstream tests are JVM-only and do not run on iOS.
- `tests/integration`, which uses only the published artifacts, on desktop, Android local JVM, iOS
  simulator (iOS 27.1) and an Android 15 emulator (API 35, official artifacts):
  - `Locale` passes through the API in both directions from common code.
  - Number, currency and date formatting, with Android's results as the reference: 260 date pattern
    cases (52 letters, widths 1 to 5), quoting, invalid patterns, JPY and KWD.
  - 30 JSON messages, valid and malformed, including a leading byte order mark, must give Android's
    result exactly, error messages included.
  - On the Android emulator, our Unicode identifier classification (used by `formatString`) equals
    Android's `Character` for all 65,536 UTF-16 chars; desktop and iOS use that table.
  - The engine creates, updates and deletes a surface.
  - Plural messages: 836 cases (20 locales, numbers beyond Long, quoting, `=N`, offset, number
    styles, `selectordinal`, invalid patterns) must give android.icu.text.MessageFormat's result.
  - Numbers in 50 locales and dates in 19 locales (calendar, digits, AM/PM) must give Android's
    java.text results; desktop and iOS use digit and AM/PM tables recorded from Android.
  - compose-ui: a custom component's catalog gives Android's JSON schema exactly, and its message
    processor creates a surface from parsed JSON messages.
- Upstream's instrumented tests run unchanged on desktop with Compose Multiplatform's
  `runComposeUiTest` (`tests/android-test-stand-ins` gives the Android test runner and annotations
  the same names): 527 of material3-a2ui's and all 57 of compose-ui-testing's pass, as do their 36
  and 6 unit tests. Four material3-a2ui tests that press Android's back key are skipped; four that
  use `StateRestorationTester`, which Compose Multiplatform does not implement on desktop, are
  excluded by name.
- `tests/integration` also checks material3-a2ui from the published artifacts on every platform:
  - The resource directory chosen for 174 locales (every resource locale, English, Spanish and
    Portuguese regions, Chinese and Serbian scripts, legacy codes, locales without a directory,
    Unicode extensions and private use) equals what Android chooses on the emulator.
  - MEDIUM dates and SHORT times in 29 locales (4 with extensions or private use), and 11 `Calendar` cases (lenient fields, `clear`,
    dates before 1970 and 1582), against Android's results. On the emulator, compat formats all 853 available
    locales as Android does.
  - `materialA2uiBasicCatalogV1(...)` gives the official catalog's JSON schema.
- `a2ui-compat` tests on desktop and iOS simulator: the lock upstream creates with fair = true serves
  waiting threads in arrival order.
- Known differences from Android, each pinned to its exact result in the tests:
  - Desktop uses the JDK's date formatter: `S`, five-letter `E`/`L`/`M`, `ZZZZ`/`ZZZZZ` differ, and
    `b`, `B` and `c` throw.
  - iOS names UTC "Greenwich Mean Time" for `zzzz`; Android says "Coordinated Universal Time".
  - Number separators: desktop for pa-PK and az-IR, iOS for sd-PK and uz-Latn-AF; and the yen sign
    in ja-JP on iOS ("¥" for Android's "￥").
  - On iOS, JSON written from upstream HashMaps (catalog schemas, data model) has the same content
    as on Android with keys in another order (Kotlin/Native HashMaps keep insertion order).
  - Date patterns were compared in UTC and at one instant; other time zones were not.
- Reference device: Android 15 emulator (API 35) with ICU 75.1, CLDR 45, Unicode 15.1.
- Android apps using the official 1.0.0-alpha02 artifacts need compileSdk 37.1.
