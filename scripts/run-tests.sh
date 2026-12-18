#!/usr/bin/env bash
set -euo pipefail

: "${ANDROID_SERIAL:?Set ANDROID_SERIAL to the dedicated test emulator}"
devices=$(adb devices | awk 'NR > 1 && NF {print $1, $2}')
if [[ ! $ANDROID_SERIAL =~ ^emulator-[0-9]+$ || $devices != "$ANDROID_SERIAL device" ||
      $(adb shell getprop ro.kernel.qemu) != 1 ]]; then
    echo "Connect only the selected test emulator" >&2
    exit 1
fi

mkdir -p artifacts
run=$(mktemp -d artifacts/run-XXXXXXXX)
echo "Artifacts: $run"
remote=/data/local/tmp/catalog-${run##*-}
mkdir "$run/screenshots"
adb shell mkdir "$remote"

finish() {
    local status=$? collection=0
    trap - EXIT
    trap '' INT TERM HUP
    set +e
    if [[ -n ${gradle_pid:-} ]]; then
        echo "Stopping connected tests" >&2
        kill -TERM "$gradle_pid"
        wait "$gradle_pid"
        timeout 10 adb shell am force-stop dev.catalog.tests
        timeout 10 adb shell am force-stop com.saucelabs.mydemoapp.android
    fi
    if [[ -n ${logger_pid:-} ]]; then
        kill "$logger_pid" || collection=1
        wait "$logger_pid"
    fi
    grep -F ' CatalogTest:' "$run/logcat.log" > "$run/test.log" || collection=1
    if timeout 30 adb pull "$remote/." "$run/screenshots/"; then
        timeout 10 adb shell rm -rf "$remote" || collection=1
    else
        echo "Could not pull screenshots from $remote" >&2
        collection=1
    fi
    if (( collection )); then
        echo "Incomplete diagnostics in $run" >&2
        (( status )) || status=1
    fi
    exit "$status"
}

trap finish EXIT
trap 'exit 130' INT
trap 'exit 143' TERM
trap 'exit 129' HUP
adb logcat -v threadtime -T 1 > "$run/logcat.log" &
logger_pid=$!
./gradlew :app:connectedDebugAndroidTest --no-daemon \
    "-Pandroid.testInstrumentationRunnerArguments.screenshots=$remote" "$@" &
gradle_pid=$!
status=0
wait "$gradle_pid" || status=$?
unset gradle_pid
exit "$status"
