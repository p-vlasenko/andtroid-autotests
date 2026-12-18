# Окружение Android-тестов

- Linux x86_64 с KVM, JDK 21 (проверено на Temurin 21.0.12.1), Gradle 8.11.1.
- Android SDK Command-line Tools 12.0, Platform Tools 37.0.3, платформа API 35 rev. 2, Build Tools 35.0.0.
- Android Emulator 37.3.10, AOSP `system-images;android-35;default;x86_64` rev. 2, профиль Pixel 5, локаль `en-US`, часовой пояс UTC.

Используйте отдельный тестовый эмулятор. Перед запуском S01 очищает данные
`com.saucelabs.mydemoapp.android`. Для Gradle оставьте подключённым только
этот эмулятор. Переменная `ANDROID_SERIAL` выбирает устройство для скрипта установки.

```bash
avdmanager create avd -n T01 -k 'system-images;android-35;default;x86_64' -d pixel_5
emulator -avd T01 -port 5580 -no-window -no-audio -no-boot-anim -no-snapshot \
  -gpu software -accel on -timezone UTC
```

После загрузки в другом терминале проверьте, что `sys.boot_completed` равен
`1`, а конфигурация начинается с `en-rUS`. Для установки нужны Bash, curl и sha256sum.

```bash
export ANDROID_SERIAL=emulator-5580
adb shell getprop sys.boot_completed
adb shell am get-config
./scripts/install-apk.sh
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest \
  '-Pandroid.testInstrumentationRunnerArguments.class=dev.catalog.tests.CatalogTest#s01_cleanLaunchShowsProductWithPrice'
```
