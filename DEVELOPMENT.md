# Development

## Repository layout

```
source/                         the AndroidX source snapshot
  UPSTREAM                      the AndroidX commit they come from
  a2ui/                         a2ui-model, a2ui-engine, compose/compose-runtime, compose-ui, compose-ui-testing,
                                compose-ui-tooling-preview
  material3-a2ui/
target/                         the Kotlin Multiplatform builds, and all our code
  a2ui-kmp/                     the build of source/a2ui, in the same layout
    a2ui-model/  a2ui-engine/  compose/compose-runtime/  compose/compose-ui/  compose/compose-ui-testing/
    compose/compose-ui-tooling-preview/
    a2ui-compat/                our equivalents of the JDK and Android APIs the sources use
  material3-a2ui-kmp/           the build of source/material3-a2ui, which needs newer Kotlin and
                                Compose; it uses the other packages as a2ui-kmp publishes them
  build-logic/                  the build logic of both builds, an included build (the a2ui.publish
                                plugin and the module helpers); each build applies its own Kotlin
gradle/libs.versions.toml       every version both builds and tests/integration use
tests/integration/              a separate build that uses only the published artifacts, like an app
tests/android-test-stand-ins/   Android test APIs, so upstream's instrumented tests run on desktop
samples/                        an Android, desktop and iOS app that uses the published artifacts
scripts/                        sync, overlay generation, checks, verification
```

In each module of `target/`:

```
overlay-generated/   copies of upstream files with a mechanical change, written by scripts/generate-overlays.py
overlay-manual/      hand-made replacements of upstream files; overlay-manual.json records which
src/                 additional platform code
```

The repository root is a composite build (`settings.gradle.kts`) of `target/build-logic`, both
builds and `samples`: open it in the IDE to work on all of them, each with its own Kotlin version.
There the sample app uses the packages built from source, so you can debug into them (on desktop
and iOS; its Android app builds only on its own, since the source builds have no Android target).
`tests/integration` is not part of it and is opened on its own: it exists to test what users
receive, the published artifacts (see its `settings.gradle.kts`).

## How the sources are built

![The upstream files of A2UI Jetpack Compose split into those used as they are, those rewritten by scripts and one hand-made replacement, all compiled into commonMain; the rewritten files import a2ui-compat, which is maintained separately.](docs/source-layering.svg)

The counts in the figure are those of 1.0.0-alpha02; the changelog has them for each release.

Most upstream files compile as they are. A file that uses an API missing outside Android, such as
`java.text.SimpleDateFormat` or `android.util.JsonReader`, gets a generated overlay that imports our
equivalent from `a2ui-compat` instead. The rewrite rules are fixed and listed in
`scripts/generate-overlays.py`; each module's `overlay-generated.json` records which rules changed
which file, and the hash of the upstream file. material3-a2ui's string resources are generated from
upstream's `res/` into `target/material3-a2ui-kmp/resources-generated`, and chosen per locale the
way Android chooses resource directories. The changelog counts, for each package, the files used
as they are, through generated overlays, and through hand-made overlays.

The reference for behaviour is the official artifacts on Android. `tests/integration` runs on desktop,
the iOS simulator and an Android device, and compares each platform with results recorded on the
device; every known difference is pinned to its exact result there and listed in the changelog.

## Building and verifying

Every build in the repository runs with its one Gradle wrapper, `./gradlew -p <build>` (the sample
app has its own, as a separate project):

```sh
./gradlew -p target/a2ui-kmp publishAllPublicationsToLocalRepository
./gradlew -p target/material3-a2ui-kmp publishAllPublicationsToLocalRepository   # needs the first
scripts/verify.sh                                                                  # everything below
```

It publishes `target/a2ui-kmp` and then `target/material3-a2ui-kmp` to `build/repo`, checks that the
artifacts require what README's "Requirements" table says (`scripts/check-requirements.py`), runs
upstream's tests on desktop and ours on the iOS simulator, runs `tests/integration` twice
(`minimum`: the six packages with the Kotlin they require; `all`: every package) on desktop, the
Android host, the iOS simulator and, if one is connected, an Android device or emulator, and builds
and starts the sample app on desktop, the iOS simulator and that Android device
(`scripts/verify-samples.sh`). Each phase also runs on its own, after `publish`:
`scripts/verify.sh integration`, for example.

The sample's UI test on each platform presses Book on the Form tab and saves a screenshot to
`samples/build/` (`desktop-form.png`, `ios-form.png`, `android-form.png`). With all three,
`scripts/smoke-image.java` puts them side by side in `samples/build/smoke.png`, the picture at the
top of each release's notes. `scripts/verify-samples.sh central` makes it from the packages on
Maven Central instead; `java scripts/smoke-image.java <output.png> <screenshot.png>...` runs it on
any screenshots.

To use a local build from another project, add `maven { url = uri("<a2ui-kmp>/build/repo") }`
to its repositories, before the others. The sample app takes it as `-Pa2uiRepo=<repository>`.

## Updating to a new upstream version

```sh
scripts/sync-upstream.py <androidx commit> --release "androidx.a2ui <version> (<date>)" --version <version>
scripts/verify.sh
```

The sync script replaces `source/a2ui/` and `source/material3-a2ui/`, regenerates the overlays, sets
the versions in `gradle/libs.versions.toml` (`a2uiKmp`, `a2uiUpstream`) and in the sample app's version
catalog, and starts
a changelog entry.

Every night `.github/workflows/release-watch.yml` opens an issue for each release to follow
(`scripts/check-new-releases.py`): a newer `androidx.a2ui` or `material3-a2ui` on Google's Maven
repository, with the commands above, or the stable Compose Multiplatform release that
`material3-a2ui` moves to from its pre-release (read from JetBrains' GitHub releases, since Maven
Central sometimes refuses GitHub-hosted runners). Each request to a busy or unreachable server is
tried again three times, over about two minutes, before the run fails. Each release gets one issue.
GitHub turns off scheduled workflows after 60 days without a commit to the repository; turn it back
on from the Actions tab.

## CI and releases

CI (`.github/workflows/ci.yml`) runs on every push to `main` and on pull requests. The quick
checks verify the upstream copy, generated overlays and changelog. The publish job builds both
packages into `build/repo` and checks their requirements. The iOS upstream, integration and sample
checks run in parallel on macOS using those artifacts. Two Linux jobs run alongside them. One runs
the desktop and Android host checks, and the other runs the Android emulator tests, the sample's
among them. The integration checks run in both the minimum and all package configurations. The
sample's screenshots of the Form tab are uploaded from every run as `form-screenshot-ios`,
`form-screenshot-desktop` and `form-screenshot-android`.

Changes to Markdown or documentation images only run the quick checks, unless they change the
README requirements table. Each Gradle build publishes a Build Scan linked from the job summary.

To release, set `a2uiKmp` in `gradle/libs.versions.toml`, finish its `CHANGELOG.md`
entry, and push tag `v<version>`. `.github/workflows/release.yml` checks that the tag, the version
and the changelog entry agree, runs CI on the tagged commit, and only then uploads the signed
artifacts to Maven Central, from `target/a2ui-kmp` and then from `target/material3-a2ui-kmp`, and creates a
draft GitHub release with the changelog entry as notes. Above them is `smoke.png`, attached to the
release: that CI run's three Form screenshots side by side (if one is missing, the release stops
before uploading anything). The image shows once the draft is published. A maintainer then
releases both uploads in the [Central Portal](https://central.sonatype.com/publishing/deployments) and publishes the draft.
