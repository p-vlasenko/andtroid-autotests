# Автотесты Sauce Labs My Demo App для Android

Репозиторий содержит 12 UI-автотестов Android-приложения
[Sauce Labs My Demo App](https://github.com/saucelabs/my-demo-app-android) (APK 2.3.0).
Тесты написаны на Kotlin с AndroidX UI Automator и запускаются на Android-эмуляторе
локально или в GitHub Actions. README адресован преподавателю и студенту, впервые
открывшим репозиторий: по нему можно пройти весь путь от чистого клона до
подтверждённого прогона — без дополнительных инструкций.


| Параметр | Значение |
| --- | --- |
| Приложение | [Sauce Labs My Demo App (Android)](https://github.com/saucelabs/my-demo-app-android) |
| Версия | 2.3.0, релиз [2.3.0](https://github.com/saucelabs/my-demo-app-android/releases/tag/2.3.0) |
| Пакет | `com.saucelabs.mydemoapp.android` |
| APK | [`mda-2.3.0-27.apk`](https://github.com/saucelabs/my-demo-app-android/releases/download/2.3.0/mda-2.3.0-27.apk), SHA-256 `bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8` |

APK скачивает `scripts/install-apk.sh` и проверяет контрольную сумму перед установкой;
собирать приложение из исходников не нужно.

**Границы покрытия.** Автотесты проверяют 12 сценариев S01–S12 из плана: чистый запуск
и каталог, вход (успешный, заблокированный аккаунт, пустая форма), сортировку по цене,
карточку товара с выбором цвета, корзину (добавление, количество, удаление) и оформление
заказа (валидация адреса, полный путь до подтверждения). Основной товар сценариев
корзины и checkout — Sauce Labs Backpack; отдельных сценариев для остальных товаров
каталога нет (S05 при сортировке читает весь список, но их состав не сверяется).
Приложение работает на мок-данных без реального
бэкенда; реальные платежи, локали, ориентации и физические устройства
не покрываются. Тестовые данные оформления заказа вымышленные (см. раздел 6).

## Стек и требования к окружению

**Выбранный стек и обоснование.**

| Инструмент | Версия | Почему |
| --- | --- | --- |
| Kotlin | 2.1.20 | основной язык проекта, лаконичные объекты экранов |
| [UI Automator](https://developer.android.com/training/testing/other-components/ui-automator) | 2.3.0 | доступ к UI другого приложения: тестируем отдельно установленное приложение по resource-id и content-description |
| JUnit 4 | 4.13.2 | правила `TestRule` для сброса состояния и диагностики |
| androidx.test:runner | 1.6.2 | AndroidJUnitRunner — запуск инструментальных тестов и фильтры |
| Android Gradle Plugin | 8.9.2 | `connectedDebugAndroidTest` на подключённом эмуляторе |
| Gradle Wrapper | 8.11.1 | воспроизводимая версия сборки (SHA-256 дистрибутива зафиксирован) |

UI Automator выбран вместо Espresso, потому что тесты не входят в код приложения:
они управляют отдельно установленным APK чужого пакета через `UiDevice`.

**Требования к хосту.** Поддерживаемая система для локального запуска — Ubuntu 24.04
x86_64 с включённой виртуализацией KVM (файл `/dev/kvm` доступен, права даёт группа
`kvm`). Нужны `bash`, `python3` (проверка отчёта) и `sudo` для установки системных
пакетов. Проверенная конфигурация и версии — в [docs/environment.md](docs/environment.md);
ниже ставятся те же компоненты SDK: Command-line Tools 12.0, Platform Tools, платформа
`platforms;android-35`, Build Tools 35.0.0, Emulator и образ
`system-images;android-35;default;x86_64` rev. 2.

### Системные пакеты и JDK (один раз)

```bash
sudo apt-get update
sudo apt-get install -y --no-install-recommends openjdk-21-jdk git unzip curl \
  libpulse0 libx11-6 libgl1 libegl1
```

Последние четыре библиотеки нужны эмулятору на сервере без графики — те же ставит CI.
Сборка использует Gradle toolchain 21 (автоустановка JDK не настроена), поэтому нужен
именно JDK 21; проверено на Eclipse Temurin ([adoptium.net](https://adoptium.net)).
Если вместо пакета `openjdk-21-jdk` вы ставите Temurin или JDK через SDKMAN!, на шаге 2.3
подставьте его корень в `JAVA_HOME`.

### Android SDK (один раз, без sudo)

Command-line Tools скачиваются архивом Google и распаковываются в `cmdline-tools/latest`
(каталог внутри архива называется `cmdline-tools`, его нужно переименовать). Затем
`sdkmanager` принимает лицензии и ставит перечисленные выше компоненты:

```bash
export ANDROID_HOME="$HOME/android-sdk"
mkdir -p "$ANDROID_HOME/cmdline-tools"
curl -fL https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip \
  -o /tmp/cmdline-tools.zip
unzip -q /tmp/cmdline-tools.zip -d "$ANDROID_HOME/cmdline-tools"
mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"

export JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$JAVA_HOME/bin:$PATH"

yes | sdkmanager --licenses > /dev/null   # принять лицензии
sdkmanager --install 'platforms;android-35' 'build-tools;35.0.0' platform-tools emulator \
  'system-images;android-35;default;x86_64'
```

### Окружение в каждом новом терминале

Переменные не переносятся между терминалами — выполните этот блок в каждом терминале,
где идут команды проекта (можно добавить его в `~/.bashrc`). Уже настроенный корень SDK
(например, от Android Studio) блок не перетирает: подставьте его в `ANDROID_HOME`.

```bash
export JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
# если `javac` не найден — сначала установите JDK 21 (п. 2.1) или подставьте готовый
# корень, например: export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"   # или корень существующего SDK
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/cmdline-tools/12.0/bin:$JAVA_HOME/bin:$PATH"

type java sdkmanager avdmanager emulator adb   # все пять должны найтись
sdkmanager --version                           # 12.0
```

В `PATH` учтены обе раскладки Command-line Tools: `latest` у установки из п. 2.2 и
`12.0`, если компонент был поставлен через `sdkmanager` или Android Studio.

### Создание и запуск эмулятора

Используйте отдельный тестовый эмулятор — каждый тест стирает данные приложения
(`pm clear`). Для Gradle оставляйте подключённым только его. Команды выполняются
в терминале с окружением из п. 2.3:

```bash
avdmanager create avd -n T01 -k 'system-images;android-35;default;x86_64' -d pixel_5 <<< no
emulator -list-avds | grep -Fx T01

# запуск — в отдельном терминале (с окружением из п. 2.3); держите процесс запущенным, пока идут тесты
emulator -avd T01 -port 5580 -no-window -no-audio -no-boot-anim -no-snapshot \
  -gpu software -accel on -timezone UTC
```

Порт 5580 даёт устройству серийный номер `emulator-5580`. **Проверка подключения
устройства** — во втором терминале (также с окружением из п. 2.3):

```bash
export ANDROID_SERIAL=emulator-5580
adb wait-for-device
adb devices                              # emulator-5580 в состоянии device, других устройств нет
adb shell getprop sys.boot_completed     # 1
adb shell am get-config | grep en-rUS    # локаль en-US подтверждена
```

## Запуск из чистого клона

Все команды выполняются в терминале с окружением из п. 2.3 (`JAVA_HOME`, `ANDROID_HOME`,
`PATH`); `ANDROID_SERIAL` и загруженный эмулятор — из п. 2.4. Первый шаг — получить
чистую копию репозитория; исходный каталог клонирования указан в командах явно.

```bash
# 1а. Из GitHub. Ветка по умолчанию сейчас t06-android-ci с коммитом T06:
# README в этом состоянии ещё не опубликован, поэтому ожидайте T06.
git clone https://github.com/p-vlasenko/andtroid-autotests.git
cd andtroid-autotests
git switch --detach c34bb6cf9fd91d58828b1e71636f86f69b66bf0a   # подтверждённый CI-прогон (T06)
```

```bash
# 1б. Локальная ревизия с README: чистый клон вашей рабочей копии.
# Выполняется из любого каталога вне исходного дерева (например, из домашнего);
# подставьте только путь — SHA исходной копии блок берёт сам.
src="/абсолютный/путь/к/локальной/копии/с-README"
sha=$(git -C "$src" rev-parse HEAD)
git clone --no-local "$src" проверка-readme
cd проверка-readme
git switch --detach "$sha"
test "$(git rev-parse HEAD)" = "$sha" && test -f README.md
git status --porcelain --untracked-files=all --ignore-submodules=none
```

Выбор варианта: **1а** — когда локальной копии с README нет или нужно повторить
подтверждённый прогон T06; **1б** — когда нужна локальная ревизия, где README уже
добавлен. В 1б команды начинаются вне исходного дерева, а `sha` получается из
исходной копии через `git -C "$src" rev-parse HEAD` ещё до клонирования, поэтому
подставлять вручную ничего, кроме пути, не нужно. Последние три команды проверяют:
HEAD клона совпал с исходным SHA, `README.md` в корне есть, дерево чистое
(успешная проверка не печатает ничего). Шаги 2–5 выполняются в полученной копии
(в 1б вы уже перешли в неё); скрипты в обоих вариантах одинаковы.

Gradle Wrapper при первом запуске сам скачает Gradle 8.11.1 (контрольная сумма
дистрибутива проверяется), а Gradle — зависимости из Google Maven и Maven Central.
Никаких дополнительных установок не требуется.

```bash
# 2. Установка APK приложения (загрузка + проверка sha256 + adb install)
./scripts/install-apk.sh
```

```bash
# 3. Один тест — фильтр AndroidJUnitRunner вида класс#метод
./scripts/run-tests.sh '-Pandroid.testInstrumentationRunnerArguments.class=dev.catalog.tests.CatalogTest#s01_cleanLaunchShowsProductWithPrice'
```

```bash
# 4. Весь набор S01–S12
./scripts/run-tests.sh

# 5. Сверка XML-отчёта с полным набором (только после шага 4)
python3 scripts/check-results.py app/build/outputs/androidTest-results/connected/debug
```

Пример ожидаемого результата: после шага 3 скрипт печатает каталог артефактов
и сборка завершается успешно:

```text
Artifacts: artifacts/run-4Xk2mQp7
BUILD SUCCESSFUL in 2m 48s
```

после шагов 4–5 (строки из подтверждённого прогона CI):

```text
Finished 12 tests on emulator-5580 - 15
BUILD SUCCESSFUL in 5m 9s
Passed 12/12: S01–S12
```

Каждый запуск `scripts/run-tests.sh` печатает путь к новому каталогу
`artifacts/run-*` с логами и скриншотами (раздел 6). Запускать `check-results.py`
нужно после полного набора: скрипт требует, чтобы отчёт содержал S01–S12 ровно
по одному разу без падений и пропусков.

## Устройство тестового проекта

```text
.github/workflows/android-tests.yml  — CI: эмулятор, установка APK, прогон, артефакты
app/build.gradle.kts                 — версии плагинов, зависимости, AndroidJUnitRunner
app/src/androidTest/java/dev/catalog/
  tests/
    CatalogTest.kt, CheckoutTest.kt          — сценарии S01–S10 и S11–S12
  screens/
    MenuScreen.kt, LoginScreen.kt            — меню и авторизация
    CatalogScreen.kt, ProductDetailScreen.kt — каталог и карточка товара
    CartScreen.kt                            — корзина
    CheckoutAddressScreen.kt, CheckoutPaymentScreen.kt — адрес и оплата
    CheckoutReviewScreen.kt, CheckoutCompleteScreen.kt — проверка и подтверждение заказа
  components/
    CartButton.kt, OrderRow.kt               — кнопка корзины и строка заказа
    ProductInfo.kt, Swatch.kt                — данные товара и проверка цвета по снимку
  core/
    DemoRule.kt, DemoApp.kt                  — сброс, запуск, шаги и диагностика
    SystemDialogs.kt, Inputs.kt              — системные диалоги и ввод данных
  fixtures/
    ProductFixtures.kt, CheckoutFixtures.kt   — ожидаемый товар и данные заказа
docs/                                     — задание и параметры окружения
scripts/install-apk.sh  — загрузка APK 2.3.0, проверка sha256, установка
scripts/run-tests.sh    — каталог артефактов, logcat, Gradle, прерывания
scripts/check-results.py — сверка XML-отчёта с набором S01–S12
```

### Screen Object Model

В мобильных тестах роль страницы из паттерна Page Object Model выполняет экран.
Каждый класс с суффиксом `Screen` хранит селекторы своего экрана, ждёт появления
элементов и выполняет действия пользователя. Например, если изменится идентификатор
кнопки сортировки, достаточно обновить селектор в
[`CatalogScreen`](app/src/androidTest/java/dev/catalog/screens/CatalogScreen.kt).

Тест задаёт последовательность действий и ожидаемый результат. В S12
[`CheckoutTest`](app/src/androidTest/java/dev/catalog/tests/CheckoutTest.kt)
проверяет сумму заказа по цене из `ProductFixtures.kt` и стоимости доставки.
Вызов `review.place()` возвращает `CheckoutCompleteScreen`, а `complete.assertShown()`
проверяет, что приложение показало подтверждение заказа.

Повторяющиеся элементы вынесены в `components`. Например, `ProductInfo` читает
название и цену в каталоге, карточке товара и строке заказа. Подготовкой приложения
и диагностикой падений управляет правило JUnit `DemoRule` из пакета `core`.

**Пример реального матчера и его использования** (из `CatalogScreen.kt`): кнопка сортировки
найдена по стабильному resource-id и content-description, ожидание — по состоянию
дерева, а однозначность проверяется подсчётом найденных элементов:

```kotlin
private val sortButton = By.res(DemoApp.PACKAGE, "sortIV")
    .desc("Shows current sorting order and displays available sorting options")

fun sortByPriceAscending() {
    val option = By.res(DemoApp.PACKAGE, "priceAscCL").hasDescendant(By.text("Price - Ascending"))
    assertTrue("Sort button did not appear", device.wait(Until.hasObject(sortButton), 5_000))
    val buttons = device.findObjects(sortButton)
    assertEquals(
        "Exactly one sort button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
        1,
        buttons.size
    )
    buttons.single().click()
    assertTrue("Sort dialog did not open", device.wait(Until.hasObject(option), 5_000))
    ...
}
```

**Использование матчера в тесте.** Сценарий S05 вызывает объект и проверяет данные —
цепочка «тест → объект → матчёр»: `s05_priceAscendingSortsCatalogData` →
`catalog.sortByPriceAscending()` (внутри — селектор `sortButton` из примера выше) →
`readAllProducts()` и проверки цен. Тест из `CatalogTest.kt` (проверки полноты данных
сокращены):

```kotlin
@Test
fun s05_priceAscendingSortsCatalogData() {
    demo.step("Sort the catalog by price ascending")
    val catalog = CatalogScreen(demo.device)
    catalog.sortByPriceAscending()
    demo.step("Read every product while scrolling to the end")
    val products = catalog.readAllProducts()
    demo.step("Check the collected catalog data")
    val prices = products.map { it.price }
    // здесь также проверяется полнота данных: товаров >= 6 и >= 3 разных цен
    assertTrue(
        "Prices must not decrease, actual: $prices",
        prices.zipWithNext().all { (current, next) -> current <= next }
    )
    assertEquals(
        "First product ${products.first()} must have the minimum price, actual prices: $prices",
        prices.first(),
        prices.min()
    )
}
```

Составные селекторы строятся от уже описанных: в `ProductDetailScreen.kt` выбранный цвет —
это элемент, в котором индикатор выбора вложен рядом со свотчем нужного цвета:

```kotlin
val selected = By.hasChild(indicator).hasChild(By.copy(swatch).desc("$color color"))
```

**Ожидания.** Все ожидания конечны: `device.wait(Until.hasObject(...), timeout)` и
`Until.gone(...)`, после прокруток — `waitForIdle`. Фиксированных пауз (`Thread.sleep`),
кликов по координатам и безусловных повторов нет. Список прокручивается медленным
перетаскиванием (скорость 1500), чтобы инерция fling не делала шаг прокрутки
непредсказуемым; после прокрутки элементы ищутся заново.

**Сброс состояния.** Перед каждым тестом `DemoRule` вызывает `DemoApp.reset` —
`pm clear com.saucelabs.mydemoapp.android` (эмулятор проверяется по `ro.kernel.qemu`,
на реальном устройстве тест отклонится), затем запускает `SplashActivity` через
`am start -W`. После теста приложение останавливается `am force-stop`.

**Обработка диалогов.** Первый запуск APK 2.3.0 вызывает системный запрос камеры,
причём после первого отказа приложение может запросить её снова. `DemoRule` проверяет
пакет активного окна: если это `com.android.permissioncontroller` с запросом
«Allow My Demo App to take pictures and record video?», `SystemDialogs` проверяет текст
и выбирает «DON’T ALLOW» (до двух запросов подряд). Любое другое системное окно —
диагностируемая ошибка.

**Обработка прерываний.** `scripts/run-tests.sh` перехватывает SIGINT, SIGTERM и SIGHUP
(коды выхода 130, 143, 129): останавливает Gradle, снимает приложения, сохраняет
уже собранные logcat, лог теста и скриншоты и возвращает код прерывания. Ошибки сбора
артефактов не скрывают исходное исключение. Шаги теста пишутся в logcat тегом
`CatalogTest` с идентификатором теста — из logcat собирается `test.log`.

## Сценарии S01–S12 и критерии оценивания

Предусловие всех тестов одинаковое: данные приложения сброшены правилом перед каждым
тестом, APK 2.3.0 установлен, эмулятор Pixel 5 API 35, локаль en-US. В таблице —
точные имена реализованных тестов (`Класс#метод`).

| ID | Тест | Действие и проверяемый результат |
| --- | --- | --- |
| S01 | `dev.catalog.tests.CatalogTest#s01_cleanLaunchShowsProductWithPrice` | Каталог загружен, у Sauce Labs Backpack видны название и цена 29.99 |
| S02 | `dev.catalog.tests.CatalogTest#s02_validLoginShowsLogoutInMenu` | Вход демо-пользователя (bod@example.com) успешен, в меню появляется Log Out |
| S03 | `dev.catalog.tests.CatalogTest#s03_lockedAccountShowsLockoutMessage` | Заблокированный аккаунт: сообщение «Sorry this user has been locked out.», форма входа остаётся открытой (ограничение — раздел 7) |
| S04 | `dev.catalog.tests.CatalogTest#s04_emptyUsernameShowsRequiredFieldError` | Пустая форма входа: ошибка «Username is required» с иконкой у поля, блокировка не показывается |
| S05 | `dev.catalog.tests.CatalogTest#s05_priceAscendingSortsCatalogData` | Сортировка «Price - Ascending»: цены всех товаров каталога (с прокруткой, ≥ 6 товаров, ≥ 3 разных цен) не убывают, первая — минимальная |
| S06 | `dev.catalog.tests.CatalogTest#s06_productDetailMatchesCatalogEntry` | Название и цена в карточке товара совпадают с выбранной позицией каталога |
| S07 | `dev.catalog.tests.CatalogTest#s07_selectedVariantShownInCart` | Выбран синий цвет: в корзине тот же товар, количество 1, итог 29.99, бейдж 1, цвет свотча строки совпадает по пикселям с выбранным на карточке |
| S08 | `dev.catalog.tests.CatalogTest#s08_twoUnitsShowOneRowWithTotal` | Две единицы: одна позиция с количеством 2, итог 59.98, бейдж 2 |
| S09 | `dev.catalog.tests.CatalogTest#s09_decrementUpdatesCounterAndTotal` | Уменьшение с двух до одной единицы: количество 1, итог 29.99, бейдж 1 |
| S10 | `dev.catalog.tests.CatalogTest#s10_removingSoleItemShowsEmptyCart` | Удаление единственной позиции: пустая корзина «No Items», товара нет, бейдж скрыт |
| S11 | `dev.catalog.tests.CheckoutTest#s11_missingFullNameShowsErrorAndStaysOnAddress` | Пропущено полное имя: ошибка «Please provide your full name.», экран оплаты не открылся |
| S12 | `dev.catalog.tests.CheckoutTest#s12_checkoutPlacesOrderWithComputedTotal` | Полный checkout: перед подтверждением сверены товар, количество 1, доставка DHL 5.99 и итог 35.98 (29.99 + 5.99), после — экран «Checkout Complete» |

Фактические имена и количество тестов сверяются с XML-отчётом командой:

```bash
python3 - <<'PY'
import glob, xml.etree.ElementTree as ET
for path in glob.glob('app/build/outputs/androidTest-results/connected/debug/TEST-*.xml'):
    suite = ET.parse(path).getroot()
    print(suite.get('tests'), suite.get('failures'), suite.get('errors'), suite.get('skipped'))
    for case in suite.findall('testcase'):
        print(f"{case.get('classname')}#{case.get('name')}")
PY
```

**Где в коде выполнены критерии оценивания из [задания](docs/task.md).**

| Критерий | Где смотреть |
| --- | --- |
| Тесты запускаются и корректно работают (2 б.) | `scripts/run-tests.sh`, `scripts/check-results.py`, подтверждённый прогон CI (раздел 6): 12 из 12 без пропусков |
| Качественно написанные матчеры (3 б.) | объекты экранов: `CatalogScreen.kt`, `LoginScreen.kt`, `ProductDetailScreen.kt`, `CartScreen.kt`, `MenuScreen.kt` — `By.res(...).desc(...)`/`.text(...)`, составные селекторы `hasDescendant`/`hasChild`/`By.copy`, проверка однозначности (`findObjects` ровно один элемент) в каждом действии |
| Методы фреймворка использованы корректно (4 б.) | `DemoRule.kt`, `CatalogScreen.kt`: `UiDevice.wait` с `Until.hasObject`/`Until.gone` и явными тайм-аутами, `waitForIdle`, управляемая прокрутка `Direction.DOWN` с повторным поиском; нет `Thread.sleep`, координатных кликов и рестартов упавших тестов |
| Применена высокая степень инкапсуляции (4 б.) | тесты читаются как шаги пользователя; селекторы, ожидания и прокрутка скрыты в объектах экранов (`CatalogScreen`, `MenuScreen`, `LoginScreen`, `ProductDetailScreen`, `CartScreen`, `OrderRow`, `CartButton`, `Checkout*Screen`); общая подготовка вынесена в `DemoRule`/`DemoApp`/`CheckoutFixtures`, чтение «название + цена» — в `ProductInfo` |
| На усмотрение ревьюера (2 б.) | диагностика падений (PNG + logcat + лог теста в `artifacts/run-*`), обработка системного диалога камеры (`SystemDialogs.kt`), обработка прерываний с сохранением артефактов (`run-tests.sh`), секреты не попадают в logcat (`Inputs.kt`: ввод через `UiAutomation`, в логах только длины значений), сверка отчёта с планом (`check-results.py`), сравнение цвета вариантов по пикселям (`Swatch.kt`) |

## CI и диагностика падений

**Запуск CI.** Workflow [.github/workflows/android-tests.yml](.github/workflows/android-tests.yml)
выполняется на каждый `push`, `pull_request` и вручную (`workflow_dispatch`). На раннере
`ubuntu-24.04` (x86_64, KVM) с JDK 21 Temurin workflow устанавливает SDK-компоненты,
создаёт AVD `T01` (Pixel 5, API 35, `ANDROID_AVD_HOME` переносится в `$RUNNER_TEMP`,
чтобы не конфликтовать с пользовательскими путями раннера), ждёт загрузку эмулятора
до 5 минут и проверяет `sys.boot_completed`, локаль `en-rUS`, архитектуру x86_64,
часовой пояс UTC и SDK 35. Затем: `./scripts/install-apk.sh`, `./scripts/run-tests.sh`
(лимит 20 минут), `python3 scripts/check-results.py ...`, остановка эмулятора и выгрузка
артефактов с условием `always()`. Сборка падает при сбое тестов, пустом отчёте или
неполном наборе.

**Подтверждённый прогон:** [GitHub Actions № 50396944073](https://github.com/p-vlasenko/andtroid-autotests/actions/runs/50396944073)
— push в ветку `t06-android-ci`, коммит `c34bb6cf9fd91d58828b1e71636f86f69b66bf0a`,
статус success, `Passed 12/12: S01–S12`, `BUILD SUCCESSFUL in 5m 9s`, артефакт
`android-tests` (id 17271522760). Обратите внимание: локальная рабочая копия и локальный
кандидат — это ещё не удалённый репозиторий; CI выполняется только для того, что
отправлено на GitHub. Подтверждённый прогон соответствует версии репозитория с T06
(до добавления README) — прогон для коммита с README появится при первом push.
Чистую локальную копию с README даёт п. 1б раздела 3.

**Пути к отчётам и логам.**

| Что | Локально | В CI |
| --- | --- | --- |
| XML-отчёт Gradle | `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml` | тот же путь внутри артефакта `android-tests` |
| HTML-отчёт Gradle | `app/build/reports/androidTests/connected/debug/index.html` | тот же путь внутри артефакта |
| Лог теста (шаги) | `artifacts/run-*/test.log` | тот же путь внутри артефакта |
| logcat | `artifacts/run-*/logcat.log` | тот же путь внутри артефакта |
| Скриншоты при падении | `artifacts/run-*/screenshots/*.png` | тот же путь внутри артефакта |
| Логи подготовки CI | — | `artifacts/setup.log`, `artifacts/avd.log`, `artifacts/boot.log`, `artifacts/config.log`, `artifacts/emulator.log` |

Скриншоты сохраняются только при падении: правило снимает экран до остановки
приложения. **Внимание: на снимках при падении видны вымышленные входные данные
оформления заказа** из `CheckoutFixtures.kt` (имя «Demo Tester», адрес «Test Lane 1»,
город «Testville», синтетический номер карты и платёжные значения). Это тестовые
данные, а не реальные реквизиты; не публикуйте свои настоящие данные в тестах.

**Пример диагностики падения** (разобран на проверке обработки сбоев: временное
неверное ожидание в S01 дало код выхода 1, PNG и оба лога):

1. `run-tests.sh` завершился с кодом 1 и печатает каталог запуска, например
   `Artifacts: artifacts/run-4Xk2mQp7`.
2. Откройте `artifacts/run-4Xk2mQp7/test.log` — строки
   `[dev.catalog.tests.CatalogTest.s01_cleanLaunchShowsProductWithPrice] <шаг>`.
   Найдите строку с `] Failed` и возьмите **предыдущую** метку шага: на ней тест
   остановился. После `Failed` идут только служебные записи диагностики —
   `Active window: …` и `Saved …/имя.png` о сохранении снимка. Для сбоя на первой
   проверке S01 последовательность такая: `Check backpack name and price` →
   `Failed` → `Active window: …` → `Saved …` — искать нужно первый шаг.
3. Откройте `artifacts/run-4Xk2mQp7/screenshots/dev.catalog.tests.CatalogTest.s01_cleanLaunchShowsProductWithPrice.png`
   — экран приложения в момент падения (имя файла — идентификатор теста).
4. Сверьте сообщение исключения в XML-отчёте `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml`
   (раздел `<failure>`) с найденным шагом: в нём ожидалось и фактически найдено.
5. Если причина не на экране — `artifacts/run-4Xk2mQp7/logcat.log` (падения приложения,
   системные окна); `test.log` — это выборка строк ` CatalogTest:` из logcat.
6. В CI те же файлы лежат в артефакте `android-tests`; если упало до тестов —
   смотрите `setup.log`, `avd.log`, `boot.log`, `config.log`, `emulator.log`.

## Известные ограничения и устранение проблем

**S03: заблокированный аккаунт.** На APK 2.3.0 аккаунт `bod@example.com` фактически
не блокируется: при подготовке T01 вход этим именем выполнился с двумя разными
неверными паролями. Поэтому сценарий S03 использует демо-пользователя, которого
приложение само помечает заблокированным — `alice@example.com (locked out)` — и
проверяет сообщение «Sorry this user has been locked out.» с открытой формой входа.
При смене версии APK поведение блокировки может измениться — сценарий следует
перепроверить по актуальному релизу.

**Другие известные ограничения.**

- Тесты работают только на эмуляторе: `DemoApp.reset` стирает данные `pm clear`
  и отклоняет реальные устройства («Use a disposable Android emulator…»).
- `run-tests.sh` требует, чтобы `adb devices` показывал ровно один подключённый
  эмулятор — тот, что указан в `ANDROID_SERIAL`.
- Локаль и часовой пояс эмулятора — en-US и UTC (проверенная конфигурация). Другая
  локаль изменит тексты интерфейса, и проверки `By.text` упадут.
- Прямой запуск `./gradlew :app:connectedDebugAndroidTest` (мимо скрипта) не создаёт
  каталог артефактов: PNG-снимок при падении останется в `/data/local/tmp` эмулятора,
  а лог теста не будет собран.

**Типовые проблемы и решения.**

| Симптом | Причина и решение |
| --- | --- |
| `Use a disposable Android emulator to clear …` | тест запущен не на эмуляторе; используйте эмулятор из раздела 2 |
| `Connect only the selected test emulator` | подключено больше одного устройства или неверный `ANDROID_SERIAL`; оставьте один эмулятор |
| Эмулятор не загружается или очень медленный | нет KVM: проверьте `/dev/kvm` и `emulator -accel-check`; на сервере поставьте библиотеки из раздела 2 |
| `Tools were detected with an incompatible JDK` или ошибка toolchain | установлен не JDK 21; поставьте JDK 21 (раздел 2) |
| Скачивание APK не удалось | повторите `./scripts/install-apk.sh`; контрольная сумма sha256 проверяется автоматически |
| `Unexpected foreground window …` | появилось неожиданное системное окно; найдите его пакет в сообщении ошибки и в `logcat.log` |
| `Expected S01–S12 exactly once, found …` от `check-results.py` | отчёт не от полного набора или содержит лишние XML; выполните полный `./scripts/run-tests.sh` и повторите проверку |
| В CI нет артефакта или он неполный | смотрите шаги workflow: `setup.log`/`avd.log`/`boot.log` покажут проблему до запуска тестов; артефакт выгружается с `always()` |
| Раннер CI без KVM или ARM | workflow требует x86_64-раннер с KVM (ubuntu-24.04); образ системы эмулятора x86_64 |
