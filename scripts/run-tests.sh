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

cancelled=0
remote_created=0
logger_pid=
gradle_pid=

# Defer exit until the current acquisition has recorded ownership. Keep the
# first signal even if it arrives during collection after a successful test.
cancel() {
    cancelled=$1
    trap '' INT TERM HUP
}

finish() {
    local status=$? collection=0
    trap - EXIT
    set +e
    if [[ -n $gradle_pid ]]; then
        echo "Stopping connected tests" >&2
        kill -TERM "$gradle_pid"
        wait "$gradle_pid"
        timeout -k 2 10 adb shell am force-stop dev.catalog.tests
        timeout -k 2 10 adb shell am force-stop com.saucelabs.mydemoapp.android
    fi
    if [[ -n $logger_pid ]]; then
        kill "$logger_pid" || collection=1
        wait "$logger_pid"
        grep -F ' CatalogTest:' "$run/logcat.log" > "$run/test.log" || collection=1
    fi
    if (( remote_created )); then
        if [[ -z $logger_pid ]]; then
            timeout -k 2 10 adb shell rmdir "$remote" || collection=1
        elif timeout -k 2 30 adb pull "$remote/." "$run/screenshots/"; then
            timeout -k 2 10 adb shell rm -rf "$remote" || collection=1
        else
            echo "Could not pull screenshots from $remote" >&2
            collection=1
        fi
    fi
    if (( collection )); then
        echo "Incomplete diagnostics in $run" >&2
    fi
    (( status == 0 )) || exit "$status"
    exit "$((cancelled ? cancelled : collection))"
}

trap finish EXIT
trap 'cancel 130' INT
trap 'cancel 143' TERM
trap 'cancel 129' HUP

# Let mkdir report success even when Ctrl+C targets the whole terminal group.
(trap '' INT TERM HUP; exec timeout -k 2 10 adb shell mkdir "$remote")
remote_created=1
(( cancelled == 0 )) || exit "$cancelled"
adb logcat -v threadtime -T 1 > "$run/logcat.log" &
logger_pid=$!
(( cancelled == 0 )) || exit "$cancelled"
./gradlew :app:connectedDebugAndroidTest --no-daemon \
    "-Pandroid.testInstrumentationRunnerArguments.screenshots=$remote" "$@" &
gradle_pid=$!
(( cancelled == 0 )) || exit "$cancelled"
status=0
wait "$gradle_pid" || status=$?
if (( cancelled == 0 || status < 128 )); then
    gradle_pid=
fi
exit "$status"
