#!/usr/bin/env bash
# Builds and checks the sample app in samples/ the way a customer's app would use a2ui-kmp: from a
# Maven repository (by default build/repo, where verify.sh publishes; "central" for Maven Central),
# never from our sources. Each platform's UI test presses Book on the Form tab and leaves its
# screenshot in samples/build/ (<platform>-form.png); with every platform, they are also put side by
# side in samples/build/smoke.png (scripts/smoke-image.java), the picture in the release notes.
#   desktop  compile, and the sample's UI test (it clicks through every tab; desktop-form.png)
#   iOS      link the framework, build the Xcode app for the simulator, install and launch it, and
#            check that it is still running after a few seconds (screenshot in
#            samples/build/ios-launch.png); then its UI test (ios-form.png)
#   android  the Android app's UI test on the connected device or emulator (android-form.png); with
#            all, only if one is connected (adb). Several connected: choose one with ANDROID_SERIAL.
#
#   scripts/verify-samples.sh [--platform all|desktop|ios|android] [maven repository|central]
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
platform="all"
if [ "${1:-}" = "--platform" ]; then
    platform="${2:-}"
    case "$platform" in
        all|desktop|ios|android) ;;
        *) echo "Unknown platform: $platform (expected all, desktop, ios, or android)" >&2; exit 1 ;;
    esac
    shift 2
fi
# The samples' settings and their Xcode build phase read the repository from this property.
if [ "${1:-}" = central ]; then
    unset ORG_GRADLE_PROJECT_a2uiRepo
    echo "Using the a2ui-kmp packages on Maven Central"
else
    repo="$(cd "${1:-$root/build/repo}" && pwd)"
    export ORG_GRADLE_PROJECT_a2uiRepo="$repo"
fi
# The sample has an Android app: use ANDROID_HOME, ANDROID_SDK_ROOT, or the default macOS SDK location.
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}"
PATH="$PATH:$ANDROID_HOME/platform-tools"

# The sample names the a2ui-kmp version a customer would use; it must be the version being built,
# so the sample (and the README that quotes it) never falls behind.
version="$(sed -n 's/^a2uiKmp = "\(.*\)"$/\1/p' "$root/gradle/libs.versions.toml")"
for catalog in "$root/samples/gradle/libs.versions.toml"; do
    sample_version="$(sed -n 's/^a2ui = "\(.*\)"$/\1/p' "$catalog")"
    if [ "$sample_version" != "$version" ]; then
        echo "${catalog#"$root"/}: a2ui = \"$sample_version\", but gradle/libs.versions.toml builds $version (a2uiKmp); set a2ui = \"$version\"" >&2
        exit 1
    fi
done

# The Android app's UI test, on the connected device. It saves its screenshot with TestStorage, which
# the connected test task copies to a folder per device.
android_test() {
    local sample="$1" name output count
    name="$(basename "$sample")"
    [ -d "$ANDROID_HOME" ] || { echo "Android SDK not found: set ANDROID_HOME" >&2; exit 1; }
    echo "Sample $name: Android UI test (presses Book on the Form tab)"
    output="$sample/androidApp/build/outputs/connected_android_test_additional_output"
    rm -rf "$output" "$sample/build/android-form.png"
    (cd "$sample" && ./gradlew --quiet --refresh-dependencies :androidApp:connectedDebugAndroidTest)
    count="$(find "$output" -name android-form.png | wc -l | tr -d ' ')"
    [ "$count" = 1 ] || {
        echo "Sample $name: expected one android-form.png from one device, found $count (set ANDROID_SERIAL)" >&2
        exit 1
    }
    mkdir -p "$sample/build"
    find "$output" -name android-form.png -exec cp {} "$sample/build/android-form.png" \;
}

# desktop-form.png next to the other platforms' screenshots.
copy_desktop_screenshot() {
    mkdir -p "$1/build"
    cp "$1/composeApp/build/screenshots/desktop-form.png" "$1/build/desktop-form.png"
}

if [ "$platform" = "desktop" ] || [ "$platform" = "android" ]; then
    samples=()
    for sample in "$root/samples"; do
        name="$(basename "$sample")"
        samples+=("$name")
        if [ "$platform" = "android" ]; then
            android_test "$sample"
        else
            echo "Sample $name: desktop"
            rm -f "$sample/build/desktop-form.png"
            (cd "$sample" && ./gradlew --quiet --refresh-dependencies \
                :composeApp:compileKotlinDesktop :composeApp:desktopTest)
            copy_desktop_screenshot "$sample"
        fi
    done
    echo "All samples passed on $platform: ${samples[*]}"
    exit 0
fi

# A standard iPhone simulator (e.g. "iPhone 17 Pro") on the newest iOS runtime the selected Xcode
# can build for (not newer than its iOS Simulator SDK: a machine can have runtimes of other Xcode
# versions, which xcodebuild does not offer as destinations), or the simulator A2UI_SIMULATOR
# names (UDID).
sdk="$(xcrun --sdk iphonesimulator --show-sdk-version)"
echo "$(xcodebuild -version | head -1), iOS Simulator SDK $sdk"
device="${A2UI_SIMULATOR:-$(xcrun simctl list devices available -j | python3 -c '
import json, re, sys
sdk = [int(p) for p in sys.argv[1].split(".")]
runtimes = json.load(sys.stdin)["devices"]
version = lambda r: [int(p) for p in r.rsplit("iOS-", 1)[1].split("-")]
ios = sorted((r for r in runtimes if "iOS" in r), key=version, reverse=True)
for runtime in (r for r in ios if version(r) <= sdk):
    phones = [d for d in runtimes[runtime] if re.fullmatch(r"iPhone \d+( Pro( Max)?| Plus)?", d["name"])]
    if phones:
        phone = phones[0]
        print("Simulator:", phone["name"], runtime.rsplit(".", 1)[1], file=sys.stderr)
        print(phone["udid"])
        break
else:
    sys.exit("No iPhone simulator on an iOS runtime up to " + sys.argv[1] + " (the SDK of the selected Xcode); "
             "available runtimes: " + (", ".join(r.rsplit(".", 1)[1] for r in ios) or "none"))
' "$sdk")}"
booted_here=false
if ! xcrun simctl list devices booted | grep -q "$device"; then
    xcrun simctl boot "$device"
    booted_here=true
fi
trap '$booted_here && xcrun simctl shutdown "$device" >/dev/null 2>&1 || true' EXIT
xcrun simctl bootstatus "$device" -b >/dev/null

# xcodebuild on the simulator. On a busy CI machine its list of simulators is sometimes empty for
# a moment, although the simulator is booted; that fails with status 70 ("Unable to find a device
# matching the provided destination specifier"), so wait and try again.
on_simulator() {
    local attempt status arg previous="" results=""
    for arg in "$@"; do
        if [ "$previous" = -resultBundlePath ]; then results="$arg"; fi
        previous="$arg"
    done
    for attempt in 1 2 3 4 5; do
        status=0
        # A failed attempt may have written the result bundle, and xcodebuild will not overwrite it.
        if [ -n "$results" ]; then rm -rf "$results"; fi
        xcodebuild "$@" -destination "id=$device" || status=$?
        [ "$status" -eq 70 ] || return "$status"
        echo "xcodebuild did not find simulator $device (attempt $attempt of 5)" >&2
        [ "$attempt" -eq 5 ] || sleep 20
    done
    return 70
}

samples=()
for sample in "$root/samples"; do
    name="$(basename "$sample")"
    samples+=("$name")
    if [ "$platform" = "ios" ]; then
        echo "Sample $name: iOS framework"
        (cd "$sample" && ./gradlew --quiet --refresh-dependencies \
            :composeApp:linkDebugFrameworkIosSimulatorArm64)
    else
        echo "Sample $name: desktop and iOS framework"
        rm -f "$sample/build/desktop-form.png"
        (cd "$sample" && ./gradlew --quiet --refresh-dependencies \
            :composeApp:compileKotlinDesktop :composeApp:desktopTest :composeApp:linkDebugFrameworkIosSimulatorArm64)
        copy_desktop_screenshot "$sample"
    fi

    echo "Sample $name: Xcode app on the simulator"
    derived="$sample/build/xcode"
    on_simulator -quiet -project "$sample/iosApp/iosApp.xcodeproj" -scheme iosApp -configuration Debug \
        -derivedDataPath "$derived" CODE_SIGNING_ALLOWED=NO build-for-testing
    app="$derived/Build/Products/Debug-iphonesimulator/iosApp.app"
    bundle="$(/usr/libexec/PlistBuddy -c 'Print CFBundleIdentifier' "$app/Info.plist")"
    xcrun simctl install "$device" "$app"
    pid="$(xcrun simctl launch --terminate-running-process "$device" "$bundle" | awk '{print $NF}')"

    # A cold CI simulator can keep the app process alive for a while before drawing its first
    # frame. Poll the actual screen instead of failing after a fixed delay, but still fail as soon
    # as the process exits. The UI test below has the same generous timeout for its first element.
    started=$SECONDS
    colours=1
    while [ "$((SECONDS - started))" -lt 90 ]; do
        sleep 1
        ps -p "$pid" >/dev/null || { echo "Sample $name: the iOS app exited after launch" >&2; exit 1; }
        screenshot="$sample/build/ios-launch.png"
        if ! xcrun simctl io "$device" screenshot "$screenshot" >/dev/null 2>&1 ||
            ! sips -s format bmp "$screenshot" --out "$sample/build/ios-launch.bmp" >/dev/null; then
            continue
        fi
        colours="$(python3 - "$sample/build/ios-launch.bmp" <<'PY'
import struct, sys
data = open(sys.argv[1], "rb").read()
offset, bits = struct.unpack_from("<I", data, 10)[0], struct.unpack_from("<H", data, 28)[0]
size = bits // 8
print(len({data[i:i + size] for i in range(offset, len(data) - size, size * 97)}))
PY
)"
        [ "$colours" -gt 8 ] && break
    done
    xcrun simctl terminate "$device" "$bundle"
    [ "$colours" -gt 8 ] || {
        echo "Sample $name: the iOS screen stayed blank for 90 seconds ($colours colours)" >&2
        exit 1
    }

    echo "Sample $name: iOS UI test (presses Book on the Form tab)"
    results="$sample/build/ios-ui-test.xcresult"
    rm -f "$sample/build/ios-form.png"
    export TEST_RUNNER_A2UI_SCREENSHOT_DIR="$sample/build"
    if ! on_simulator -quiet -project "$sample/iosApp/iosApp.xcodeproj" -scheme iosApp -configuration Debug \
        -derivedDataPath "$derived" -resultBundlePath "$results" CODE_SIGNING_ALLOWED=NO test-without-building; then
        # -quiet hides the failed assertion; print it from the result bundle.
        xcrun xcresulttool get test-results summary --path "$results" 2>/dev/null | python3 -c '
import json, sys
for failure in json.load(sys.stdin).get("testFailures", []):
    print(failure.get("testName"), failure.get("failureText"), sep=": ", file=sys.stderr)
' || true
        exit 1
    fi

    if [ "$platform" = "all" ]; then
        if adb get-state >/dev/null 2>&1; then
            android_test "$sample"
            echo "Sample $name: the Form tab on iOS, desktop and Android, side by side"
            java "$root/scripts/smoke-image.java" "$sample/build/smoke.png" \
                "$sample/build/ios-form.png" "$sample/build/desktop-form.png" "$sample/build/android-form.png"
        else
            echo "No Android device connected: skipping the Android app's UI test."
        fi
    fi
done
echo "All samples passed ($platform): ${samples[*]}"
