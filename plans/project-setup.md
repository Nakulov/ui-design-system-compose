# Проект собирается в CI для Android и десктопа

**Цель:** репозиторий собирается под Android и десктоп локально и в задании `check`, а правила проекта говорят, как добавить модуль и компонент.
**Архитектура:** набор convention-плагинов в `build-logic` (`includeBuild`), общий каталог версий, в модулях — только алиасы. Каждый компонент — свой модуль на сборном `uidesign.component`; первый модуль — пустой `uidesign-compose-core` на `uidesign.library`.
**Стек:** Gradle 9.8.2, Kotlin 2.4.21 (KMP), Compose Multiplatform 1.13.0, AGP 9.4.1, JVM 21, `standards.kotlin` 2.0.0, KotestKit 2.3.1, mockk 1.14.9, GitHub Actions.

---

## Ограничения
- Не трогать: `.editorconfig`, `.github/ISSUE_TEMPLATE/`, `.github/pull_request_template.md`, `.claude/settings.json`, блок `engineering-standards` в `.gitignore` — файлы стандарта, их сверяет `task setup`
- Версии Kotlin, Compose, AGP, Gradle и SDK — как в `ui-design-system/kotlin/gradle/libs.versions.toml`; модели — `0.1.1-dev.165` (журнал груминга, секция 2)
- JVM 21: классы `uidesign-models-desktop` и `uidesign-renderers-desktop` `0.1.1-dev.165` собраны под Java 21 (версия байт-кода 65) — согласовано в плане, 2026-12-28
- В `build.gradle.kts` модулей плагины и зависимости — только алиасами каталога (журнал груминга, «Решения по сборке»)
- Имя задания CI — `check`: его ищет `task setup`
- Отступление: `KT-NAME-6` — функции `@Composable` с заглавной буквы, соглашение Compose — согласовано: журнал груминга, 2026-12-28

## Обзор
- Что реализуется: сборка Gradle с convention-плагинами, пустой модуль `uidesign-compose-core`, CI, `README.md` и `docs/project/`
- Какую проблему решает, что даёт: появляется место для компонентов и проверка PR, которую можно сделать обязательной
- Как встраивается: репозиторий пуст, кроме файлов стандарта; модели и интерфейс отрисовки приходят артефактами из `ui-design-system`
- Критерии цели:
  - `./gradlew build` проходит для Android и десктопа локально и в задании `check`
  - `./gradlew publishToMavenLocal` собирает публикацию `uidesign-compose-core`
  - модуль компонента подключается одним алиасом `uidesign.component`
  - `README.md` говорит, что это за библиотека и как её собрать
  - `docs/project/` отвечает: откуда знания о компоненте, что делать при расхождении, когда компонент готов

## Контекст
- Задействованные файлы: кода в репозитории нет, все файлы новые
- Паттерны: `android-arch/build-logic/convention/` — скриптовые convention-плагины, маркеры плагинов, `Libs.kt`; `ui-design-system/kotlin/` — версии, `abiValidation()`; `ui-design-system/.github/workflows/check.yml` — задание `check` с `GITHUB_TOKEN`
- Зависимости: `standards.kotlin`, KotestKit и модели — в GitHub Packages, нужны `gpr.user` и `gpr.key` в `~/.gradle/gradle.properties`
- Проверено сборкой во временной копии (2026-12-28): состояние после PR 1 — `build`; итоговое — `build` и `publishToMavenLocal`; пробный модуль на `uidesign.component` с `@Composable`-функцией и тестом, который загружает класс моделей

## Структура файлов
Карта пакетов `build-logic/convention`:
- `io.github.nakulov.uidesign.buildlogic` — доступ скриптовых плагинов к каталогу версий
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Сборка модуля под Android и десктоп (PR 1):
- Создать: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` — запуск Gradle 9.8.2
- Создать: `gradle/gradle-daemon-jvm.properties` — JVM демона
- Создать: `gradle.properties` — параметры сборки
- Создать: `gradle/libs.versions.toml` — каталог версий
- Создать: `settings.gradle.kts` — репозитории и список модулей
- Создать: `build-logic/settings.gradle.kts` — репозитории и каталог для `build-logic`
- Создать: `build-logic/convention/build.gradle.kts` — зависимости convention-плагинов
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/Libs.kt` — вход: `Project.libs: LibrariesForLibs`
- Создать: `build-logic/convention/src/main/kotlin/uidesign.multiplatform.gradle.kts` — KMP-модуль
- Создать: `detekt-project.yml` — правила detekt проекта
- Создать: `uidesign-compose-core/build.gradle.kts` — модуль общего кода
- Создать: `.github/workflows/check.yml` — проверка PR

Публикуемые модули (PR 2):
- Создать: `build-logic/convention/src/main/kotlin/uidesign.publishing.gradle.kts` — публикация
- Создать: `build-logic/convention/src/main/kotlin/uidesign.library.gradle.kts` — публикуемый модуль без Compose
- Создать: `build-logic/convention/src/main/kotlin/uidesign.compose.gradle.kts` — Compose в модуле
- Создать: `build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts` — модуль компонента
- Создать: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — эталон ABI, порождённые
- Изменить: `gradle/libs.versions.toml`, `settings.gradle.kts`, `build-logic/convention/build.gradle.kts`, `uidesign-compose-core/build.gradle.kts`, `.github/workflows/check.yml` — подключение новых плагинов

Правила проекта (PR 3):
- Создать: `docs/project/README.md` — оглавление правил
- Создать: `docs/project/modules.md` — как добавить модуль
- Создать: `docs/project/components.md` — как сделать компонент
- Создать: `README.md` — что за библиотека и как собрать

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — набор convention-плагинов со сборным `uidesign.component`
- Решения:
  - три PR вместо двух — сборка с CI одним PR вышла бы ≈ 22 файла при лимите 20 (изменено при плане)
  - пакет Android-модуля считается из имени: `uidesign-compose-scroll-list` → `io.github.nakulov.uidesign.compose.scrolllist` — без ручной строки в каждом модуле
  - доступ CI к пакетам — `GITHUB_TOKEN` с `packages: read`, как в `ui-design-system`
- Как вписывается в систему: группа и имена артефактов — `io.github.nakulov:uidesign-compose-<имя>`, рядом с `uidesign-models` и `uidesign-renderers`
- Обратная совместимость: не нужна — опубликованных версий нет
- Запасной: секрет `GPR_KEY`, как в `android-arch`, — переходим, если `GITHUB_TOKEN` не читает пакеты другого репозитория
- Отклонено: один плагин `uidesign.library` на всё — для витрины общую часть пришлось бы выделять; JVM 17 — модели собраны под Java 21, их классы не загрузятся

## Технические детали
- `updateKotlinAbi` запускается отдельной командой, не вместе с `build`: Gradle отклоняет такой запуск — `checkKotlinAbi` читает вывод `updateKotlinAbi` без объявленной зависимости
- Эталон ABI пустого модуля — два пустых файла; они нужны: без них падает `checkKotlinAbi`
- После #1 `uidesign.component` не применяет ни один модуль (временный из задачи 5 удаляется): CI впервые скачает `uidesign-renderers` на `Container`

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: пустой модуль собирается в CI под Android и десктоп
  - [x] Задача 1: Gradle запускается из репозитория
  - [x] Задача 2: модуль `uidesign-compose-core` собирается под Android и десктоп
  - [x] Задача 3: PR проверяет задание `check`
  - [x] Приёмка
- PR 2: модули библиотеки подключаются готовыми convention-плагинами
  - [x] Задача 4: `uidesign-compose-core` — публикуемый модуль с эталоном ABI
  - [x] Задача 5: плагин `uidesign.component` для модулей компонентов
  - [x] Задача 6: CI проверяет публикацию
  - [x] Приёмка
- PR 3: правила проекта говорят, как добавить компонент
  - [x] Задача 7: правила проекта в `docs/project/`
  - [x] Задача 8: `README.md`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- включить обязательную проверку `check`
- проверить команду скачивания исходников моделей с правом `read:packages`

## PR 1: пустой модуль собирается в CI под Android и десктоп
**Объём:** сборка Gradle, `build-logic`, `uidesign-compose-core`, `check.yml`; ≈ 15 файлов

### Задача 1: Gradle запускается из репозитория
- Создать: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties` — копии из `ui-design-system/kotlin`, та же версия Gradle

Тест: не применим — готовые файлы Gradle без нашей логики. Проверки языка: не применимы — кода Kotlin нет. Команды — из корня рабочей копии.

- [x] 1. Создать папку: `mkdir -p gradle/wrapper`
- [x] 2. Скопировать скрипты: `cp -p /Users/nakulov/projects/ui-design-system/kotlin/gradlew /Users/nakulov/projects/ui-design-system/kotlin/gradlew.bat .`
- [x] 3. Скопировать wrapper: `cp /Users/nakulov/projects/ui-design-system/kotlin/gradle/wrapper/gradle-wrapper.jar /Users/nakulov/projects/ui-design-system/kotlin/gradle/wrapper/gradle-wrapper.properties gradle/wrapper/`
- [x] 4. Скопировать JVM демона: `cp /Users/nakulov/projects/ui-design-system/kotlin/gradle/gradle-daemon-jvm.properties gradle/`
- [x] 5. Запустить `./gradlew --version` — в выводе `Gradle 9.8.2`
- [x] 6. Коммит

### Задача 2: модуль `uidesign-compose-core` собирается под Android и десктоп
- Создать: `gradle.properties`, `gradle/libs.versions.toml`, `settings.gradle.kts` — корень сборки
- Создать: `build-logic/settings.gradle.kts`, `build-logic/convention/build.gradle.kts`, `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/Libs.kt`, `build-logic/convention/src/main/kotlin/uidesign.multiplatform.gradle.kts` — convention-плагин
- Создать: `detekt-project.yml` — правила detekt проекта
- Создать: `uidesign-compose-core/build.gradle.kts` — модуль

Тест: не применим — настройка сборки, её проверяет сама сборка.

- [x] 1. Создать `gradle.properties`:
  ```properties
  # Локальная сборка — младше любой опубликованной версии; номер выпуска придёт через -Pversion.
  version=0.0.0-SNAPSHOT
  # Android-сборке не хватает памяти демона по умолчанию.
  org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
  org.gradle.parallel=true
  org.gradle.caching=true
  org.gradle.configuration-cache=true
  ```
- [x] 2. Создать `gradle/libs.versions.toml`:
  ```toml
  # Каталог версий сборки и build-logic. Kotlin, Compose, AGP и SDK — как у моделей (ui-design-system,
  # kotlin/gradle/libs.versions.toml): обновляются вместе с ними.
  [versions]
  kotlin = "2.4.21"
  agp = "9.4.1"
  # Compose UI 1.13 требует compileSdk не ниже 37.1.
  android-compileSdk = "37"
  android-compileSdkMinor = "1"
  android-minSdk = "24"
  # Модели собраны под Java 21: на JVM ниже их классы не загрузятся.
  jvm = "21"
  standards = "2.0.0"
  # Версия detekt-gradle-plugin — как в зависимостях standards.
  detekt = "2.0.0-alpha.6"
  kotestkit = "2.3.1"
  mockk = "1.14.9"

  [libraries]
  detekt-gradle-plugin = { module = "dev.detekt:detekt-gradle-plugin", version.ref = "detekt" }
  kotestkit = { module = "io.github.nakulov:kotestkit", version.ref = "kotestkit" }
  mockk = { module = "io.mockk:mockk", version.ref = "mockk" }

  [plugins]
  android-kotlin-multiplatform-library = { id = "com.android.kotlin.multiplatform.library", version.ref = "agp" }
  kotlin-multiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
  standards-kotlin = { id = "standards.kotlin", version.ref = "standards" }

  # Плагины build-logic: версии нет — их даёт includeBuild("build-logic").
  uidesign-multiplatform = { id = "uidesign.multiplatform" }
  ```
- [x] 3. Создать `settings.gradle.kts`:
  ```kotlin
  pluginManagement {
      includeBuild(/* rootProject = */ "build-logic")
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
          // standards.kotlin публикуется только в GitHub Packages: без gpr.user и gpr.key не скачать.
          maven {
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
              credentials {
                  username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                      .orNull
                  password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                      .orNull
              }
              // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
              content {
                  includeGroup(/* group = */ "standards.kotlin")
                  includeGroup(/* group = */ "io.github.nakulov.standards")
              }
          }
      }
  }

  plugins {
      // Версия строкой: каталог libs в блоке plugins файла settings недоступен.
      id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
  }

  dependencyResolutionManagement {
      repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
      val packagesUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
          .orNull
      val packagesKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
          .orNull
      val packagesGroup = "io\\.github\\.nakulov"
      repositories {
          google()
          mavenCentral()
          // KotestKit публикуется только в GitHub Packages.
          maven {
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/KotestKit")
              credentials {
                  username = packagesUser
                  password = packagesKey
              }
              content {
                  includeModuleByRegex(packagesGroup, /* moduleNameRegex = */ "kotestkit.*")
              }
          }
      }
  }

  rootProject.name = "ui-design-system-compose"

  include(":uidesign-compose-core")
  ```
- [x] 4. Создать `build-logic/settings.gradle.kts`:
  ```kotlin
  dependencyResolutionManagement {
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
          // standards.kotlin публикуется только в GitHub Packages: без gpr.user и gpr.key не скачать.
          maven {
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
              credentials {
                  username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                      .orNull
                  password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                      .orNull
              }
              // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
              content {
                  includeGroup(/* group = */ "standards.kotlin")
                  includeGroup(/* group = */ "io.github.nakulov.standards")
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
- [x] 5. Создать `build-logic/convention/build.gradle.kts`:
  ```kotlin
  plugins {
      `kotlin-dsl`
  }

  dependencies {
      // Скрипты подключают плагины по id без версии: классы и версии даёт build-logic.
      implementation(libs.plugins.android.kotlin.multiplatform.library.toMarker())
      implementation(libs.plugins.kotlin.multiplatform.toMarker())
      implementation(libs.plugins.standards.kotlin.toMarker())
      // detekt применяет standards.kotlin; класс DetektExtension нужен для `detekt { }` в uidesign.multiplatform.
      implementation(libs.detekt.gradle.plugin)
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
      "${plugin.pluginId}:${plugin.pluginId}.gradle.plugin:${plugin.version.requiredVersion}"
  }
  ```
- [x] 6. Создать `build-logic/convention/src/main/kotlin/io/github/nakulov/uidesign/buildlogic/Libs.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.buildlogic

  import org.gradle.accessors.dm.LibrariesForLibs
  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.the

  // Скриптовым плагинам Gradle не генерирует accessor `libs`, как build.gradle.kts модуля: каталог — по его типу.
  internal val Project.libs: LibrariesForLibs
      get() = the<LibrariesForLibs>()
  ```
- [x] 7. Создать `build-logic/convention/src/main/kotlin/uidesign.multiplatform.gradle.kts`:
  ```kotlin
  import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
  import io.github.nakulov.uidesign.buildlogic.libs

  // KMP-модуль библиотеки: цели Android и десктоп, тесты Kotest на JUnit Platform, detekt с правилами проекта
  // (detekt-project.yml). Порог покрытия `standards { coverageMinBound }` задаёт модуль (KT-TEST-7).
  plugins {
      id(/* id = */ "org.jetbrains.kotlin.multiplatform")
      id(/* id = */ "com.android.kotlin.multiplatform.library")
      id(/* id = */ "standards.kotlin")
  }

  // Пакет модуля: uidesign-compose-scroll-list → io.github.nakulov.uidesign.compose.scrolllist (KT-NAME-2).
  val packageSuffix = name.removePrefix(prefix = "uidesign-compose-")
      .replace(oldValue = "-", newValue = "")

  kotlin {
      val jvmVersion = libs.versions.jvm.get()
          .toInt()
      jvmToolchain(jvmVersion)
      jvm(name = "desktop")
      extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
          namespace = "io.github.nakulov.uidesign.compose.$packageSuffix"
          compileSdk {
              val apiLevel = libs.versions.android.compileSdk.get()
                  .toInt()
              version = release(apiLevel) {
                  minorApiLevel = libs.versions.android.compileSdkMinor.get()
                      .toInt()
              }
          }
          minSdk = libs.versions.android.minSdk.get()
              .toInt()
          // commonTest идёт и на Android JVM: код androidMain выполняется в тестах и входит в порог покрытия.
          withHostTest {
              // Неподменённый вызов Android API в тесте падает, а не возвращает молча null или 0.
              isReturnDefaultValues = false
          }
      }
      sourceSets {
          commonTest.dependencies {
              implementation(libs.kotestkit)
              implementation(libs.mockk)
          }
      }
  }

  // Kotest — на JUnit Platform: и тесты десктопа, и host-тесты Android.
  tasks.withType<Test>()
      .configureEach {
          useJUnitPlatform()
      }

  // Правила проекта поверх стандарта: имена @Composable с заглавной буквы.
  detekt {
      config.from(rootProject.file(/* path = */ "detekt-project.yml"))
  }
  ```
- [x] 8. Создать `detekt-project.yml`:
  ```yaml
  # Правила detekt проекта — поверх конфига стандарта.
  naming:
    FunctionNaming: # Отступление от KT-NAME-6: функции @Composable — с заглавной буквы по соглашению Compose
      ignoreAnnotated: ['Composable']
  ```
- [x] 9. Создать `uidesign-compose-core/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.uidesign.multiplatform)
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
- [x] 10. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 11. Запустить `./gradlew build` — `BUILD SUCCESSFUL`, в выводе есть `:uidesign-compose-core:bundleAndroidMainAar` и `:uidesign-compose-core:desktopJar`
- [x] 12. Коммит

### Задача 3: PR проверяет задание `check`
- Создать: `.github/workflows/check.yml` — проверка PR в `dev` и `long/**`

Тест: не применим — workflow проверяется прогоном в PR блока. Проверки языка: не применимы.

- [x] 1. Создать `.github/workflows/check.yml`:
  ```yaml
  name: check

  on:
    pull_request:
      branches: [dev, 'long/**']
    push:
      branches: [dev]

  permissions:
    contents: read
    # standards.kotlin, KotestKit и модели — из GitHub Packages.
    packages: read

  jobs:
    # Обязательная проверка PR: имя задания ищет task setup стандарта, не переименовывать.
    check:
      runs-on: ubuntu-latest
      steps:
        - uses: actions/checkout@v7
        - uses: actions/setup-java@v6
          with:
            distribution: corretto
            java-version: 21
        - uses: gradle/actions/setup-gradle@v6
        - name: Учётные данные GitHub Packages
          # На чистом раннере ~/.gradle/gradle.properties ещё нет.
          run: |
            mkdir -p ~/.gradle
            printf 'gpr.user=%s\ngpr.key=%s\n' "$GPR_USER" "$GPR_KEY" >> ~/.gradle/gradle.properties
          env:
            GPR_USER: ${{ github.actor }}
            GPR_KEY: ${{ secrets.GITHUB_TOKEN }}
        - name: Сборка и тесты
          run: ./gradlew build
  ```
- [x] 2. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — код выхода 0, `BUILD SUCCESSFUL`
- [x] Пустой модуль собирается под Android и десктоп: есть `uidesign-compose-core/build/outputs/aar/` и `uidesign-compose-core/build/libs/`
- [x] Задание `check` в PR зелёное; ошибка 401 или 403 от `maven.pkg.github.com` — остановиться и предложить пользователю запасной вариант с `GPR_KEY` — ✋ вручную: не автоматизируется, проверяет человек

## PR 2: модули библиотеки подключаются готовыми convention-плагинами
**Объём:** четыре convention-плагина, эталон ABI, подключение; ≈ 11 файлов

### Задача 4: `uidesign-compose-core` — публикуемый модуль с эталоном ABI
- Создать: `build-logic/convention/src/main/kotlin/uidesign.publishing.gradle.kts` — публикация
- Создать: `build-logic/convention/src/main/kotlin/uidesign.library.gradle.kts` — публикуемый модуль без Compose
- Изменить: `gradle/libs.versions.toml` — алиас `uidesign-library`
- Изменить: `uidesign-compose-core/build.gradle.kts` — плагин `uidesign.library`
- Создать: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — порождённые

Тест: не применим — настройка сборки; эталон проверяет `checkKotlinAbi`.

- [x] 1. Создать `build-logic/convention/src/main/kotlin/uidesign.publishing.gradle.kts`:
  ```kotlin
  // Публикация модуля: группа, POM и репозиторий. Имя артефакта — имя модуля.
  plugins {
      `maven-publish`
  }

  group = "io.github.nakulov"

  publishing {
      publications.withType<MavenPublication>()
          .configureEach {
              pom {
                  name = project.name
                  url = "https://github.com/Nakulov/ui-design-system-compose"
              }
          }
      repositories {
          maven {
              name = "GitHubPackages"
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/ui-design-system-compose")
              // Логин и токен — свойства GitHubPackagesUsername и GitHubPackagesPassword, нужны только при publish.
              credentials(PasswordCredentials::class)
          }
      }
  }
  ```
- [x] 2. Создать `build-logic/convention/src/main/kotlin/uidesign.library.gradle.kts`:
  ```kotlin
  import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

  // Публикуемый модуль без Compose: KMP-модуль (uidesign.multiplatform), публикация (uidesign.publishing) и контроль
  // публичного API. Эталон — api/<цель>/<модуль>.api в git: изменение API видно в диффе PR.
  plugins {
      id(/* id = */ "uidesign.multiplatform")
      id(/* id = */ "uidesign.publishing")
  }

  kotlin {
      explicitApi()
      // DSL экспериментальный, без opt-in не компилируется. checkKotlinAbi в check валит сборку с устаревшим эталоном.
      @OptIn(ExperimentalAbiValidation::class)
      abiValidation()
  }
  ```
- [x] 3. В `gradle/libs.versions.toml` перед строкой `uidesign-multiplatform = …` добавить:
  ```toml
  uidesign-library = { id = "uidesign.library" }
  ```
- [x] 4. В `uidesign-compose-core/build.gradle.kts` заменить `alias(libs.plugins.uidesign.multiplatform)` на:
  ```kotlin
      alias(libs.plugins.uidesign.library)
  ```
- [x] 5. Запустить `./gradlew :uidesign-compose-core:checkKotlinAbi` — падает: `Expected file with ABI declarations 'uidesign-compose-core/api/desktop/uidesign-compose-core.api' does not exist`
- [x] 6. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` отдельной командой — `BUILD SUCCESSFUL`, созданы два пустых файла в `uidesign-compose-core/api/`
- [x] 7. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — вместе с файлами `api/`

### Задача 5: плагин `uidesign.component` для модулей компонентов
- Создать: `build-logic/convention/src/main/kotlin/uidesign.compose.gradle.kts` — Compose в модуле
- Создать: `build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts` — модуль компонента
- Изменить: `gradle/libs.versions.toml` — Compose, `uidesign-renderers`, алиас `uidesign-component`
- Изменить: `build-logic/convention/build.gradle.kts` — маркеры плагинов Compose
- Изменить: `settings.gradle.kts` — репозиторий моделей

Тест: не применим — настройка сборки; плагин и перевод имени модуля в пакет проверяет временный модуль (шаги 6–9).

- [x] 1. В `gradle/libs.versions.toml` добавить:
  - в `[versions]` после `kotlin = "2.4.21"`:
    ```toml
    compose-multiplatform = "1.13.0"
    ```
  - в `[versions]` после `mockk = "1.14.9"`:
    ```toml
    uidesign = "0.1.1-dev.165"
    ```
  - в `[libraries]` после `mockk = …`:
    ```toml
    uidesign-renderers = { module = "io.github.nakulov:uidesign-renderers", version.ref = "uidesign" }
    ```
  - в `[plugins]` перед `kotlin-multiplatform = …`:
    ```toml
    compose-multiplatform = { id = "org.jetbrains.compose", version.ref = "compose-multiplatform" }
    kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
    ```
  - в `[plugins]` перед `uidesign-library = …`:
    ```toml
    uidesign-component = { id = "uidesign.component" }
    ```
- [x] 2. В `build-logic/convention/build.gradle.kts` после строки с `libs.plugins.android.kotlin.multiplatform.library.toMarker()` добавить:
  ```kotlin
      implementation(libs.plugins.compose.multiplatform.toMarker())
      implementation(libs.plugins.kotlin.compose.toMarker())
  ```
- [x] 3. В `settings.gradle.kts` в `dependencyResolutionManagement { repositories { … } }` после блока `maven` с KotestKit добавить:
  ```kotlin
          // Модели и интерфейс отрисовки — GitHub Packages репозитория ui-design-system.
          maven {
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/ui-design-system")
              credentials {
                  username = packagesUser
                  password = packagesKey
              }
              content {
                  includeModuleByRegex(packagesGroup, /* moduleNameRegex = */ "uidesign-(models|renderers).*")
              }
          }
  ```
- [x] 4. Создать `build-logic/convention/src/main/kotlin/uidesign.compose.gradle.kts`:
  ```kotlin
  // Compose в модуле: компилятор Compose и Compose Multiplatform. uidesign.library Compose не включает.
  plugins {
      id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
      id(/* id = */ "org.jetbrains.compose")
  }
  ```
- [x] 5. Создать `build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts`:
  ```kotlin
  import io.github.nakulov.uidesign.buildlogic.libs

  // Модуль компонента: публикуемый модуль (uidesign.library) с Compose (uidesign.compose) и интерфейсом отрисовки.
  plugins {
      id(/* id = */ "uidesign.library")
      id(/* id = */ "uidesign.compose")
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // Модели, Modifier и интерфейс отрисовки — в публичных сигнатурах компонента.
              api(libs.uidesign.renderers)
          }
      }
  }
  ```
- [x] 6. Временный модуль — проверка плагина, в коммит не входит. Имя из двух слов проверяет и перевод имени в пакет.
  - `uidesign-compose-scroll-list/build.gradle.kts`:
    ```kotlin
    plugins {
        alias(libs.plugins.uidesign.component)
    }

    standards {
        coverageMinBound = 0
    }
    ```
  - `uidesign-compose-scroll-list/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/scrolllist/ScrollListProbe.kt`:
    ```kotlin
    package io.github.nakulov.uidesign.compose.scrolllist

    import androidx.compose.runtime.Composable
    import androidx.compose.ui.Modifier
    import io.github.nakulov.uidesign.components.scrolllist.ScrollList
    import io.github.nakulov.uidesign.core.component.ComponentRenderers
    import io.github.nakulov.uidesign.runtime.Interaction

    @Composable
    public fun ScrollListProbe(
        renderers: ComponentRenderers,
        component: ScrollList,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderers.ScrollList(
            component,
            Modifier,
            interactionConsumer,
        )
    }
    ```
  - в конец `settings.gradle.kts`: `include(":uidesign-compose-scroll-list")`
- [x] 7. Запустить `./gradlew :uidesign-compose-scroll-list:assemble :uidesign-compose-scroll-list:detektMainDesktop :uidesign-compose-scroll-list:detektMainAndroid` — `BUILD SUCCESSFUL`: модели скачались, модуль собран под Android и десктоп, имя `@Composable`-функции с заглавной буквы detekt пропускает
- [x] 8. Запустить `unzip -p uidesign-compose-scroll-list/build/outputs/aar/uidesign-compose-scroll-list.aar AndroidManifest.xml` — в выводе `package="io.github.nakulov.uidesign.compose.scrolllist"`
- [x] 9. Удалить временный модуль: `rm -r uidesign-compose-scroll-list` и строку `include(":uidesign-compose-scroll-list")` из `settings.gradle.kts`; `git status --short` — `uidesign-compose-scroll-list` в выводе нет
- [x] 10. Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] 11. Коммит

### Задача 6: CI проверяет публикацию
- Изменить: `.github/workflows/check.yml` — шаг после «Сборка и тесты»

Тест: не применим — workflow проверяется прогоном в PR блока. Проверки языка: не применимы.

- [x] 1. В конец `.github/workflows/check.yml` добавить:
  ```yaml
        # В сеть не уходит: проверяет, что POM и метаданные KMP собираются для каждого модуля.
        - name: Публикация в локальный репозиторий
          run: ./gradlew publishToMavenLocal
  ```
- [x] 2. Запустить `./gradlew publishToMavenLocal -Dmaven.repo.local="$PWD/build/m2"` — `BUILD SUCCESSFUL`, есть папки `uidesign-compose-core`, `uidesign-compose-core-android` и `uidesign-compose-core-desktop` в `build/m2/io/github/nakulov/`
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — код выхода 0, `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew publishToMavenLocal -Dmaven.repo.local="$PWD/build/m2"` — код выхода 0, `BUILD SUCCESSFUL`
- [x] Модуль компонента подключается одним алиасом `uidesign.component`: временный модуль собран (задача 5, шаги 6–8) и удалён
- [x] Задание `check` в PR зелёное — ✋ вручную: не автоматизируется, проверяет человек

## PR 3: правила проекта говорят, как добавить компонент
**Объём:** `docs/project/`, `README.md`; 4 файла

### Задача 7: правила проекта в `docs/project/`
- Создать: `docs/project/README.md` — оглавление
- Создать: `docs/project/modules.md` — модуль
- Создать: `docs/project/components.md` — компонент

Тест: не применим — текст. Проверки языка: не применимы.

- [x] 1. Создать `docs/project/README.md`:
  ```markdown
  # Правила проекта

  Дополняют банк знаний `engineering-standards`. Найди строку своей работы и прочитай её файл целиком.

  | Делаешь | Читай | Запусти |
  |---------|-------|---------|
  | добавляешь модуль | [modules.md](modules.md) | до коммита: `./gradlew build` — `BUILD SUCCESSFUL` |
  | делаешь или правишь компонент | [components.md](components.md) | до коммита: `./gradlew :<модуль>:check` — `BUILD SUCCESSFUL` |
  | меняешь публичный API модуля | — | после правки: `./gradlew :<модуль>:updateKotlinAbi` — отдельной командой, не вместе с `build` или `check` |
  ```
- [x] 2. Создать `docs/project/modules.md`:
  ````markdown
  # Модули

  Один компонент — один модуль. Общий код компонентов — в `uidesign-compose-core`.

  ## Имя и пакет

  - Модуль — `uidesign-compose-<имя>`, слова через дефис: `uidesign-compose-scroll-list`. Папка и артефакт называются так же.
  - Пакет — `io.github.nakulov.uidesign.compose.<имя>`, слова слитно (KT-NAME-2): `io.github.nakulov.uidesign.compose.scrolllist`. `namespace` Android считает из имени модуля `uidesign.multiplatform`.

  ## Какой плагин выбрать

  | Модуль | Плагин |
  |--------|--------|
  | компонент | `uidesign.component` |
  | публикуемый модуль без Compose | `uidesign.library` |

  Остальные плагины `build-logic` — части этих двух, модуль их напрямую не подключает:

  | Плагин | Что даёт |
  |--------|----------|
  | `uidesign.multiplatform` | цели Android и десктоп, тесты, detekt |
  | `uidesign.compose` | компилятор Compose и Compose Multiplatform |
  | `uidesign.publishing` | группа, POM, GitHub Packages |

  ## Как добавить

  1. `build.gradle.kts` модуля. Плагины и зависимости — только алиасами из `gradle/libs.versions.toml`:

     ```kotlin
     plugins {
         alias(libs.plugins.uidesign.component)
     }

     // Порог — замер (KT-TEST-7): поднимается, не снижается.
     standards {
         coverageMinBound = 100
     }
     ```

  2. `include(":uidesign-compose-<имя>")` в `settings.gradle.kts`.
  3. Эталон публичного API: `./gradlew :uidesign-compose-<имя>:updateKotlinAbi`. Файлы `api/` — в том же коммите, даже пустые: без них падает `checkKotlinAbi`.
  4. Строка в таблице модулей корневого `README.md`.

  ## Версии

  Kotlin, Compose, AGP и SDK — как в `kotlin/gradle/libs.versions.toml` репозитория `ui-design-system`: обновляются вместе с моделями. JVM — не ниже той, под которую собраны модели.
  ````
- [x] 3. Создать `docs/project/components.md`:
  ````markdown
  # Компоненты

  ## Откуда знания о компоненте

  | Что | Где |
  |-----|-----|
  | поля, значения по умолчанию | модель из `uidesign-models` |
  | назначение типа и поля | `@Documentation(description = …)` в модели |
  | поведение | `@Documentation(behavior = …)` у класса модели, у базового интерфейса `Component` и у типов полей: общее поведение описано в `Component`, `Layout`, `Event`, `Appearance` |
  | сигнатура функции | `ComponentRenderers` из `uidesign-renderers` |
  | вид | Figma: файл [PluginTest](https://www.figma.com/design/OcmhZW9KunFMsbpUN0DIN7/PluginTest), страница `Samples`, карточки `<Компонент>#<образец>` |

  ## Как открыть модель

  В IDE — перейти к классу модели и скачать исходники (Download Sources).

  В терминале — исходники лежат в `uidesign-models-desktop-<версия>-sources.jar`, версия — `uidesign` в `gradle/libs.versions.toml`. Токену `gh` нужно право `read:packages`: `gh auth refresh -s read:packages`.

  ```sh
  curl -fL --create-dirs -u "$(gh api user --jq .login):$(gh auth token)" -o build/models-sources.jar https://maven.pkg.github.com/Nakulov/ui-design-system/io/github/nakulov/uidesign-models-desktop/<версия>/uidesign-models-desktop-<версия>-sources.jar
  unzip -p build/models-sources.jar 'commonMain/io/github/nakulov/uidesign/components/container/Container.kt'
  ```

  ## Что делать при расхождении

  | Расхождение | Решение |
  |-------------|---------|
  | вид в Compose не такой, как в Figma | делаем как в Figma |
  | Figma расходится с описанием в аннотации | верно описание |
  | в Figma есть то, чего нет ни в модели, ни в описании | задача в [ui-design-system](https://github.com/Nakulov/ui-design-system/issues), в компонент не добавляем |

  ## Когда компонент готов

  - на каждый пункт «Поведения» есть тест;
  - компонент показан в витрине (витрина — #2);
  - вид сверен с Figma.

  ## Отступления от банка

  - `KT-NAME-6` — функции `@Composable` называются с заглавной буквы: `Container`, а не `container`. Причина: соглашение Compose, и так же названы функции `ComponentRenderers`. Проверка — `detekt-project.yml`.
  ````
- [x] 4. Коммит

### Задача 8: `README.md`
- Создать: `README.md` — что за библиотека и как собрать

Тест: не применим — текст. Проверки языка: не применимы.

- [x] 1. Создать `README.md`:
  ````markdown
  # ui-design-system-compose

  Компоненты дизайн-системы [ui-design-system](https://github.com/Nakulov/ui-design-system) на Compose Multiplatform для Android и десктопа. Модели компонентов приходят оттуда готовыми артефактами, здесь — их отрисовка.

  ## Модули

  | Модуль | Что в нём |
  |--------|-----------|
  | `uidesign-compose-core` | общий код компонентов |

  ## Сборка

  Нужны JDK 21 и токен GitHub с правом `read:packages`: плагин стандарта, KotestKit и модели лежат в GitHub Packages. Логин и токен — в `~/.gradle/gradle.properties`:

  ```properties
  gpr.user=<логин GitHub>
  gpr.key=<токен>
  ```

  ```sh
  ./gradlew build
  ```

  ## Где что искать

  | Что | Где |
  |-----|-----|
  | Правила проекта и команды | [docs/project/README.md](docs/project/README.md) |
  | Как добавить модуль | [docs/project/modules.md](docs/project/modules.md) |
  | Как сделать компонент | [docs/project/components.md](docs/project/components.md) |
  | Контракты и модели | [ui-design-system](https://github.com/Nakulov/ui-design-system) |
  | Задачи | [GitHub Issues](https://github.com/Nakulov/ui-design-system-compose/issues) |

  ## Процесс

  Работаем по стандарту [engineering-standards](https://github.com/Nakulov/engineering-standards): груминг → план → выполнение → PR в `dev`. Его скиллы подключены плагином в `.claude/settings.json`.
  ````
- [x] 2. Коммит

### Приёмка
- [ ] Запустить `ls README.md docs/project/README.md docs/project/modules.md docs/project/components.md` — код выхода 0, все четыре файла на месте
- [ ] Запустить `./gradlew build` — код выхода 0, `BUILD SUCCESSFUL`
- [ ] Имена плагинов и модулей в `docs/project/` совпадают с `gradle/libs.versions.toml` и `build-logic/convention/src/main/kotlin/`
- [ ] Критерии цели из «Обзора» — по пунктам

## После завершения
- Обязательная проверка: после слияния в `dev`, когда на нём прошёл первый прогон `check`, запустить `task setup` в папке проекта → `check` становится обязательной проверкой PR
- Исходники моделей: `gh auth refresh -s read:packages`, затем команды из `docs/project/components.md` с версией `0.1.1-dev.165` → `unzip` печатает `Container.kt`. Команда `curl` при плане не проверена: у токена `gh` не было права `read:packages`; раскладка jar проверена
