#!/usr/bin/env bash
# Builds target/a2ui-kmp (six packages) and then target/material3-a2ui-kmp (material3-a2ui, built
# against the first six as published), runs upstream's tests on desktop and ours on the iOS
# simulator, and publishes both to build/repo. Checks that the published artifacts require what
# README's "Requirements" table says. Then runs tests/integration against the published artifacts
# twice, "minimum" (the six packages with the Kotlin they require) and "all" (every package), on
# desktop, Android host, iOS simulator, and on an Android device or emulator if one is connected
# (adb). Finally builds and checks the samples against the same artifacts on desktop, the iOS
# simulator and, if one is connected, the Android device (scripts/verify-samples.sh), and puts the
# three screenshots of the Form tab side by side in samples/build/smoke.png.
#
# With no arguments it runs every phase in order. CI runs platform-split phases across Linux
# (desktop and Android host) and macOS (publish and iOS simulator), reusing the build/repo
# the publish phase produced:
#   scripts/verify.sh [publish] [requirements] [upstream-tests|upstream-tests-jvm|upstream-tests-ios]
#                     [integration|integration-jvm|integration-ios] [samples|samples-jvm|samples-ios|samples-android]
# Each phase prints how long it took.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
repo="$root/build/repo"

# The version being built (gradle/libs.versions.toml). Every build here runs with the repository's
# one Gradle wrapper (./gradlew -p <build>).
version="$(sed -n 's/^a2uiKmp = "\(.*\)"$/\1/p' "$root/gradle/libs.versions.toml")"
[ -n "$version" ] || { echo "a2uiKmp missing from gradle/libs.versions.toml" >&2; exit 1; }
gradlew="$root/gradlew"
echo "Verifying a2ui-kmp $version"

phases=("$@")
[ ${#phases[@]} -gt 0 ] || phases=(publish requirements upstream-tests integration samples)
for phase in "${phases[@]}"; do
    case "$phase" in
        publish|requirements|upstream-tests|upstream-tests-jvm|upstream-tests-ios|integration|integration-jvm|integration-ios|samples|samples-jvm|samples-ios|samples-android) ;;
        *) echo "Unknown phase: $phase (publish, requirements, upstream-tests[-jvm|-ios], integration[-jvm|-ios], samples[-jvm|-ios|-android])" >&2; exit 1 ;;
    esac
done

builds=(a2ui-kmp material3-a2ui-kmp)

publish() {
    python3 "$root/scripts/generate-overlays.py"
    rm -rf "$repo"
    # material3-a2ui-kmp builds against the other packages as published, so a2ui-kmp goes first.
    for build in "${builds[@]}"; do
        "$gradlew" --quiet -p "$root/target/$build" publishAllPublicationsToLocalRepository
    done
}

requirements() {
    python3 "$root/scripts/check-requirements.py"
}

run_upstream_tests() {
    for build in "${builds[@]}"; do
        "$gradlew" --quiet -p "$root/target/$build" "$@"
    done
}

upstream-tests() { run_upstream_tests desktopTest iosSimulatorArm64Test; }
upstream-tests-jvm() { run_upstream_tests desktopTest; }
upstream-tests-ios() { run_upstream_tests iosSimulatorArm64Test; }

run_integration() {
    # tests/integration has an Android target: use ANDROID_HOME, ANDROID_SDK_ROOT, or the default macOS SDK location.
    export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}"
    [ -d "$ANDROID_HOME" ] || { echo "Android SDK not found: set ANDROID_HOME" >&2; exit 1; }
    local tasks=("$@")
    for run in minimum all; do
        echo "Integration run: $run (${tasks[*]})"
        "$gradlew" --quiet -p "$root/tests/integration" --refresh-dependencies -Pa2uiIntegration="$run" "${tasks[@]}"
    done
}

integration() {
    local tasks=(desktopTest testAndroidHostTest iosSimulatorArm64Test)
    if adb get-state >/dev/null 2>&1; then
        tasks+=(connectedAndroidDeviceTest)
    else
        echo "No Android device connected: skipping the device tests."
    fi
    run_integration "${tasks[@]}"
}

integration-jvm() { run_integration desktopTest testAndroidHostTest; }
integration-ios() { run_integration iosSimulatorArm64Test; }

samples() {
    "$root/scripts/verify-samples.sh" "$repo"
}

samples-jvm() {
    "$root/scripts/verify-samples.sh" --platform desktop "$repo"
}

samples-ios() {
    "$root/scripts/verify-samples.sh" --platform ios "$repo"
}

samples-android() {
    "$root/scripts/verify-samples.sh" --platform android "$repo"
}

timings=()
for phase in "${phases[@]}"; do
    [ "$phase" = publish ] || [ -d "$repo" ] || { echo "$repo is missing: run the publish phase first" >&2; exit 1; }
    echo "==> $phase"
    started=$SECONDS
    "$phase"
    took="$(( (SECONDS - started) / 60 ))m $(( (SECONDS - started) % 60 ))s"
    echo "==> $phase passed in $took"
    timings+=("| $phase | $took |")
done

echo "All phases passed for $version: ${phases[*]}"
if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
    { echo "| Phase | Time |"; echo "| --- | --- |"; printf '%s\n' "${timings[@]}"; } >> "$GITHUB_STEP_SUMMARY"
fi
