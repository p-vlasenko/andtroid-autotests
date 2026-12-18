#!/usr/bin/env bash
set -euo pipefail

: "${ANDROID_SERIAL:?Set ANDROID_SERIAL to the test emulator serial}"
if [[ ! $ANDROID_SERIAL =~ ^emulator-[0-9]+$ ]]; then
    echo "Expected an Android emulator, got $ANDROID_SERIAL" >&2
    exit 1
fi

url=https://github.com/saucelabs/my-demo-app-android/releases/download/2.3.0/mda-2.3.0-27.apk
sha256=bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cd "$work"
curl --fail --location --silent --show-error --max-time 180 "$url" -o demo.apk
echo "$sha256  demo.apk" | sha256sum --check
adb -s "$ANDROID_SERIAL" install -r demo.apk
