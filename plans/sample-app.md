# Сэмпл дизайн-системы запускается на Android и десктопе

**Цель:** приложения `design-system-sample-app` для Android и десктопа запускаются и показывают общий пустой экран каталога.
**Архитектура:** экраны — KMP-модули `catalog` и `launch` на Strata с Dagger; `app-android` и `app-desktop` только запускают их. Сборка — convention-плагины в `build-logic`, версии — в одном каталоге. Раскладка — как `sample/dagger` в android-arch.
**Стек:** Kotlin 2.5.0, AGP 9.5.3, Compose Multiplatform 1.13.0, Gradle 9.9.4, JVM 21, Strata 0.1.0, Dagger, `standards.kotlin` 2.0.0, KotestKit 2.3.1.

---

## Ограничения
- Не трогать: `.editorconfig` — его сверяет `setup`; `.github/` — к задаче не относится
- Версии Kotlin, AGP и Compose — как у Strata 0.1.0
- Без Material: текст — `BasicText` из Foundation
- Без UI-тестов Compose: приложения проверяем запуском; unit-тест один — маршрут каталога
- Не входит: модули компонентов, модели, публикация, CI, релизная сборка с R8, `catalog-api`, второе окно, меню
- Отступление: `KT-NAME-6` — функции `@Composable` с заглавной буквы, соглашение Compose — согласовано: журнал груминга, 2027-01-01
- Отступление: `KT-TEST-7` — код, созданный Dagger и Strata, исключён из покрытия: тесты на него не пишем — согласовано: в плане, 2027-01-01
- Отступление: `STRATA-SCREEN-2` — в `main/` нет класса `Screen`: экран без своего кода объявляет `createScreenEntry` — согласовано: в плане, 2027-01-01

## Обзор
- Что реализуется: сборка Gradle с проверками стандарта, экран каталога, десктоп- и Android-приложение.
- Какую проблему решает, что даёт: компоненты дизайн-системы будет где смотреть при разработке.
- Как встраивается: репозиторий пуст, код создаётся с нуля; код из `2186b45` не возвращаем.
- Критерии цели:
  - `./gradlew build` проходит
  - `./gradlew :design-system-sample-app:app-desktop:run` открывает окно «UI Design Sample» с текстом «Компонентов пока нет»
  - `./gradlew :design-system-sample-app:app-android:installDebug` ставит приложение, экран открывается и переживает поворот

## Контекст
- Задействованные файлы: `.claude/settings.json` — настройки Claude Code, остального ещё нет
- Паттерны: `/Users/nakulov/projects/android-arch/sample/dagger` — модули, `/Users/nakulov/projects/android-arch/build-logic` — convention-плагины
- Зависимости: Strata, KotestKit и `standards.kotlin` — из GitHub Packages, ключи `gpr.user` и `gpr.key` в `~/.gradle/gradle.properties`; Android SDK — `ANDROID_HOME`
- Проба 2027-01-01: код этого плана собран во временной папке — `build` прошёл, на эмуляторе `Device34` экран показан до и после поворота, десктоп работал без ошибок (содержимое окна глазами не проверено)
- Известный вывод: detekt в `app-android` пишет «There were 4 compiler errors found during analysis» и проходит; предполагаю, что он не видит исключённый созданный код

## Структура файлов
Карта пакетов `build-logic`:
- `io.github.nakulov.uidesign.buildlogic` — общие значения сборки

Карта пакетов `catalog` (`io.github.nakulov.uidesign.sample.catalog`):
- корень — объявление экрана
- `main.feature.catalog` — фича каталога, `model` — её данные
- `main.router` — маршрут экрана
- `main.viewmodel` — ViewModel экрана
- `main.view` — отрисовка экрана, `model` — её состояние

Карта пакетов `launch` (`io.github.nakulov.uidesign.sample.launch`):
- `main.feature.launch` — фича Activity, `model` — её данные
- `main.viewmodel` — ViewModel Activity
- `main.view` — отрисовка стека, `model` — её состояние

Карта пакетов приложений:
- `io.github.nakulov.uidesign.sample.app.desktop` — запуск на десктопе
- `io.github.nakulov.uidesign.sample.app.android` — запуск на Android
- Источник структуры: `COM-PKG` и `STRATA-SCREEN` — в документации проекта структуры нет

Сборка (PR 1):
- Создать: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` — Gradle wrapper 9.9.4
- Создать: `gradle/gradle-daemon-jvm.properties` — JVM демона Gradle
- Создать: `gradle/libs.versions.toml` — версии и зависимости
- Создать: `gradle.properties` — параметры сборки
- Создать: `settings.gradle.kts` — репозитории и список модулей
- Создать: `build.gradle.kts` — загрузка плагинов один раз на сборку
- Создать: `build-logic/settings.gradle.kts`, `build-logic/convention/build.gradle.kts` — сборка convention-плагинов
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/Libs.kt` — доступ к каталогу из скриптов
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/SampleBuild.kt` — версии платформ
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/CreateNamespace.kt` — пакет модуля по его имени
- Создать: `build-logic/convention/src/main/kotlin/uidesign.sample.checks.gradle.kts` — проверки модуля
- Создать: `build-logic/convention/src/main/kotlin/uidesign.sample.library.gradle.kts` — модуль экранов
- Создать: `detekt-project.yml` — правила detekt проекта
- Создать: `docs/project/README.md`, `docs/project/deviations.md` — правила проекта

Каталог и десктоп (PR 2):
- Изменить: `settings.gradle.kts` — подключить `catalog` и `app-desktop`
- Создать: `build-logic/convention/src/main/kotlin/uidesign.sample.desktop.gradle.kts` — десктоп-приложение
- Создать: `design-system-sample-app/catalog/` — `build.gradle.kts`, `CatalogEntry`, `CatalogActor`, `CatalogFeature`, `CatalogAction`, `CatalogState`, `CatalogRoute`, `CatalogViewModel`, `CatalogView`, `CatalogViewState`
- Создать: `design-system-sample-app/catalog/src/desktopTest/` — `CatalogRouteSpec`, `CatalogRouteSpecData`, `route/catalog.json` — формат маршрута
- Создать: `design-system-sample-app/app-desktop/` — `build.gradle.kts`, `Main`, `SampleApp`, `AppComponent`
- Изменить: `.claude/settings.json` — `JAVA_TOOL_OPTIONS`

Android (PR 3):
- Изменить: `settings.gradle.kts` — подключить `launch` и `app-android`
- Создать: `build-logic/convention/src/main/kotlin/uidesign.sample.android.gradle.kts` — Android-приложение
- Создать: `design-system-sample-app/launch/` — `build.gradle.kts`, `LaunchActor`, `LaunchFeature`, `LaunchAction`, `LaunchState`, `LaunchViewModel`, `LaunchView`, `LaunchViewState`
- Создать: `design-system-sample-app/app-android/` — `build.gradle.kts`, `AndroidManifest.xml`, `SampleApplication`, `AppComponent`, `LaunchActivity`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — раскладка как `sample/dagger` в android-arch
- Решения:
  - проверки — в отдельном плагине `uidesign.sample.checks`: нужны всем трём видам модулей, иначе блок повторился бы трижды
  - плагины Strata и сериализации подключает convention-плагин: они нужны каждому модулю сэмпла
  - каталог версий и зависимости `build-logic` полные уже в PR 1: в PR 2 и PR 3 они не меняются
  - detekt к `build-logic` не подключён, как и в android-arch: стиль там проверяет ревью, `check` — компиляцию и описания плагинов
  - в `app-desktop` — `compose-ui` вместо `compose.desktop.currentOs`: он объявлен устаревшим в Compose 1.13.0
  - классы `catalog`, кроме маршрута, — `internal` (KT-CLASS-6); классы `launch` публичные: их называет `LaunchActivity`
- Как вписывается в систему: новые модули компонентов позже подключит `catalog`
- Обратная совместимость: не нужна — кода ещё нет
- Запасной: нет — подход проверен пробной сборкой
- Отклонено: код обоих приложений в одном KMP-модуле и оболочка `apk` — не так, как в Strata
- Отклонено: один модуль без отдельного Android-приложения — AGP 9 несовместим, обход живёт до AGP 10 и ломает плагин Strata 0.1.0
- Отклонено: один общий модуль на все экраны — STRATA-SCREEN-1

## Технические детали
- Структуры данных и изменения: состояния и действия пустые; маршрут `CatalogRoute` — `data object` с `@SerialName("catalog")`; Strata хранит его в стеке как полиморфный `Route`, в JSON — `{"type": "catalog"}`
- Параметры и форматы: `compileSdk` 37.1, `minSdk` 24, `targetSdk` 37, JVM 21; порог покрытия: `catalog` — 5 (замер 5,88 %), остальные — 0 (тестов нет)
- Поток обработки: приложение создаёт граф Dagger → граф отдаёт стек экранов → стек открывается с `CatalogRoute` → `CatalogView` рисует текст

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: сборка Gradle с проверками стандарта
  - [x] Задача 1: convention-плагины собираются
  - [x] Задача 2: корневая сборка настроена
  - [x] Задача 3: правила проекта записаны
  - [x] Приёмка
- PR 2: десктоп-приложение показывает каталог
  - [x] Задача 4: экран каталога
  - [x] Задача 5: десктоп-приложение
  - [x] Задача 6: сборки не забирают фокус
  - [x] Приёмка
- PR 3: Android-приложение показывает каталог
  - [x] Задача 7: экран запуска
  - [ ] Задача 8: Android-приложение
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка окна десктопа и поворота на Android
- правка правил KT-TEST-7 и STRATA-SCREEN-2 в engineering-standards

## PR 1: сборка Gradle с проверками стандарта
**Объём:** wrapper, каталог версий, корневая сборка, `build-logic`, `detekt-project.yml`, `docs/project/`; ≈ 19 файлов

### Задача 1: convention-плагины собираются
- Создать: `gradlew`, `gradlew.bat`, `gradle/wrapper/*`, `gradle/gradle-daemon-jvm.properties` — Gradle wrapper
- Создать: `gradle/libs.versions.toml` — версии и зависимости
- Создать: `build-logic/` — 7 файлов: convention-плагины

Тест: не пишем — на груминге (секция 5) решено, что unit-тест в сэмпле сейчас один, маршрут каталога. Логика здесь одна — `createNamespace()`, её результат проверяет сборка Android-модулей в задачах 4 и 8.

- [x] 1. Скопировать wrapper из android-arch, три команды:
  - `mkdir -p gradle/wrapper`
  - `cp /Users/nakulov/projects/android-arch/gradlew /Users/nakulov/projects/android-arch/gradlew.bat .`
  - `cp /Users/nakulov/projects/android-arch/gradle/wrapper/gradle-wrapper.jar /Users/nakulov/projects/android-arch/gradle/wrapper/gradle-wrapper.properties gradle/wrapper/`
- [x] 2. Скопировать настройку JVM демона: `cp /Users/nakulov/projects/android-arch/gradle/gradle-daemon-jvm.properties gradle/`
- [x] 3. Каталог версий `gradle/libs.versions.toml`:

```toml
[versions]
# Kotlin, AGP и Compose — те, на которых собрана Strata 0.1.0: обновляются вместе с ней.
strata = "0.1.0"
kotlin = "2.5.0"
agp = "9.5.3"
compose-multiplatform = "1.13.0"
kotlinx-coroutines = "1.11.0"
standards = "2.0.0"
# Версии detekt и kover — как в зависимостях standards: `io.github.nakulov.standards:conventions:2.0.0`.
detekt = "2.0.0-alpha.6"
kover = "0.9.11"
kotestkit = "2.3.1"
mockk = "1.14.13"

[libraries]
# Build logic
detekt-gradle-plugin = { module = "dev.detekt:detekt-gradle-plugin", version.ref = "detekt" }
kover-gradle-plugin = { module = "org.jetbrains.kotlinx:kover-gradle-plugin", version.ref = "kover" }

# Sample
strata-detekt = { module = "io.github.nakulov.strata:strata-detekt", version.ref = "strata" }
strata-navigation-adaptive = { module = "io.github.nakulov.strata:strata-navigation-adaptive", version.ref = "strata" }
strata-screen = { module = "io.github.nakulov.strata:strata-screen", version.ref = "strata" }
compose-foundation = { module = "org.jetbrains.compose.foundation:foundation", version.ref = "compose-multiplatform" }
compose-ui = { module = "org.jetbrains.compose.ui:ui", version.ref = "compose-multiplatform" }
kotlinx-coroutines-swing = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-swing", version.ref = "kotlinx-coroutines" }

# Tests
kotestkit = { module = "io.github.nakulov:kotestkit", version.ref = "kotestkit" }
kotestkit-serialization = { module = "io.github.nakulov:kotestkit-serialization", version.ref = "kotestkit" }
mockk = { module = "io.mockk:mockk", version.ref = "mockk" }

[plugins]
kotlin-multiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
android-application = { id = "com.android.application", version.ref = "agp" }
android-kotlin-multiplatform-library = { id = "com.android.kotlin.multiplatform.library", version.ref = "agp" }
compose-multiplatform = { id = "org.jetbrains.compose", version.ref = "compose-multiplatform" }
standards-kotlin = { id = "standards.kotlin", version.ref = "standards" }
strata-dagger-screens = { id = "io.github.nakulov.strata.dagger", version.ref = "strata" }
strata-dagger-app = { id = "io.github.nakulov.strata.dagger.app", version.ref = "strata" }

# Плагины build-logic: версии нет — их даёт includeBuild("build-logic").
uidesign-sample-android = { id = "uidesign.sample.android" }
uidesign-sample-desktop = { id = "uidesign.sample.desktop" }
uidesign-sample-library = { id = "uidesign.sample.library" }
```

- [x] 4. `build-logic/settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    val gprUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
        .orNull
    val gprKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
        .orNull
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // standards.kotlin публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
            credentials {
                username = gprUser
                password = gprKey
            }
            // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
            content {
                includeGroup(/* group = */ "standards.kotlin")
                includeGroup(/* group = */ "io.github.nakulov.standards")
            }
        }
        // Плагины Strata — тоже только в GitHub Packages. Группы маркеров — по id плагинов.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroupAndSubgroups(/* groupPrefix = */ "io.github.nakulov.strata")
            }
        }
    }
    versionCatalogs {
        create(/* name = */ "libs") {
            // Один каталог на сборку и build-logic: версии плагинов не дублируются.
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
```

- [x] 5. `build-logic/convention/build.gradle.kts`:

```kotlin
plugins {
    `kotlin-dsl`
}

dependencies {
    // Скрипты подключают плагины по id без версии: классы и версии даёт build-logic, а не корень сборки.
    implementation(libs.plugins.kotlin.multiplatform.toMarker())
    implementation(libs.plugins.kotlin.jvm.toMarker())
    implementation(libs.plugins.kotlin.compose.toMarker())
    implementation(libs.plugins.kotlin.serialization.toMarker())
    implementation(libs.plugins.android.application.toMarker())
    implementation(libs.plugins.android.kotlin.multiplatform.library.toMarker())
    implementation(libs.plugins.compose.multiplatform.toMarker())
    implementation(libs.plugins.standards.kotlin.toMarker())
    implementation(libs.plugins.strata.dagger.screens.toMarker())
    implementation(libs.plugins.strata.dagger.app.toMarker())
    // detekt и Kover применяет standards.kotlin; их классы нужны uidesign.sample.checks.
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    // Типизированный каталог в скриптах (`libs.kotestkit`): приём опирается на сгенерированный класс Gradle
    // и может сломаться при обновлении Gradle — опечатка в имени библиотеки зато видна при компиляции build-logic.
    val catalogClasses = libs.javaClass
        .superclass
        .protectionDomain
        .codeSource
        .location
    implementation(files(catalogClasses))
}

// Маркер `<id>:<id>.gradle.plugin` — артефакт, по которому Gradle находит плагин по id.
fun Provider<PluginDependency>.toMarker(): Provider<String> = map { plugin ->
    val version = plugin.version
    "${plugin.pluginId}:${plugin.pluginId}.gradle.plugin:${version.requiredVersion}"
}
```

- [x] 6. Файлы пакета `io.github.nakulov.uidesign.buildlogic` в `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/`.

`Libs.kt`:

```kotlin
package io.github.nakulov.uidesign.buildlogic

import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the

// Скриптовым плагинам Gradle не генерирует accessor `libs`, как build.gradle.kts модуля: каталог — по его типу.
internal val Project.libs: LibrariesForLibs
    get() = the<LibrariesForLibs>()
```

`SampleBuild.kt`:

```kotlin
package io.github.nakulov.uidesign.buildlogic

internal object SampleBuild {

    const val GROUP = "io.github.nakulov.uidesign.sample"
    // Под неё собраны модели дизайн-системы.
    const val JVM_VERSION = 21
    // compileSdk и minSdk требует Compose 1.13.0: меняются вместе с ним.
    const val ANDROID_COMPILE_SDK = 37
    const val ANDROID_COMPILE_SDK_MINOR = 1
    const val ANDROID_MIN_SDK = 24
    const val ANDROID_TARGET_SDK = 37
}
```

`CreateNamespace.kt`:

```kotlin
package io.github.nakulov.uidesign.buildlogic

import org.gradle.api.Project

private const val WORD_SEPARATOR = '-'
private const val PACKAGE_SEPARATOR = '.'

// :design-system-sample-app:app-android → io.github.nakulov.uidesign.sample.app.android.
internal fun Project.createNamespace(): String {
    return SampleBuild.GROUP + PACKAGE_SEPARATOR + name.replace(WORD_SEPARATOR, PACKAGE_SEPARATOR)
}
```

- [x] 7. `build-logic/convention/src/main/kotlin/uidesign.sample.checks.gradle.kts`:

```kotlin
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import io.github.nakulov.uidesign.buildlogic.libs
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Проверки модуля сэмпла: detekt с правилами стандарта, Strata и проекта, тесты на JUnit Platform, покрытие.
// Применяют uidesign.sample.library, uidesign.sample.android и uidesign.sample.desktop — после плагина Kotlin.
// Порог покрытия задаёт модуль в `standards { coverageMinBound }`.
plugins {
    id(/* id = */ "standards.kotlin")
}

dependencies {
    "detektPlugins"(libs.strata.detekt)
}

// Правила проекта поверх стандарта: имена @Composable с заглавной.
extensions.configure<DetektExtension> {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }

// Код, созданный при сборке, никто не правит: стандарт проверяет только написанный.
tasks.withType<Detekt>()
    .configureEach {
        exclude { element ->
            val file = element.file
            "/build/generated/" in file.invariantSeparatorsPath
        }
    }

// Android lint читает папку созданного кода, но KSP не ждёт: без порядка он падает, если KSP в этот момент её
// переписывает.
tasks.named { name -> name.startsWith(prefix = "lintAnalyze") }
    .configureEach {
        mustRunAfter(tasks.named { name -> name.startsWith(prefix = "ksp") })
    }

extensions.configure<KoverProjectExtension> {
    currentProject {
        sources {
            // Java в модулях нет: её создаёт только Dagger.
            excludeJava = true
        }
    }
    reports {
        filters {
            excludes {
                // Отступление от KT-TEST-7 (docs/project/deviations.md): тесты на созданный код не пишем.
                // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана и по @StrataApp.
                classes(
                    "*EntryModule",
                    "*EntryModule\$*",
                    "*EntryBindings",
                    "*EntryBindings\$*",
                    "*EntryComponent",
                    "*EntryComponent\$*",
                    "*.StrataAppModule",
                    "*.StrataAppModule\$*",
                    "*StackComponent",
                    "*StackComponent\$*",
                    "*StackModules",
                    "io.github.nakulov.strata.dagger.index.*",
                )
            }
        }
    }
}
```

- [x] 8. `build-logic/convention/src/main/kotlin/uidesign.sample.library.gradle.kts`:

```kotlin
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.SampleBuild
import io.github.nakulov.uidesign.buildlogic.createNamespace
import io.github.nakulov.uidesign.buildlogic.libs

// Модуль экранов сэмпла: KMP с целями Android и десктоп, Compose, маршруты на kotlinx.serialization, экраны Strata
// на Dagger.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "org.jetbrains.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger")
    id(/* id = */ "uidesign.sample.checks")
}

kotlin {
    jvmToolchain(SampleBuild.JVM_VERSION)
    jvm(name = "desktop")
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        namespace = createNamespace()
        compileSdk {
            version = release(SampleBuild.ANDROID_COMPILE_SDK) {
                minorApiLevel = SampleBuild.ANDROID_COMPILE_SDK_MINOR
            }
        }
        minSdk = SampleBuild.ANDROID_MIN_SDK
    }
    sourceSets {
        // Спеки общего кода идут на JVM-цели (KT-NAME-12).
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit)
            implementation(libs.kotestkit.serialization)
            implementation(libs.mockk)
        }
    }
}
```

- [x] 9. Запустить `./gradlew -p build-logic :convention:assemble` — `BUILD SUCCESSFUL`
- [x] 10. Запустить `./gradlew -p build-logic :convention:check` — `BUILD SUCCESSFUL`
- [x] 11. Коммит: «Добавить convention-плагины сэмпла»

### Задача 2: корневая сборка настроена
- Создать: `gradle.properties` — параметры сборки
- Создать: `settings.gradle.kts` — репозитории и список модулей
- Создать: `build.gradle.kts` — загрузка плагинов

Тест: не применим — логики нет; проверка — запуск Gradle.

- [x] 1. `gradle.properties`:

```properties
# Android-сборке не хватает памяти демона по умолчанию.
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
org.gradle.caching=true
org.gradle.configuration-cache=true
```

- [x] 2. `settings.gradle.kts`:

```kotlin
pluginManagement {
    includeBuild(/* rootProject = */ "build-logic")
    // Блок не видит объявлений вне себя, поэтому ключи читаются и здесь, и в dependencyResolutionManagement.
    val gprUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
        .orNull
    val gprKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
        .orNull
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // standards.kotlin публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
            credentials {
                username = gprUser
                password = gprKey
            }
            // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
            content {
                includeGroup(/* group = */ "standards.kotlin")
                includeGroup(/* group = */ "io.github.nakulov.standards")
            }
        }
        // Плагины Strata — тоже только в GitHub Packages. Группы маркеров — по id плагинов.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroupAndSubgroups(/* groupPrefix = */ "io.github.nakulov.strata")
            }
        }
    }
}

plugins {
    // Версия строкой: каталог libs в блоке plugins настроек недоступен.
    id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    val gprUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
        .orNull
    val gprKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
        .orNull
    repositories {
        google()
        mavenCentral()
        // KotestKit публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/KotestKit")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroup(/* group = */ "io.github.nakulov")
            }
        }
        // Модули Strata — тоже только в GitHub Packages.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroup(/* group = */ "io.github.nakulov.strata")
            }
        }
    }
}

enableFeaturePreview(/* name = */ "TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "ui-design-system-compose"
```

- [x] 3. `build.gradle.kts`:

```kotlin
// Плагины загружаются один раз на всю сборку. Без этого блока каждый модуль загрузил бы их заново, и Kotlin
// предупредил бы: «The Kotlin Gradle plugin was loaded multiple times».
plugins {
    alias(libs.plugins.uidesign.sample.library) apply false
}
```

- [x] 4. Запустить `./gradlew help` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Настроить корневую сборку Gradle»

### Задача 3: правила проекта записаны
- Создать: `detekt-project.yml` — правила detekt проекта
- Создать: `docs/project/README.md` — оглавление правил проекта
- Создать: `docs/project/deviations.md` — отступления от банка

Тест: не применим — текст и настройка; `detekt-project.yml` проверит первый модуль в задаче 4.

- [x] 1. `detekt-project.yml`:

```yaml
naming:
  FunctionNaming: # KT-NAME-6; функции @Composable — с заглавной по соглашению Compose, docs/project/deviations.md
    ignoreAnnotated: ['Composable']
```

- [x] 2. `docs/project/README.md`:

```markdown
# Правила проекта

Дополняют банк знаний `engineering-standards`. Найди строку своей работы и прочитай её файл целиком.

| Делаешь | Читай | Запусти |
|---------|-------|---------|
| пишешь, правишь или проверяешь код Kotlin в модулях | [deviations.md](deviations.md) | `./gradlew :<модуль>:check` — до коммита |
| пишешь, правишь или проверяешь код Kotlin в `build-logic` | [deviations.md](deviations.md) | `./gradlew -p build-logic :convention:check` — до коммита; detekt здесь не подключён, стиль проверяет ревью |
```

- [x] 3. `docs/project/deviations.md`:

```markdown
# Отступления от банка знаний

Правила банка, от которых проект отступает осознанно. Остальные правила действуют целиком.

| Правило | Как у нас | Почему |
|---------|-----------|--------|
| `KT-NAME-6` | функции `@Composable`, которые рисуют UI, называются с заглавной буквы | соглашение Compose |
| `KT-TEST-7` | код, созданный Dagger и Strata, не входит в подсчёт покрытия | его никто не правит, тесты на него не пишем |
| `STRATA-SCREEN-2` | у экрана без своего кода нет класса `Screen`: его объявляет `createScreenEntry` в корне модуля | экран создаёт Strata, класс был бы пустым |
```

- [x] 4. Коммит: «Записать правила проекта»

### Приёмка
- [x] Запустить `./gradlew help` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: convention-плагины компилируются, корневая сборка их видит
- [x] Документация: `docs/project/` создана

## PR 2: десктоп-приложение показывает каталог
**Объём:** `catalog`, `app-desktop`, плагин десктопа, `settings.gradle.kts`, `.claude/settings.json`; 20 файлов

### Задача 4: экран каталога
- Изменить: `settings.gradle.kts` — подключить `catalog`
- Создать: `design-system-sample-app/catalog/` — экран каталога
- Создать: `design-system-sample-app/catalog/src/desktopTest/` — формат маршрута

Ниже `<catalog>` — `design-system-sample-app/catalog/src/commonMain/kotlin/io/github/nakulov/uidesign/sample/catalog`.

- [x] 1. Тест: маршрут каталога читается из сохранённого стека и пишется обратно под именем `catalog`.

`design-system-sample-app/catalog/src/desktopTest/kotlin/io/github/nakulov/uidesign/sample/catalog/main/router/CatalogRouteSpec.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CatalogRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом стеке: смена имени сбросила бы его.
    withJson(makeCatalogRouteJson()) {
        shouldDecodeTest<Route>(CATALOG_ROUTE_RESOURCE, CatalogRoute)
        shouldEncodeTest<Route>(CatalogRoute, CATALOG_ROUTE_RESOURCE)
    }
})
```

`CatalogRouteSpecData.kt` рядом со спекой:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CATALOG_ROUTE_RESOURCE = "route/catalog.json"

// Как в сохранённом стеке: маршрут — полиморфный Route, его имя — в поле type.
fun makeCatalogRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(CatalogRoute::class)
            }
        }
    }
}
```

`design-system-sample-app/catalog/src/desktopTest/resources/route/catalog.json`:

```json
{
  "type": "catalog"
}
```

- [x] 2. Минимальный код: модуль и экран.

В конец `settings.gradle.kts`, после пустой строки:

```kotlin
include(":design-system-sample-app:catalog")
```

`design-system-sample-app/catalog/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.uidesign.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.foundation)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 5
}
```

`<catalog>/CatalogEntry.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.uidesign.sample.catalog.main.router.CatalogRoute
import io.github.nakulov.uidesign.sample.catalog.main.view.CatalogView
import io.github.nakulov.uidesign.sample.catalog.main.viewmodel.CatalogViewModel

@ScreenEntry
internal val catalogEntry = createScreenEntry<CatalogRoute, CatalogView, CatalogViewModel>()
```

`<catalog>/main/feature/catalog/CatalogActor.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.feature.catalog

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.model.CatalogState

// Обработчиков нет, потому что нет действий.
internal class CatalogActor : Actor<CatalogAction, CatalogState, CatalogAction>()
```

`<catalog>/main/feature/catalog/CatalogFeature.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.feature.catalog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.model.CatalogState
import javax.inject.Inject

// Пустая: компонентов в каталоге пока нет, показывать и открывать нечего.
internal class CatalogFeature
@Inject constructor() :
    Feature<CatalogAction, CatalogState, CatalogAction, NoNavigation>(
        initialState = CatalogState,
        actor = CatalogActor(),
        reducer = { state, _ -> state },
    )
```

`<catalog>/main/feature/catalog/model/CatalogAction.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.model

import io.github.nakulov.strata.core.action.Action

// Действий нет: нажимать на пустом экране нечего.
internal sealed interface CatalogAction : Action
```

`<catalog>/main/feature/catalog/model/CatalogState.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.model

internal data object CatalogState
```

`<catalog>/main/router/CatalogRoute.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("catalog")
data object CatalogRoute : Route
```

`<catalog>/main/viewmodel/CatalogViewModel.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import io.github.nakulov.uidesign.sample.catalog.main.feature.catalog.CatalogFeature
import io.github.nakulov.uidesign.sample.catalog.main.view.model.CatalogViewState
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class CatalogViewModel
@Inject constructor(
    feature: CatalogFeature,
) : StrataViewModel<CatalogViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<CatalogViewState> = viewStateOf(feature) { _ -> CatalogViewState }

    override val actions: NoActions = NoActions
}
```

`<catalog>/main/view/CatalogView.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.view

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.uidesign.sample.catalog.main.view.model.CatalogViewState
import javax.inject.Inject

private const val EMPTY_TEXT = "Компонентов пока нет"

internal class CatalogView
@Inject constructor() : StrataView<CatalogViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: CatalogViewState, actions: NoActions) {
        BasicText(EMPTY_TEXT, Modifier.safeDrawingPadding())
    }
}
```

`<catalog>/main/view/model/CatalogViewState.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.catalog.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data object CatalogViewState : ViewState
```

- [x] 3. Запустить `./gradlew :design-system-sample-app:catalog:desktopTest --tests '*CatalogRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :design-system-sample-app:catalog:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Добавить экран каталога»

### Задача 5: десктоп-приложение
- Изменить: `settings.gradle.kts` — подключить `app-desktop`
- Создать: `build-logic/convention/src/main/kotlin/uidesign.sample.desktop.gradle.kts` — десктоп-приложение
- Создать: `design-system-sample-app/app-desktop/` — запуск на десктопе

Тест: не применим — в модуле только запуск и сборка графа, UI-тестов Compose в сэмпле нет (журнал груминга, секция 5).

Ниже `<desktop>` — `design-system-sample-app/app-desktop/src/main/kotlin/io/github/nakulov/uidesign/sample/app/desktop`.

- [x] 1. `build-logic/convention/src/main/kotlin/uidesign.sample.desktop.gradle.kts`:

```kotlin
import io.github.nakulov.uidesign.buildlogic.SampleBuild
import io.github.nakulov.uidesign.buildlogic.libs

// Десктоп-приложение сэмпла: Kotlin JVM, Compose Desktop, граф Dagger со всеми экранами. Главный класс задаёт модуль
// в `compose.desktop`.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    id(/* id = */ "uidesign.sample.checks")
}

kotlin {
    jvmToolchain(SampleBuild.JVM_VERSION)
}

dependencies {
    testImplementation(libs.kotestkit)
    testImplementation(libs.mockk)
}
```

- [x] 2. В `settings.gradle.kts` перед строкой `include(":design-system-sample-app:catalog")`:

```kotlin
include(":design-system-sample-app:app-desktop")
```

- [x] 3. `design-system-sample-app/app-desktop/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.uidesign.sample.desktop)
}

dependencies {
    implementation(projects.designSystemSampleApp.catalog)
    implementation(libs.strata.navigation.adaptive)
    implementation(libs.compose.ui)
    // Главный поток Compose Desktop — Swing: без этой зависимости нет Dispatchers.Main.
    implementation(libs.kotlinx.coroutines.swing)
}

val appPackage = "io.github.nakulov.uidesign.sample.app.desktop"
val mainClassName = "$appPackage.MainKt"

compose.desktop {
    application {
        mainClass = mainClassName
    }
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}

kover {
    reports {
        filters {
            excludes {
                // Точка входа: application { } держит поток до закрытия окна, в тестах её не вызвать.
                classes(
                    mainClassName,
                    "$mainClassName\$*",
                    "$appPackage.ComposableSingletons\$MainKt",
                )
            }
        }
    }
}
```

- [x] 4. Код приложения.

`<desktop>/AppComponent.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.app.desktop

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
internal interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>
}
```

`<desktop>/SampleApp.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.uidesign.sample.catalog.main.router.CatalogRoute

// Содержимое окна. Стек хранит окно.
@Composable
internal fun SampleApp(component: AppComponent) {
    val stack = rememberStack(component.getMainStack())
    val holder = rememberNavigationHolder(stack.screens, CatalogRoute)
    StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy()))
}
```

`<desktop>/Main.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.app.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

private const val WINDOW_TITLE = "UI Design Sample"

// Компонент — один на приложение, поэтому создаётся до окна.
fun main() {
    val component = DaggerAppComponent.create()
    application {
        Window(onCloseRequest = { exitApplication() }, title = WINDOW_TITLE) {
            SampleApp(component)
        }
    }
}
```

- [x] 5. Запустить `./gradlew -p build-logic :convention:check` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :design-system-sample-app:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит: «Добавить десктоп-приложение сэмпла»

### Задача 6: сборки не забирают фокус
- Изменить: `.claude/settings.json:1` — `JAVA_TOOL_OPTIONS`, как в android-arch

Тест: не применим — настройка Claude Code, логики нет.

- [x] 1. В `.claude/settings.json` первым ключом, перед `"enabledPlugins"`:

```json
  "env": {
    "JAVA_TOOL_OPTIONS": "-Dapple.awt.UIElement=true"
  },
```

- [x] 2. Коммит: «Не забирать фокус при сборке»

### Приёмка
- [x] Запустить `./gradlew -p build-logic :convention:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `./gradlew :design-system-sample-app:app-desktop:run` в фоне (сама команда не завершится, пока окно открыто) через 30 секунд работает без исключений в выводе; затем остановить её
- Окно, текст и закрытие проверяет пользователь — «После завершения»

## PR 3: Android-приложение показывает каталог
**Объём:** `launch`, `app-android`, плагин Android, `settings.gradle.kts`; ≈ 15 файлов

### Задача 7: экран запуска
- Изменить: `settings.gradle.kts` — подключить `launch`
- Создать: `design-system-sample-app/launch/` — фича, ViewModel и View для `LaunchActivity`

Тест: не применим — логики нет, View только показывает стек; `LaunchViewSpec` снят на груминге (секция 5).

Ниже `<launch>` — `design-system-sample-app/launch/src/commonMain/kotlin/io/github/nakulov/uidesign/sample/launch/main`.

- [x] 1. В конец `settings.gradle.kts`:

```kotlin
include(":design-system-sample-app:launch")
```

- [x] 2. `design-system-sample-app/launch/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.uidesign.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Базовые классы частей — в API модуля: приложение называет их в своей Activity.
            api(libs.strata.screen)
            implementation(libs.compose.foundation)
        }
    }
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
```

- [x] 3. Код экрана.

`<launch>/feature/launch/LaunchActor.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.feature.launch

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.uidesign.sample.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.uidesign.sample.launch.main.feature.launch.model.LaunchState

// Обработчиков нет, потому что нет действий.
internal class LaunchActor : Actor<LaunchAction, LaunchState, LaunchAction>()
```

`<launch>/feature/launch/LaunchFeature.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.feature.launch

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.uidesign.sample.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.uidesign.sample.launch.main.feature.launch.model.LaunchState
import javax.inject.Inject

// Пустая: своей логики у Activity нет, всё содержимое — на экранах стека.
class LaunchFeature
@Inject constructor() :
    Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
        initialState = LaunchState,
        actor = LaunchActor(),
        reducer = { state, _ -> state },
    )
```

`<launch>/feature/launch/model/LaunchAction.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.feature.launch.model

import io.github.nakulov.strata.core.action.Action

// Действий нет: Activity только открывает стек экранов.
sealed interface LaunchAction : Action
```

`<launch>/feature/launch/model/LaunchState.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.feature.launch.model

data object LaunchState
```

`<launch>/viewmodel/LaunchViewModel.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import io.github.nakulov.uidesign.sample.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.uidesign.sample.launch.main.view.model.LaunchViewState
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class LaunchViewModel
@Inject constructor(
    feature: LaunchFeature,
) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<LaunchViewState> = viewStateOf(feature) { _ -> LaunchViewState }

    override val actions: NoActions = NoActions
}
```

`<launch>/view/LaunchView.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.uidesign.sample.launch.main.view.model.LaunchViewState
import javax.inject.Inject

// Рисует только стек: всё содержимое — на экранах.
class LaunchView
@Inject constructor(
    private val stack: StackSlot,
) : StrataView<LaunchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: LaunchViewState, actions: NoActions) {
        stack.Content(Modifier.fillMaxSize())
    }
}
```

`<launch>/view/model/LaunchViewState.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.launch.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

data object LaunchViewState : ViewState
```

- [x] 4. Запустить `./gradlew :design-system-sample-app:launch:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Добавить экран запуска»

### Задача 8: Android-приложение
- Изменить: `settings.gradle.kts` — подключить `app-android`
- Создать: `build-logic/convention/src/main/kotlin/uidesign.sample.android.gradle.kts` — Android-приложение
- Создать: `design-system-sample-app/app-android/` — запуск на Android

Тест: не применим — в модуле только запуск и сборка графа, UI-тестов Compose в сэмпле нет (журнал груминга, секция 5).

Ниже `<android>` — `design-system-sample-app/app-android/src/main/kotlin/io/github/nakulov/uidesign/sample/app/android`.

- [ ] 1. `build-logic/convention/src/main/kotlin/uidesign.sample.android.gradle.kts`:

```kotlin
import io.github.nakulov.uidesign.buildlogic.SampleBuild
import io.github.nakulov.uidesign.buildlogic.createNamespace
import io.github.nakulov.uidesign.buildlogic.libs

// Android-приложение сэмпла: Compose и граф Dagger со всеми экранами. Kotlin встроен в AGP 9, отдельный плагин Kotlin
// не применяется.
plugins {
    id(/* id = */ "com.android.application")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    id(/* id = */ "uidesign.sample.checks")
}

android {
    namespace = createNamespace()
    compileSdk {
        version = release(SampleBuild.ANDROID_COMPILE_SDK) {
            minorApiLevel = SampleBuild.ANDROID_COMPILE_SDK_MINOR
        }
    }
    defaultConfig {
        applicationId = createNamespace()
        minSdk = SampleBuild.ANDROID_MIN_SDK
        targetSdk = SampleBuild.ANDROID_TARGET_SDK
    }
}

kotlin {
    jvmToolchain(SampleBuild.JVM_VERSION)
}

dependencies {
    testImplementation(libs.kotestkit)
    testImplementation(libs.mockk)
}
```

- [ ] 2. В `settings.gradle.kts` перед строкой `include(":design-system-sample-app:app-desktop")`:

```kotlin
include(":design-system-sample-app:app-android")
```

- [ ] 3. `design-system-sample-app/app-android/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.uidesign.sample.android)
}

dependencies {
    implementation(projects.designSystemSampleApp.catalog)
    implementation(projects.designSystemSampleApp.launch)
    implementation(libs.strata.navigation.adaptive)
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
```

- [ ] 4. Манифест и код приложения.

`design-system-sample-app/app-android/src/main/AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Без панели темы: всё содержимое окна рисует Compose. -->
    <application
        android:name=".SampleApplication"
        android:label="UI Design Sample"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".LaunchActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

`<android>/AppComponent.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.app.android

import dagger.Component
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component(modules = [StrataAppModule::class])
internal interface AppComponent {

    fun getActivityFactories(): ActivityFactories
}
```

`<android>/SampleApplication.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.app.android

import android.app.Application
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.InjectedApplication

// Граф — один на приложение, поэтому живёт здесь, а не в Activity: её пересоздаёт поворот.
internal class SampleApplication :
    Application(),
    InjectedApplication {

    override val activityFactories: ActivityFactories by lazy {
        DaggerAppComponent.create()
            .getActivityFactories()
    }
}
```

`<android>/LaunchActivity.kt`:

```kotlin
package io.github.nakulov.uidesign.sample.app.android

import androidx.compose.runtime.Composable
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.uidesign.sample.catalog.main.router.CatalogRoute
import io.github.nakulov.uidesign.sample.launch.main.view.LaunchView
import io.github.nakulov.uidesign.sample.launch.main.view.model.LaunchViewState
import io.github.nakulov.uidesign.sample.launch.main.viewmodel.LaunchViewModel

// Только открывает стек: все части, как и экраны, создаёт Dagger.
@ActivityEntry
internal class LaunchActivity :
    InjectedActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchView, LaunchViewModel>(
        viewModelClass = LaunchViewModel::class,
    ) {

    override val startRoute: Route = CatalogRoute

    @Composable
    override fun createSceneStrategies(): List<SceneStrategy<Route>> {
        return listOf(rememberListDetailStrategy())
    }
}
```

- [ ] 5. Запустить `./gradlew -p build-logic :convention:check` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :design-system-sample-app:app-android:check` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит: «Добавить Android-приложение сэмпла»

### Приёмка
- [ ] Запустить `./gradlew -p build-logic :convention:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: на запущенном эмуляторе `./gradlew :design-system-sample-app:app-android:installDebug` пишет `Installed on 1 device.`, `adb shell am start -W -n io.github.nakulov.uidesign.sample.app.android/.LaunchActivity` пишет `Status: ok`; эмулятора нет — сообщить пользователю
- [ ] Критерии цели из «Обзора» — по пунктам; окно десктопа и поворот на Android проверяет пользователь — «После завершения»

## Открыто
- Нет

## После завершения
- Ручная проверка, десктоп: `./gradlew :design-system-sample-app:app-desktop:run` → окно «UI Design Sample» с текстом «Компонентов пока нет»; закрыть окно → приложение завершилось
- Ручная проверка, Android: открыть «UI Design Sample» на эмуляторе → текст виден ниже статус-бара; повернуть → текст на месте, приложение не упало
- В engineering-standards поправить правила: KT-TEST-7 — исключать созданный код, STRATA-SCREEN-2 — экраны на Dagger без класса `Screen`
