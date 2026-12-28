# Модули

Один компонент — один модуль. Общий код компонентов — в `uidesign-compose-core`.

## Имя и пакет

- Модуль — `uidesign-compose-<имя>`, слова через дефис: `uidesign-compose-scroll-list`. Папка и артефакт называются так же.
- Пакет — `io.github.nakulov.uidesign.compose.<имя>`, слова слитно (KT-NAME-2): `io.github.nakulov.uidesign.compose.scrolllist`. `namespace` Android считает из имени модуля `uidesign.multiplatform`.

## Какой плагин выбрать

| Модуль | Плагин |
|--------|--------|
| компонент | `uidesign.component` |
| общий модуль с Compose | `uidesign.shared` |
| публикуемый модуль без Compose | `uidesign.library` |

`uidesign.component` — это `uidesign.shared` и `uidesign-compose-core`: коробку компонента модуль получает без своих зависимостей.

Остальные плагины `build-logic` — части этих трёх, модуль их напрямую не подключает:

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

## Отступления от банка

- `KT-NAME-12` — спеки, которым не нужен экран, лежат в `commonTest`, а не в `desktopTest`. Причина: из `commonTest` они выполняются и на Android JVM, а не только на десктопе. Спеки с `runComposeUiTest` — в `desktopTest`.
- `KT-KIT-3` — интерфейс с `@Composable`-функциями в тестах заменяет свой класс без логики, а не мок. Причина: `mockk` не умеет подменять `@Composable`-функции.
