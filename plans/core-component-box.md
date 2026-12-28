# Компоненты получают общую коробку из core

**Цель:** `uidesign-compose-core` рисует коробку любого компонента, а модуль компонента — только своё содержимое.
**Архитектура:** `core` состоит из частей (тема, отрисовка, размеры, оформление, нажатия, индикаторы) и готового корня `ComponentRoot`, собранного из них. Приложение оборачивает экран в `UiDesign(theme, renderers)` и отдаёт модель в `Render`. Общие настройки сборки — в новом плагине `uidesign.shared`.
**Стек:** Kotlin 2.4.21, Compose Multiplatform 1.13.0 (Android, десктоп), модели и `ComponentRenderers` 0.1.1-dev.165, KotestKit 2.3.1, mockk 1.14.9.

---

## Ограничения
- Не трогать: версии в `gradle/libs.versions.toml` — обновляются вместе с моделями (`docs/project/modules.md`, «Версии»).
- Не делаем `pinned` и раскладку `Container` — это #3 (журнал груминга).
- Без Material и своей ряби: вид нажатия — только из `appearance` модели (журнал груминга).
- В библиотеке нет алиасов цветов и типографики, шрифтов и готовых тем: их пишет приложение (журнал груминга).
- Код, нужный одному компоненту, в `core` не кладём (журнал груминга).
- Вид на Android автоматически не проверяем: тень, вырез и размытие сверяются глазами в витрине (#2).
- `testTag` по `id` — временно: своё поле для UI-тестов — Nakulov/ui-design-system#479.
- Отступление: `KT-NAME-12` — спеки без экрана лежат в `commonTest`, а не в `desktopTest`: так они выполняются и на Android JVM — согласовано: в плане, 2026-12-28
- Отступление: `KT-KIT-3` — интерфейс с `@Composable`-функциями в тестах заменяет свой класс без логики, а не мок: `mockk` не умеет подменять `@Composable`-функции — согласовано: в плане, 2026-12-28

## Обзор
- Что реализуется: обёртка `UiDesign`, `Render` и `RenderChild`, готовый корень `ComponentRoot` и его части, плагин `uidesign.shared`.
- Какую проблему решает, что даёт: `core` пуст, поэтому каждый модуль компонента писал бы размеры, отступы, оформление, нажатия и индикаторы сам. После плана это сделано один раз и доступно и компонентам проекта (`ComponentRenderers.Other`).
- Как встраивается: `uidesign.component` подключает `core` сам, модуль компонента вызывает `ComponentRoot`.
- Критерии цели:
  - модуль компонента одним вызовом получает коробку и рисует только содержимое;
  - на каждый случай из опытов груминга есть тест;
  - `./gradlew build` проходит.

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/build.gradle.kts` — модуль на `uidesign.library`, исходников нет
  - `build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts` — плагин компонента без `core`
  - `docs/project/modules.md`, `docs/project/components.md` — правила проекта
- Паттерны: в репозитории кода компонентов ещё нет, стиль — по банку знаний.
- Зависимости: `uidesign-renderers` (модели и `ComponentRenderers` с функцией-расширением `Render`), `compose-foundation`, для тестов — `compose-ui-test`.

## Структура файлов
Карта пакетов `uidesign-compose-core` (`io.github.nakulov.uidesign.compose.core`):
- корень — точки входа: обёртка приложения `UiDesign`, корень компонента `ComponentRoot`
- `theme` — тема приложения: цвета, стили текста
- `rendering` — отрисовка модели набором отрисовщиков приложения
- `layout` — размеры и отступы
- `appearance` — оформление по состоянию
- `event` — нажатия
- `indicator` — индикаторы у углов с вырезом
- Источник структуры: `COM-PKG` — в документации проекта структуры нет; имена зон приняты на груминге. Зависимости без циклов: `rendering → layout`, `appearance → theme`, `indicator → appearance, rendering`, корень → все.

Ниже `<core>` = `io/github/nakulov/uidesign/compose/core`; в задачах пути полные.

PR 1 — отвечает за тему приложения (15 файлов):
- Создать: `build-logic/convention/src/main/kotlin/uidesign.shared.gradle.kts` — сборка общего модуля с Compose
- Изменить: `gradle/libs.versions.toml:20,35` — библиотеки `compose-foundation`, `compose-ui-test`, плагин `uidesign-shared`
- Изменить: `uidesign-compose-core/build.gradle.kts:2` — плагин `uidesign.shared`
- Изменить: `docs/project/modules.md` — таблица плагинов, отступления `KT-NAME-12` и `KT-KIT-3`
- Создать: `commonMain/<core>/theme/ComponentTheme.kt` — интерфейс темы
- Создать: `commonMain/<core>/theme/RoleColor.kt` — цвет роли; вход: `ComponentTheme.getColor(role: ColorRole): Color`
- Создать: `commonMain/<core>/theme/RoleTextStyle.kt` — стиль текста роли; вход: `ComponentTheme.getTextStyle(role: TypographyRole): TextStyle`
- Создать: `commonTest/<core>/theme/`: `SampleTheme.kt`, `RoleColorSpec.kt`, `RoleColorSpecData.kt` — тема для тестов, выбор цвета
- Создать: `desktopTest/<core>/theme/`: `RoleTextStyleSpec.kt`, `RoleTextStyleSpecData.kt` — стиль текста
- Создать: `desktopTest/<core>/UiResult.kt` — значение, прочитанное с экрана
- Изменить: `uidesign-compose-core/api/{android,desktop}/uidesign-compose-core.api` — эталоны, порождает команда

PR 2 — отвечает за показ модели отрисовщиками приложения (9 файлов):
- Создать: `commonMain/<core>/theme/LocalComponentTheme.kt` — текущая тема; вход: `localComponentTheme.current`
- Создать: `commonMain/<core>/rendering/LocalComponentRenderers.kt` — текущий набор отрисовщиков
- Создать: `commonMain/<core>/rendering/Render.kt` — вход экрана: `Render(component, modifier, interactionConsumer)`
- Создать: `commonMain/<core>/UiDesign.kt` — обёртка: `UiDesign(theme, renderers, contentAction)`
- Создать: `desktopTest/<core>/UiDesignSpec.kt` — вложенная тема, ошибки без обёртки
- Создать: `desktopTest/<core>/rendering/ComponentRenderersBridge.kt`, `desktopTest/<core>/rendering/RenderSpec.kt` — модель доходит до отрисовщика
- Изменить: два файла `api/`

PR 3 — отвечает за размеры компонентов (20 файлов):
- Создать: `commonMain/<core>/layout/AxisBounds.kt` — границы по оси
- Создать: `commonMain/<core>/layout/AxisSize.kt` — размер по оси; вход: `Density.getFillSize(dimension, parent, siblingSizes): Int?`
- Создать: `commonMain/<core>/layout/ComponentPadding.kt` — отступы; вход: `Modifier.withComponentPadding(padding)`
- Создать: `commonMain/<core>/layout/ComponentSize.kt` — свой размер; вход: `Modifier.withComponentSize(layout)`
- Создать: `commonMain/<core>/layout/ChildLayout.kt` — `layout` ребёнка для родителя
- Создать: `commonMain/<core>/layout/LayoutParentData.kt` — запись и чтение `ChildLayout`; вход: `IntrinsicMeasurable.childLayout`
- Создать: `commonMain/<core>/layout/ComponentOverlay.kt` — дети друг над другом; вход: `ComponentOverlay(modifier, contentAlignment, contentAction)`
- Создать: `commonMain/<core>/layout/OverlayMeasurePolicy.kt` — измерение детей наложения
- Создать: `commonMain/<core>/rendering/RenderChild.kt` — вход ребёнка: `RenderChild(component, modifier, interactionConsumer)`
- Изменить: `commonMain/<core>/rendering/Render.kt` — место для `fill` у корня экрана
- Создать: `commonTest/<core>/layout/`: `AxisSizeSpec.kt`, `AxisSizeSpecData.kt` — случаи размера по оси
- Создать: `desktopTest/<core>/layout/`: `ComponentPaddingSpec.kt`, `ComponentPaddingSpecData.kt`, `ComponentSizeSpec.kt`, `ComponentOverlaySpec.kt`, `ComponentOverlaySpecData.kt` — случаи размеров на экране
- Изменить: `desktopTest/<core>/rendering/RenderSpec.kt` — `fill` у корня экрана
- Изменить: два файла `api/`

PR 4 — отвечает за оформление компонента (9 файлов):
- Создать: `commonMain/<core>/appearance/AppearanceState.kt` — вид по состоянию; вход: `getPlain` у `Appearance.Control`, `Focusable`, `Selectable`
- Создать: `commonMain/<core>/appearance/ComponentAppearance.kt` — слои оформления; вход: `Modifier.withComponentAppearance(appearance, theme)`
- Создать: `commonTest/<core>/appearance/`: `AppearanceStateSpec.kt`, `AppearanceStateSpecData.kt` — выбор вида
- Создать: `desktopTest/<core>/appearance/`: `ComponentAppearanceSpec.kt`, `ComponentAppearanceSpecData.kt` — порядок слоёв
- Создать: `desktopTest/<core>/ScreenPixel.kt` — цвет точки экрана
- Изменить: два файла `api/`

PR 5 — отвечает за коробку компонента одним вызовом (20 файлов):
- Создать: `commonMain/<core>/event/ComponentPress.kt` — описание нажатий компонента
- Создать: `commonMain/<core>/event/PressModifier.kt` — обработка нажатий; вход: `Modifier.withComponentPress(press, interactionConsumer)`
- Создать: `commonMain/<core>/event/ForwardedPress.kt` — касания части передаются компоненту
- Создать: `commonMain/<core>/indicator/IndicatorForm.kt` — место индикатора и форма выреза
- Создать: `commonMain/<core>/indicator/IndicatorCutout.kt` — вырез в координатах носителя
- Создать: `commonMain/<core>/indicator/CutoutModifier.kt` — вырез в рисунке носителя
- Создать: `commonMain/<core>/indicator/IndicatorMeasurePolicy.kt` — измерение носителя с индикаторами
- Создать: `commonMain/<core>/indicator/IndicatorLayout.kt` — носитель с индикаторами
- Создать: `commonMain/<core>/ComponentRoot.kt` — готовый корень: `ComponentRoot(component, appearance, modifier, interactionConsumer, press, contentAction)`
- Создать: `commonTest/<core>/indicator/`: `IndicatorFormSpec.kt`, `IndicatorFormSpecData.kt` — углы и форма выреза
- Создать: `desktopTest/<core>/`: `SampleScreen.kt`, `ComponentRootSpec.kt`, `ComponentRootSpecData.kt` — нажатия, вырез, индикаторы
- Изменить: `build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts` — `uidesign.shared` и `core`
- Изменить: `docs/project/modules.md`, `docs/project/components.md` — что даёт плагин, как собрать компонент
- Изменить: `.claude/settings.json` — тесты из Claude не забирают фокус
- Изменить: два файла `api/`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — `core` рисует коробку любого компонента и её части, модуль компонента — только содержимое.
- Решения:
  - два уровня: `ComponentRoot` и отдельные части — своему компоненту проекта могут понадобиться и части;
  - размер `fill` назначает родитель точными границами, остальное ребёнок применяет сам — иначе колонка `hug` растягивается на весь экран (опыт груминга);
  - `Render` — для корня экрана, `RenderChild` — для ребёнка: у корня нет родителя-компонента, и место для `fill` ему выделяет `Render`;
  - вырез под индикатор — `clipPath` с `ClipOp.Difference` без слоя (**изменено при плане**, пользователь, 2026-12-28): слой с запасом под тень обрезал бы содержимое, которое выступает за носитель без `clip` (опыт плана);
  - индикатор без своих `events` передаёт касания носителю, в том числе частью за его границей; зазор выреза носителю касание не отдаёт — его получает то, что видно сквозь вырез;
  - функции `Modifier` называются с `with…` (`withComponentSize`), значения для части экрана — с маленькой буквы (`localComponentTheme`): так требует банк (`KT-NAME-9`, `KT-NAME-6`), пользователь, 2026-12-28;
  - `jvmDefault = NO_COMPATIBILITY` — у интерфейса темы нет лишних классов `DefaultImpls` в публичном API.
- Как вписывается в систему: функции компонентов повторяют сигнатуры `ComponentRenderers`; набор отрисовщиков собирает приложение (#11 даст готовый).
- Обратная совместимость: не нужна — публичного API ещё нет.
- Запасной: слой с запасом под тень — переходим, если край выреза на Android в витрине (#2) рваный.
- Отклонено:
  - слой `CompositingStrategy.Offscreen` — обрезает тень носителя (опыт груминга);
  - `IntrinsicSize` для `fill` — падает на `SubcomposeLayout`, например `LazyColumn` (опыт груминга);
  - остальное — в журнале груминга #5.

## Технические детали
- Слои `withComponentAppearance` снизу вверх: тень, фон, содержимое, наложение, обводка. Наложение обрезается по скруглению всегда, содержимое — только с `clip`.
- Порядок в `ComponentRoot`: `testTag` → размер → индикаторы с вырезом → нажатия → оформление → отступы → содержимое.
- Границы: `AxisBounds(min, max)` в пикселях; `min == max` — размер задан точно.
- `fill` без точных границ ведёт себя как `hug`; соседей без `fill` нет — ребёнок измеряется по содержимому, `min` родителя ему не передаётся.
- Нет `Click` и `LongPress` — компонент не нажимается; выключенный касание не пропускает.
- Нет `LongPress` — долгое касание остаётся `Click` и на носителе, и на его индикаторе.
- Индикатор исчез под пальцем — нажатие носителя отменяется.
- Индикатор стоит центром в вершине прямого угла или в середине дуги скруглённого; размер носителя он не меняет.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Цвет и стиль текста берутся из темы приложения
  - [x] Задача 1: Сборка общего модуля с Compose
  - [x] Задача 2: Цвет и стиль текста из темы
  - [x] Приёмка
- PR 2: Приложение показывает модель своими отрисовщиками
  - [x] Задача 3: Обёртка экрана
  - [x] Задача 4: Отрисовка модели
  - [x] Приёмка
- PR 3: Компоненты получают размер по `layout` модели
  - [x] Задача 5: Размер по одной оси
  - [x] Задача 6: Внутренние отступы
  - [x] Задача 7: Размер ребёнка внутри родителя
  - [x] Задача 8: Место для `fill` у корня экрана
  - [x] Приёмка
- PR 4: Компоненты оформляются по `appearance` модели
  - [x] Задача 9: Вид по состоянию
  - [x] Задача 10: Слои оформления
  - [x] Приёмка
- PR 5: Модуль компонента получает коробку одним вызовом
  - [x] Задача 11: Место индикатора и форма выреза
  - [x] Задача 12: Готовый корень компонента
  - [x] Задача 13: Плагин компонента подключает `core`
  - [x] ➕ Задача 14: Тесты из Claude не забирают фокус на маке
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Сверка вида на Android в витрине — вместе с #2.

## PR 1: Цвет и стиль текста берутся из темы приложения
**Объём:** плагин, пакет `theme`, правила проекта; 15 файлов

### Задача 1: Сборка общего модуля с Compose
- Создать: `build-logic/convention/src/main/kotlin/uidesign.shared.gradle.kts` — сборка общего модуля с Compose
- Изменить: `gradle/libs.versions.toml:20,35` — библиотеки и плагин
- Изменить: `uidesign-compose-core/build.gradle.kts:2` — плагин модуля
- Изменить: `docs/project/modules.md` — таблица плагинов, отступления

Тест: не применим — логики нет, проверяет сборка.

- [x] 1. Создать плагин.

`build-logic/convention/src/main/kotlin/uidesign.shared.gradle.kts`:
```kotlin
import io.github.nakulov.uidesign.buildlogic.libs
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

// Общий модуль с Compose: публикуемый модуль (uidesign.library), Compose (uidesign.compose), модели с интерфейсом
// отрисовки и тесты экрана на десктопе. На нём стоят uidesign-compose-core и модули компонентов (uidesign.component).
plugins {
    id(/* id = */ "uidesign.library")
    id(/* id = */ "uidesign.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Модели, Modifier и интерфейс отрисовки — в публичных сигнатурах модуля.
            api(libs.uidesign.renderers)
            implementation(libs.compose.foundation)
        }
        named(/* name = */ "desktopTest") {
            dependencies {
                implementation(libs.compose.ui.test)
                // Skia под систему, на которой идут тесты: без неё runComposeUiTest не рисует.
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

// Без классов DefaultImpls: они нужны только потребителям, собранным со старым способом, а таких нет.
tasks.withType<KotlinJvmCompile>()
    .configureEach {
        compilerOptions.jvmDefault = JvmDefaultMode.NO_COMPATIBILITY
    }
```

- [x] 2. `gradle/libs.versions.toml`: в `[libraries]` перед строкой `detekt-gradle-plugin` добавить две строки, в конец `[plugins]` — одну:
```toml
compose-foundation = { module = "org.jetbrains.compose.foundation:foundation", version.ref = "compose-multiplatform" }
compose-ui-test = { module = "org.jetbrains.compose.ui:ui-test", version.ref = "compose-multiplatform" }
```
```toml
uidesign-shared = { id = "uidesign.shared" }
```

- [x] 3. `uidesign-compose-core/build.gradle.kts`: `alias(libs.plugins.uidesign.library)` заменить на `alias(libs.plugins.uidesign.shared)`.

- [x] 4. `docs/project/modules.md`: таблица «Какой плагин выбрать» и фраза под ней — было:
```markdown
| компонент | `uidesign.component` |
| публикуемый модуль без Compose | `uidesign.library` |

Остальные плагины `build-logic` — части этих двух, модуль их напрямую не подключает:
```
стало:
```markdown
| компонент | `uidesign.component` |
| общий модуль с Compose | `uidesign.shared` |
| публикуемый модуль без Compose | `uidesign.library` |

Остальные плагины `build-logic` — части этих трёх, модуль их напрямую не подключает:
```
В конец файла добавить:
```markdown

## Отступления от банка

- `KT-NAME-12` — спеки, которым не нужен экран, лежат в `commonTest`, а не в `desktopTest`. Причина: из `commonTest` они выполняются и на Android JVM, а не только на десктопе. Спеки с `runComposeUiTest` — в `desktopTest`.
- `KT-KIT-3` — интерфейс с `@Composable`-функциями в тестах заменяет свой класс без логики, а не мок. Причина: `mockk` не умеет подменять `@Composable`-функции.
```

- [x] 5. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`; файлы `api/` не изменились
- [x] 6. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — «Добавить плагин общего модуля с Compose»

### Задача 2: Цвет и стиль текста из темы
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/theme/ComponentTheme.kt` — интерфейс темы
- Создать: `…/theme/RoleColor.kt`, `…/theme/RoleTextStyle.kt` — цвет и стиль роли
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/theme/SampleTheme.kt`, `RoleColorSpec.kt`, `RoleColorSpecData.kt` — выбор цвета
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/UiResult.kt`, `theme/RoleTextStyleSpec.kt`, `theme/RoleTextStyleSpecData.kt` — стиль текста

- [x] 1. Тест: цвет светлой и тёмной темы, замена алиаса по имени, `custom` тема не меняет; стиль алиаса и его замена.

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/theme/SampleTheme.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily

// Самая короткая тема приложения. Не мок: getFontFamily — @Composable, every её не вызовет; остальное меняет spyk.
data class SampleTheme(
    override val isDark: Boolean = false,
) : ComponentTheme {

    @Composable
    override fun getFontFamily(name: String): FontFamily = FontFamily.Monospace
}
```

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/theme/RoleColorSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.runtime.ColorValue

const val COLOR_ROLE_NAME = "primary"
const val CUSTOM_ROLE_NAME = "custom"

/** Светлый — красный, тёмный — синий. */
fun makeThemedColor(): ThemedColor {
    return ThemedColor(light = ColorValue(hex = "#FF0000"), dark = ColorValue(hex = "#0000FF"))
}

fun makeGreenColor(): ColorValue {
    return ColorValue(hex = "#00FF00")
}
```

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/theme/RoleColorSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk

class RoleColorSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val alias = mockk<ColorRole> {
        every { name } returns COLOR_ROLE_NAME
        every { value } returns makeThemedColor()
    }
    val greenTheme = spyk(SampleTheme()) {
        every { colors } returns mapOf(COLOR_ROLE_NAME to makeGreenColor(), CUSTOM_ROLE_NAME to makeGreenColor())
    }

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "светлая тема — light алиаса",
            arg2 = SampleTheme(isDark = false),
            arg3 = Color.Red,
        ),
        case(
            arg1 = "тёмная тема — dark алиаса",
            arg2 = SampleTheme(isDark = true),
            arg3 = Color.Blue,
        ),
        case(
            arg1 = "тема меняет алиас по имени",
            arg2 = greenTheme,
            arg3 = Color.Green,
        ),
    ) { name, theme, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            theme.getColor(alias)
        }
    }

    shouldReturnTest(expected = Color.Red, options = TestOptions(name = "цвет custom тема не меняет")) {
        greenTheme.getColor(ColorRole.Custom(value = makeThemedColor()))
    }
})
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/UiResult.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest

/**
 * Рисует содержимое и возвращает то, что прочитано с экрана: значение сравнивает `shouldReturnTest`.
 *
 * Исключение KT-TEST-6: `runComposeUiTest` результата не возвращает, без переменной значение из него не достать.
 */
@OptIn(ExperimentalTestApi::class)
fun <T> getUiResult(contentAction: @Composable () -> Unit, resultFunction: suspend ComposeUiTest.() -> T): T {
    val results = mutableListOf<T>()
    runComposeUiTest {
        setContent(contentAction)
        results += resultFunction()
    }
    return results.first()
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/theme/RoleTextStyleSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyStyle

const val TEXT_ROLE_NAME = "body"

fun makeRoleStyle(): TypographyStyle {
    return TypographyStyle(
        fontFamily = "Inter",
        fontWeight = 500,
        fontSize = 16f,
        lineHeight = 24f,
        letterSpacing = 0.5f,
    )
}

fun makeRoleTextStyle(): TextStyle {
    return TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/theme/RoleTextStyleSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyRole
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk

@OptIn(ExperimentalTestApi::class)
class RoleTextStyleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val alias = mockk<TypographyRole> {
        every { name } returns TEXT_ROLE_NAME
        every { value } returns makeRoleStyle()
    }
    val largeTheme = spyk(SampleTheme()) {
        every { typographies } returns mapOf(TEXT_ROLE_NAME to makeRoleStyle().copy(fontSize = 20f))
    }

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "стиль алиаса",
            arg2 = SampleTheme(),
            arg3 = makeRoleTextStyle(),
        ),
        case(
            arg1 = "тема меняет стиль по имени",
            arg2 = largeTheme,
            arg3 = makeRoleTextStyle().copy(fontSize = 20.sp),
        ),
    ) { name, theme, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val styles = mutableListOf<TextStyle>()
            getUiResult({ styles += theme.getTextStyle(alias) }) { styles.first() }
        }
    }
})
```

- [x] 2. Минимальный код: интерфейс темы и перевод ролей в значения Compose.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/theme/ComponentTheme.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyStyle
import io.github.nakulov.uidesign.runtime.ColorValue

/**
 * Тема части экрана. Темы пишет приложение: их может быть сколько угодно, вложенная действует только внутри себя.
 */
public interface ComponentTheme {

    /** Какой из двух цветов роли брать: `light` или `dark`. */
    public val isDark: Boolean

    /** Цвета, которые тема меняет, — по имени роли. Остальные роли берут цвет из самого алиаса. */
    public val colors: Map<String, ColorValue>
        get() = emptyMap()

    /** Стили текста, которые тема меняет, — по имени роли. */
    public val typographies: Map<String, TypographyStyle>
        get() = emptyMap()

    /** Шрифт по имени из [TypographyStyle.fontFamily]. */
    @Composable
    public fun getFontFamily(name: String): FontFamily
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/theme/RoleColor.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole

/**
 * Цвет роли в теме. [ColorRole.Custom] тема не меняет: его цвета записаны в модели.
 */
public fun ComponentTheme.getColor(role: ColorRole): Color {
    val themed = colors[role.name].takeIf { role !is ColorRole.Custom }
    val own = role.value
    val color = themed ?: if (isDark) own.dark else own.light
    return Color(color.argb)
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/theme/RoleTextStyle.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyRole

/**
 * Стиль текста роли в теме. Размеры — в `sp`: текст растёт вместе с системным размером шрифта.
 */
@Composable
public fun ComponentTheme.getTextStyle(role: TypographyRole): TextStyle {
    val style = typographies[role.name] ?: role.value
    return TextStyle(
        fontFamily = getFontFamily(style.fontFamily),
        fontWeight = FontWeight(style.fontWeight),
        fontSize = style.fontSize
            .sp,
        lineHeight = style.lineHeight
            .sp,
        letterSpacing = style.letterSpacing
            .sp,
        // Как в Figma: интервал делится поровну над и под строкой, у крайних строк не обрезается.
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*Role*Spec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появился `ComponentTheme`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Добавить тему приложения»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Цвет и стиль текста роли берутся из темы приложения (`RoleColorSpec`, `RoleTextStyleSpec`)
- [x] Крайние случаи: роль, которой нет в теме, `ColorRole.Custom` — есть в спеках
- [x] Документация: `docs/project/modules.md` — плагин `uidesign.shared`, отступления `KT-NAME-12` и `KT-KIT-3`

## PR 2: Приложение показывает модель своими отрисовщиками
**Объём:** `UiDesign`, пакет `rendering`, текущая тема; 9 файлов

### Задача 3: Обёртка экрана
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/UiDesign.kt` — обёртка
- Создать: `…/theme/LocalComponentTheme.kt` — текущая тема
- Создать: `…/rendering/LocalComponentRenderers.kt` — текущий набор отрисовщиков
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/UiDesignSpec.kt` — вложенная тема, ошибки

- [x] 1. Тест: вложенная тема действует только внутри себя и сохраняет отрисовщики; без обёртки — понятная ошибка.

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/UiDesignSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.uidesign.compose.core.rendering.localComponentRenderers
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.component.ComponentRenderers
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class UiDesignSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val light = SampleTheme(isDark = false)
    val dark = SampleTheme(isDark = true)
    val renderers = mockk<ComponentRenderers>()

    shouldReturnTest(
        expected = listOf(
            light,
            dark,
            light,
        ),
        options = TestOptions(name = "вложенная тема действует только внутри себя"),
    ) {
        val themes = mutableListOf<ComponentTheme>()
        getUiResult({
            UiDesign(light, renderers) {
                themes += localComponentTheme.current
                UiDesign(dark) { themes += localComponentTheme.current }
                themes += localComponentTheme.current
            }
        }) { themes.toList() }
    }

    shouldReturnTest(expected = renderers, options = TestOptions(name = "вложенная тема сохраняет отрисовщики")) {
        val found = mutableListOf<ComponentRenderers>()
        getUiResult({
            UiDesign(light, renderers) {
                UiDesign(dark) { found += localComponentRenderers.current }
            }
        }) { found.first() }
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет темы: оберните экран в UiDesign(theme = …, renderers = …)",
    ) {
        getUiResult({ localComponentTheme.current }) {}
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет отрисовщиков: оберните экран в UiDesign(theme = …, renderers = …)",
    ) {
        getUiResult({ UiDesign(light) {} }) {}
    }
})
```

- [x] 2. Минимальный код: значения для части экрана и обёртка, которая их задаёт.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/theme/LocalComponentTheme.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Тема части экрана, в которой стоит компонент. Задаёт её обёртка `UiDesign`.
 */
public val localComponentTheme: ProvidableCompositionLocal<ComponentTheme> = staticCompositionLocalOf {
    error(message = "Нет темы: оберните экран в UiDesign(theme = …, renderers = …)")
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/rendering/LocalComponentRenderers.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.uidesign.core.component.ComponentRenderers

internal val localComponentRenderers: ProvidableCompositionLocal<ComponentRenderers> = staticCompositionLocalOf {
    error(message = "Нет отрисовщиков: оберните экран в UiDesign(theme = …, renderers = …)")
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/UiDesign.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import io.github.nakulov.uidesign.compose.core.rendering.localComponentRenderers
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.component.ComponentRenderers

/**
 * Обёртка части экрана: задаёт тему и отрисовщики всем компонентам внутри. Корневой нужны оба параметра; вложенная
 * меняет только тему, а отрисовщики берёт у внешней.
 */
// Своего состояния нет, только передаёт значения: перезапускать её отдельно от вызывающего не нужно.
@NonRestartableComposable
@Composable
public fun UiDesign(
    theme: ComponentTheme,
    renderers: ComponentRenderers = localComponentRenderers.current,
    contentAction: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        localComponentTheme provides theme,
        localComponentRenderers provides renderers,
        content = contentAction,
    )
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*UiDesignSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появились `UiDesign` и `getLocalComponentTheme`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Добавить обёртку экрана UiDesign»

### Задача 4: Отрисовка модели
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/rendering/Render.kt` — вход экрана
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/rendering/ComponentRenderersBridge.kt`, `RenderSpec.kt` — модель доходит до отрисовщика

- [x] 1. Тест: `Render` вызывает отрисовщик из обёртки один раз, с моделью и обработчиком.

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/rendering/ComponentRenderersBridge.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.image.Image
import io.github.nakulov.uidesign.components.pressable.Pressable
import io.github.nakulov.uidesign.components.scrolllist.ScrollList
import io.github.nakulov.uidesign.components.text.Text
import io.github.nakulov.uidesign.components.textfield.TextField
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentRenderers
import io.github.nakulov.uidesign.runtime.Interaction

typealias RenderConsumer = @Composable (Component, Modifier, (Interaction) -> Unit) -> Unit

// Мост к моку: функции ComponentRenderers — @Composable, every и verify их не вызовут. Тест передаёт сюда мок
// обычной функции или отрисовку одной модели.
class ComponentRenderersBridge(
    private val renderConsumer: RenderConsumer,
) : ComponentRenderers {

    @Composable
    override fun Badge(
        component: Badge,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Container(
        component: Container,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Image(
        component: Image,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Pressable(
        component: Pressable,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun ScrollList(
        component: ScrollList,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Text(
        component: Text,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun TextField(
        component: TextField,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Other(
        component: Component,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/rendering/RenderSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.compose.core.UiDesign
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.runtime.Interaction
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class RenderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val interactionConsumer = mockk<(Interaction) -> Unit>()

    given(name = "модель внутри обёртки") {
        val badge = Badge()
        val renderConsumer = mockk<(Component, (Interaction) -> Unit) -> Unit>()
        justRun { renderConsumer(any(), any()) }
        val renderers = ComponentRenderersBridge { component, _, consumer -> renderConsumer(component, consumer) }
        `when` {
            getUiResult({
                UiDesign(SampleTheme(), renderers) { Render(badge, interactionConsumer = interactionConsumer) }
            }) {}
            then {
                verifySequence { renderConsumer(badge, interactionConsumer) }
            }
        }
    }
})
```

- [x] 2. Минимальный код: `Render` берёт набор отрисовщиков из обёртки.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/rendering/Render.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.Render
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует модель экрана отрисовщиками из обёртки `UiDesign`.
 */
@Composable
public fun Render(
    component: Component,
    modifier: Modifier = Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    localComponentRenderers.current
        .Render(
            component,
            modifier,
            interactionConsumer,
        )
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*RenderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появился `Render`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Рисовать модель отрисовщиками приложения»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Модель внутри `UiDesign` доходит до отрисовщика приложения (`RenderSpec`)
- [x] Крайние случаи: вложенная тема, нет обёртки — есть в спеках

## PR 3: Компоненты получают размер по `layout` модели
**Объём:** пакет `layout`, `RenderChild`, правка `Render`; 20 файлов

### Задача 5: Размер по одной оси
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/AxisBounds.kt` — границы по оси
- Создать: `…/layout/AxisSize.kt` — размер по оси
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/AxisSizeSpec.kt`, `AxisSizeSpecData.kt` — `hug`, `fill`, `fixed`, `min`, `max`, корень экрана

- [x] 1. Тест: свои границы компонента, размер `fill` от родителя, корень экрана.

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/AxisSizeSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

const val PARENT_SIZE = 400
const val SMALL_SIBLING = 80
const val LARGE_SIBLING = 160

fun makeHug(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Hug)
}

fun makeFill(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill)
}

fun makeFixed(size: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
}

fun makeLooseParent(): AxisBounds {
    return AxisBounds(min = 0, max = PARENT_SIZE)
}

fun makeExactParent(): AxisBounds {
    return AxisBounds(min = PARENT_SIZE, max = PARENT_SIZE)
}
```

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/AxisSizeSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class AxisSizeSpec : BehaviorSpec({
    val density = Density(density = 2f)

    withGivens(
        nameFn = { case -> "свои границы: ${case.arg1}" },
        case(
            arg1 = "hug — не больше родителя",
            arg2 = makeHug(),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 0, max = 400),
        ),
        case(
            arg1 = "hug не растягивается в точных границах",
            arg2 = makeHug(),
            arg3 = makeExactParent(),
            arg4 = AxisBounds(min = 0, max = 400),
        ),
        case(
            arg1 = "hug с min и max",
            arg2 = makeHug().copy(min = Size.Custom(value = 10), max = Size.Custom(value = 60)),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 20, max = 120),
        ),
        case(
            arg1 = "min больше места в родителе",
            arg2 = makeHug().copy(min = Size.Custom(value = 300)),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 600, max = 600),
        ),
        case(
            arg1 = "fixed — в пикселях, место родителя не важно",
            arg2 = makeFixed(size = 50),
            arg3 = AxisBounds(min = 0, max = 30),
            arg4 = AxisBounds(min = 100, max = 100),
        ),
        case(
            arg1 = "fill в точных границах",
            arg2 = makeFill(),
            arg3 = makeExactParent(),
            arg4 = makeExactParent(),
        ),
        case(
            arg1 = "fill без точных границ не растягивается",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = makeLooseParent(),
        ),
    ) { name, dimension, parent, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            density.getOwnBounds(dimension, parent)
        }
    }

    withGivens(
        nameFn = { case -> "размер fill: ${case.arg1}" },
        case(
            arg1 = "родитель задан точно — всё место",
            arg2 = makeFill(),
            arg3 = makeExactParent(),
            arg4 = listOf(SMALL_SIBLING),
            arg5 = PARENT_SIZE,
        ),
        case(
            arg1 = "родитель hug — самый большой сосед",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = listOf(SMALL_SIBLING, LARGE_SIBLING),
            arg5 = LARGE_SIBLING,
        ),
        case(
            arg1 = "сосед меньше min родителя",
            arg2 = makeFill(),
            arg3 = AxisBounds(min = 200, max = 400),
            arg4 = listOf(SMALL_SIBLING),
            arg5 = 200,
        ),
        case(
            arg1 = "max ребёнка меньше места",
            arg2 = makeFill().copy(max = Size.Custom(value = 100)),
            arg3 = makeExactParent(),
            arg4 = emptyList(),
            arg5 = 200,
        ),
        case(
            arg1 = "соседей нет — по содержимому",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = emptyList(),
            arg5 = null,
        ),
    ) { name, dimension, parent, siblings, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            density.getFillSize(
                dimension,
                parent,
                siblings,
            )
        }
    }

    withGivens(
        nameFn = { case -> "корень экрана: ${case.arg1}" },
        case(
            arg1 = "fill — всё место",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = makeExactParent(),
        ),
        case(
            arg1 = "hug — без изменений",
            arg2 = makeHug(),
            arg3 = makeLooseParent(),
            arg4 = makeLooseParent(),
        ),
        case(
            arg1 = "fill внутри прокрутки — без изменений",
            arg2 = makeFill(),
            arg3 = AxisBounds(min = 0, max = Constraints.Infinity),
            arg4 = AxisBounds(min = 0, max = Constraints.Infinity),
        ),
    ) { name, dimension, screen, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            density.getScreenBounds(dimension, screen)
        }
    }
})
```

- [x] 2. Минимальный код: границы по оси и три правила размера.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/AxisBounds.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

/**
 * Границы размера по одной оси в пикселях. Равные границы — размер задан точно.
 */
public data class AxisBounds(
    val min: Int,
    val max: Int,
) {

    val isExact: Boolean
        get() = min == max
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/AxisSize.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

/**
 * Размер, который родитель назначает ребёнку с `fill` по оси: всё место, если размер родителя задан точно, иначе размер
 * самого большого соседа без `fill`. Таких соседей нет — `null`: ребёнок измеряется по содержимому.
 */
public fun Density.getFillSize(
    dimension: LayoutDimension,
    parent: AxisBounds,
    siblingSizes: List<Int>,
): Int? {
    val limits = getLimits(dimension)
    val size = if (parent.isExact) parent.max else siblingSizes.maxOrNull()
    return size?.coerceIn(parent.min, parent.max)
        ?.coerceIn(limits.min, limits.max)
}

// fill без точных границ ведёт себя как hug: его размер назначает только родитель, иначе родитель hug растянулся бы на
// всё место.
internal fun Density.getOwnBounds(dimension: LayoutDimension, parent: AxisBounds): AxisBounds {
    val limits = getLimits(dimension)
    val sizing = dimension.sizing
    return when {
        sizing is LayoutSizing.Fixed -> makeExactBounds(toPx(sizing.value).coerceIn(limits.min, limits.max))
        sizing is LayoutSizing.Fill && parent.isExact -> parent
        else -> limits.copy(max = minOf(limits.max, parent.max).coerceAtLeast(limits.min))
    }
}

// У корня экрана нет родителя-компонента, который назначил бы размер fill. Ось без границы, например высота внутри
// прокрутки, остаётся по содержимому.
internal fun Density.getScreenBounds(dimension: LayoutDimension, screen: AxisBounds): AxisBounds {
    if (!dimension.isFill || screen.max == Constraints.Infinity) return screen
    val size = getFillSize(
        dimension,
        parent = makeExactBounds(screen.max),
        siblingSizes = emptyList(),
    )
    return makeExactBounds(size ?: screen.max)
}

internal fun makeExactBounds(size: Int): AxisBounds = AxisBounds(min = size, max = size)

internal val LayoutDimension?.isFill: Boolean
    get() = this?.sizing == LayoutSizing.Fill

private fun Density.getLimits(dimension: LayoutDimension): AxisBounds {
    val min = dimension.min
        ?.let { size -> toPx(size) }
    val max = dimension.max
        ?.let { size -> toPx(size) }
    return AxisBounds(min = min ?: 0, max = max ?: Constraints.Infinity)
}

private fun Density.toPx(size: Size): Int {
    val value = size.value
    return value.dp
        .roundToPx()
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AxisSizeSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появился `getFillSize`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Считать размер компонента по оси»

### Задача 6: Внутренние отступы
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentPadding.kt` — отступы
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentPaddingSpec.kt`, `ComponentPaddingSpecData.kt` — виды отступов, письмо справа налево

- [x] 1. Тест: `all`, `symmetric`, `sides`, `sides` при письме справа налево.

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentPaddingSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing

/** Слева 4, сверху 8, справа 16, снизу 24. */
fun makeSidesPadding(): Padding {
    return Padding.Sides(
        start = Spacing.Xs,
        top = Spacing.S,
        end = Spacing.L,
        bottom = Spacing.Xl,
    )
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentPaddingSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

private const val CONTENT_TAG = "content"

@OptIn(ExperimentalTestApi::class)
class ComponentPaddingSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "отступы ${case.arg1}, ${case.arg2}" },
        case(
            arg1 = Padding.All(value = Spacing.S),
            arg2 = LayoutDirection.Ltr,
            arg3 = Rect(
                left = 8f,
                top = 8f,
                right = 92f,
                bottom = 92f,
            ),
        ),
        case(
            arg1 = Padding.Symmetric(horizontal = Spacing.L, vertical = Spacing.Xs),
            arg2 = LayoutDirection.Ltr,
            arg3 = Rect(
                left = 16f,
                top = 4f,
                right = 84f,
                bottom = 96f,
            ),
        ),
        case(
            arg1 = makeSidesPadding(),
            arg2 = LayoutDirection.Ltr,
            arg3 = Rect(
                left = 4f,
                top = 8f,
                right = 84f,
                bottom = 76f,
            ),
        ),
        case(
            arg1 = makeSidesPadding(),
            arg2 = LayoutDirection.Rtl,
            arg3 = Rect(
                left = 16f,
                top = 8f,
                right = 96f,
                bottom = 76f,
            ),
        ),
    ) { padding, direction, expected ->
        shouldReturnTest(expected) {
            val modifier = Modifier.size(size = 100.dp)
                .withComponentPadding(padding)
                .testTag(CONTENT_TAG)
            getUiResult({
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Box(modifier) }
            }) {
                onNodeWithTag(CONTENT_TAG).fetchSemanticsNode()
                    .boundsInRoot
            }
        }
    }
})
```

- [x] 2. Минимальный код: `Padding` модели — в отступы Compose.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentPadding.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing

/**
 * Внутренние отступы компонента. `start` и `end` меняются местами при письме справа налево.
 */
public fun Modifier.withComponentPadding(padding: Padding): Modifier {
    return when (padding) {
        is Padding.All -> padding(toDp(padding.value))

        is Padding.Symmetric -> padding(toDp(padding.horizontal), toDp(padding.vertical))

        is Padding.Sides -> padding(
            start = toDp(padding.start),
            top = toDp(padding.top),
            end = toDp(padding.end),
            bottom = toDp(padding.bottom),
        )
    }
}

private fun toDp(spacing: Spacing): Dp {
    val value = spacing.value
    return value.dp
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ComponentPaddingSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появился `withComponentPadding`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Добавить внутренние отступы компонента»

### Задача 7: Размер ребёнка внутри родителя
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentSize.kt` — свой размер
- Создать: `…/layout/ChildLayout.kt`, `…/layout/LayoutParentData.kt` — `layout` ребёнка для родителя
- Создать: `…/layout/ComponentOverlay.kt`, `…/layout/OverlayMeasurePolicy.kt` — дети друг над другом
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentSizeSpec.kt`, `ComponentOverlaySpec.kt`, `ComponentOverlaySpecData.kt` — случаи из опытов груминга

- [x] 1. Тест: `fill` в родителе `hug` и в точном родителе, все дети `fill`, вложенная обёртка, настоящие `LazyColumn` и текст, компонент больше места, выравнивание — в том числе ребёнка `fill` в родителе `hug` с `min`.

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentSizeSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.style.BehaviorSpec

private const val BOX_TAG = "box"

@OptIn(ExperimentalTestApi::class)
class ComponentSizeSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "место 400, содержимое 80, ширина: ${case.arg1}" },
        case(arg1 = makeHug(), arg2 = 80),
        case(arg1 = makeFill(), arg2 = 80),
        case(arg1 = makeFixed(size = 120), arg2 = 120),
    ) { dimension, expected ->
        shouldReturnTest(expected) {
            val size = Modifier.testTag(BOX_TAG)
                .withComponentSize(Layout(width = dimension, height = dimension))
            getUiResult({
                Box(Modifier.size(size = 400.dp)) {
                    Box(size) { Box(Modifier.size(size = 80.dp)) }
                }
            }) {
                onNodeWithTag(BOX_TAG).fetchSemanticsNode()
                    .size
                    .width
            }
        }
    }

    shouldReturnTest(expected = 0f, options = TestOptions(name = "компонент больше места не сдвинут влево")) {
        val large = Layout(width = makeFixed(size = 500), height = makeFixed(size = 500))
        getUiResult({
            Box(Modifier.size(size = 400.dp)) {
                Box(Modifier.withComponentSize(large)) { Box(Modifier.testTag(BOX_TAG)) }
            }
        }) {
            onNodeWithTag(BOX_TAG).fetchSemanticsNode()
                .positionInRoot
                .x
        }
    }
})
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentOverlaySpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.foundation.size.Size

fun makeHugModifier(): Modifier {
    return makeModelModifier(makeHug())
}

fun makeWideHugModifier(min: Int): Modifier {
    return makeModelModifier(makeHug().copy(min = Size.Custom(value = min)))
}

fun makeFillModifier(): Modifier {
    return makeModelModifier(makeFill())
}

fun makeFixedModifier(size: Int): Modifier {
    return makeModelModifier(makeFixed(size))
}

// То, что получает компонент: layout для родителя от RenderChild и свой размер от ComponentRoot.
private fun makeModelModifier(dimension: LayoutDimension): Modifier {
    val layout = Layout(width = dimension, height = dimension)
    return Modifier.withChildLayout(layout)
        .withComponentSize(layout)
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentOverlaySpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.kotest.core.spec.style.BehaviorSpec

private const val CHILD_TAG = "child"

@OptIn(ExperimentalTestApi::class)
class ComponentOverlaySpec : BehaviorSpec({
    val hug = makeHugModifier()
    val fill = makeFillModifier().testTag(CHILD_TAG)
    val fixed80 = makeFixedModifier(size = 80)
    val content = Modifier.testTag(CHILD_TAG)
        .size(size = 80.dp)

    withGivens(
        nameFn = { case -> "ширина fill, место 400: ${case.arg1}" },
        case<String, @Composable () -> Unit, Int>(
            arg1 = "родитель hug, рядом ребёнок 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    Box(fixed80)
                }
            },
            arg3 = 80,
        ),
        case(
            arg1 = "родитель hug, все дети fill — по содержимому",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill) { Box(Modifier.size(size = 80.dp)) }
                }
            },
            arg3 = 80,
        ),
        case(
            arg1 = "родитель hug, рядом обёртка hug с ребёнком 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    ComponentOverlay(hug) { Box(fixed80) }
                }
            },
            arg3 = 80,
        ),
        case(
            arg1 = "родитель 200",
            arg2 = {
                ComponentOverlay(makeFixedModifier(size = 200)) { Box(fill) }
            },
            arg3 = 200,
        ),
        case(
            arg1 = "рядом список шириной 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    LazyColumn(hug) { item { Box(Modifier.size(size = 80.dp)) } }
                }
            },
            arg3 = 80,
        ),
        case(
            arg1 = "рядом текст шириной 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    BasicText(text = "текст", modifier = fixed80)
                }
            },
            arg3 = 80,
        ),
    ) { name, contentAction, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({
                Box(Modifier.size(size = 400.dp)) { contentAction() }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .size
                    .width
            }
        }
    }

    withGivens(
        nameFn = { case -> "ребёнок 80 по центру: ${case.arg1}" },
        case(
            arg1 = "родитель 200",
            arg2 = makeFixedModifier(size = 200),
            arg3 = fixed80,
        ),
        case(
            arg1 = "родитель hug с min 200, ребёнок fill",
            arg2 = makeWideHugModifier(min = 200),
            arg3 = makeFillModifier(),
        ),
    ) { name, parent, child ->
        shouldReturnTest(expected = Offset(x = 60f, y = 60f), options = TestOptions(name)) {
            getUiResult({
                Box(Modifier.size(size = 400.dp)) {
                    ComponentOverlay(parent, Alignment.Center) {
                        Box(child) { Box(content) }
                    }
                }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .positionInRoot
            }
        }
    }
})
```

- [x] 2. Минимальный код: свой размер, `layout` ребёнка для родителя, раскладка наложения.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentSize.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import io.github.nakulov.uidesign.core.layout.Layout

/**
 * Размер компонента по его `layout`. Компонент больше места в родителе выступает за конец строки и вниз, а не в обе
 * стороны.
 */
public fun Modifier.withComponentSize(layout: Layout): Modifier = layout { measurable, constraints ->
    val width = getOwnBounds(layout.width, constraints.widthBounds)
    val height = getOwnBounds(layout.height, constraints.heightBounds)
    val placeable = measurable.measure(makeConstraints(width, height))
    layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height)) {
        placeable.placeRelative(x = 0, y = 0)
    }
}

internal val Constraints.widthBounds: AxisBounds
    get() = AxisBounds(min = minWidth, max = maxWidth)

internal val Constraints.heightBounds: AxisBounds
    get() = AxisBounds(min = minHeight, max = maxHeight)

internal fun makeConstraints(width: AxisBounds, height: AxisBounds): Constraints {
    return Constraints(
        minWidth = width.min,
        maxWidth = width.max,
        minHeight = height.min,
        maxHeight = height.max,
    )
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ChildLayout.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.core.layout.Layout

// layout ребёнка для раскладки родителя: по нему родитель узнаёт детей с fill.
internal data class ChildLayout(
    val layout: Layout,
) : ParentDataModifier {

    override fun Density.modifyParentData(parentData: Any?): Any = this@ChildLayout
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/LayoutParentData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import io.github.nakulov.uidesign.core.layout.Layout

/**
 * `layout` модели, которую нарисовал `RenderChild`. У другого содержимого его нет.
 */
public val IntrinsicMeasurable.childLayout: Layout?
    get() = (parentData as? ChildLayout)?.layout

internal fun Modifier.withChildLayout(layout: Layout): Modifier = then(ChildLayout(layout = layout))
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/OverlayMeasurePolicy.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrain
import io.github.nakulov.uidesign.core.layout.LayoutDimension

internal data class OverlayMeasurePolicy(
    private val alignment: Alignment,
) : MeasurePolicy {

    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val placeables = measureChildren(measurables, constraints)
        val size = constraints.constrain(getMaxSize(placeables.values))
        return layout(size.width, size.height) {
            // Порядок детей — порядок слоёв, а не порядок измерения.
            measurables.forEach { child ->
                val placeable = placeables.getValue(child)
                val offset = alignment.align(
                    size = IntSize(placeable.width, placeable.height),
                    space = size,
                    layoutDirection = layoutDirection,
                )
                placeable.place(offset)
            }
        }
    }
}

private fun Density.measureChildren(
    measurables: List<Measurable>,
    constraints: Constraints,
): Map<Measurable, Placeable> {
    val widths = mutableListOf<Int>()
    val heights = mutableListOf<Int>()
    // Сначала дети без fill: по их размеру растягиваются остальные.
    return measurables.sortedBy { child -> child.getFillAxisCount() }
        .associateWith { child ->
            val width = child.childLayout
                ?.width
            val height = child.childLayout
                ?.height
            val childConstraints = makeConstraints(
                width = getChildBounds(
                    width,
                    constraints.widthBounds,
                    widths,
                ),
                height = getChildBounds(
                    height,
                    constraints.heightBounds,
                    heights,
                ),
            )
            val placeable = child.measure(childConstraints)
            if (!width.isFill) widths += placeable.width
            if (!height.isFill) heights += placeable.height
            placeable
        }
}

private fun Density.getChildBounds(
    dimension: LayoutDimension?,
    parent: AxisBounds,
    siblingSizes: List<Int>,
): AxisBounds {
    // min родителя ребёнку не передаётся: иначе ребёнок меньше min прижался бы к началу, а не встал по выравниванию.
    val contentBounds = parent.copy(min = 0)
    if (dimension == null || !dimension.isFill) return contentBounds
    val size = getFillSize(
        dimension,
        parent,
        siblingSizes,
    )
    return size?.let { value -> makeExactBounds(value) } ?: contentBounds
}

private fun Measurable.getFillAxisCount(): Int {
    val layout = childLayout
    return listOf(layout?.width, layout?.height).count { dimension -> dimension.isFill }
}

private fun getMaxSize(placeables: Collection<Placeable>): IntSize {
    val width = placeables.maxOfOrNull { child -> child.width }
    val height = placeables.maxOfOrNull { child -> child.height }
    return IntSize(width ?: 0, height ?: 0)
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentOverlay.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout

/**
 * Дети друг над другом. Ребёнок с `fill` получает место родителя, а в родителе по содержимому — размер самого большого
 * ребёнка без `fill`.
 */
@Composable
public fun ComponentOverlay(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    contentAction: @Composable () -> Unit,
) {
    Layout(
        content = contentAction,
        modifier = modifier,
        measurePolicy = OverlayMeasurePolicy(alignment = contentAlignment),
    )
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ComponentSizeSpec*' --tests '*ComponentOverlaySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появились `withComponentSize` и `ComponentOverlay`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Назначать размер ребёнку внутри родителя»

### Задача 8: Место для `fill` у корня экрана
- Изменить: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/rendering/RenderSpec.kt` — случай `fill` у корня
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/ComponentSize.kt` — `withScreenFill`
- Создать: `…/rendering/RenderChild.kt` — вход ребёнка
- Изменить: `…/rendering/Render.kt` — место для корня экрана

- [x] 1. Падающий тест: модель с `fill` занимает всё место 400 × 300. Файл целиком:

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/rendering/RenderSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.compose.core.UiDesign
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.runtime.Interaction
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

private const val ROOT_TAG = "root"

@OptIn(ExperimentalTestApi::class)
class RenderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val interactionConsumer = mockk<(Interaction) -> Unit>()

    given(name = "модель внутри обёртки") {
        val badge = Badge()
        val renderConsumer = mockk<(Component, (Interaction) -> Unit) -> Unit>()
        justRun { renderConsumer(any(), any()) }
        val renderers = ComponentRenderersBridge { component, _, consumer -> renderConsumer(component, consumer) }
        `when` {
            getUiResult({
                UiDesign(SampleTheme(), renderers) { Render(badge, interactionConsumer = interactionConsumer) }
            }) {}
            then {
                verifySequence { renderConsumer(badge, interactionConsumer) }
            }
        }
    }

    shouldReturnTest(
        expected = IntSize(width = 400, height = 300),
        options = TestOptions(name = "fill у корня экрана — всё место"),
    ) {
        val fill = LayoutDimension(sizing = LayoutSizing.Fill)
        val renderers = ComponentRenderersBridge { _, modifier, _ -> Box(modifier.testTag(ROOT_TAG)) }
        getUiResult({
            UiDesign(SampleTheme(), renderers) {
                Box(Modifier.size(width = 400.dp, height = 300.dp)) {
                    Render(
                        Badge(layout = Layout(width = fill, height = fill)),
                        interactionConsumer = interactionConsumer,
                    )
                }
            }
        }) {
            onNodeWithTag(ROOT_TAG).fetchSemanticsNode()
                .size
        }
    }
})
```

- [x] 2. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*RenderSpec*'` — падает: `expected:<400 x 300> but was:<0 x 0>`
- [x] 3. Минимальный код. В `ComponentSize.kt` после `withComponentSize` добавить:
```kotlin
internal fun Modifier.withScreenFill(layout: Layout): Modifier = layout { measurable, constraints ->
    val width = getScreenBounds(layout.width, constraints.widthBounds)
    val height = getScreenBounds(layout.height, constraints.heightBounds)
    val placeable = measurable.measure(makeConstraints(width, height))
    layout(placeable.width, placeable.height) {
        placeable.placeRelative(x = 0, y = 0)
    }
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/rendering/RenderChild.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.compose.core.layout.withChildLayout
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.Render
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует ребёнка внутри другого компонента. Размер `fill` назначает раскладка родителя: `ComponentOverlay` или своя
 * с `getFillSize`.
 */
@Composable
public fun RenderChild(
    component: Component,
    modifier: Modifier = Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    localComponentRenderers.current
        .Render(
            component,
            modifier.withChildLayout(component.layout),
            interactionConsumer,
        )
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/rendering/Render.kt` — файл целиком:
```kotlin
package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.compose.core.layout.withScreenFill
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует модель экрана отрисовщиками из обёртки `UiDesign`. Размер `fill` у корня модели — всё выделенное место.
 */
@Composable
public fun Render(
    component: Component,
    modifier: Modifier = Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    RenderChild(
        component,
        modifier.withScreenFill(component.layout),
        interactionConsumer,
    )
}
```

- [x] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*RenderSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появился `RenderChild`
- [x] 6. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест, код и `api/` вместе: «Выделять место корню экрана»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Размеры `hug`, `fill`, `fixed`, `min`, `max` считаются по `layout` модели (`AxisSizeSpec`, `ComponentOverlaySpec`)
- [x] Крайние случаи: все дети `fill`, ребёнок `fill` в родителе `hug` с `min`, вложенная обёртка, `LazyColumn`, прокрутка, компонент больше места — есть в спеках

## PR 4: Компоненты оформляются по `appearance` модели
**Объём:** пакет `appearance`; 9 файлов

### Задача 9: Вид по состоянию
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceState.kt` — вид по состоянию
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceStateSpec.kt`, `AppearanceStateSpecData.kt` — сочетания состояний

- [x] 1. Тест: `Control`, `Focusable`, `Selectable`; недоступный важнее нажатого и фокуса; обычный вид каждого варианта.

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceStateSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius

fun makeDefaultPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Xs)
}

/** Нажатый или в фокусе. */
fun makeActivePlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.S)
}

fun makeDisabledPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.M)
}

fun makeSelectedPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.L)
}

fun makeSelectedPressedPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Xl)
}

fun makeControl(): Appearance.Control {
    return Appearance.Control(
        default = makeDefaultPlain(),
        pressed = makeActivePlain(),
        disabled = makeDisabledPlain(),
    )
}

fun makeFocusable(): Appearance.Focusable {
    return Appearance.Focusable(
        default = makeDefaultPlain(),
        focused = makeActivePlain(),
        disabled = makeDisabledPlain(),
    )
}

fun makeSelectable(): Appearance.Selectable {
    return Appearance.Selectable(
        unselected = makeControl(),
        selected = Appearance.Control(
            default = makeSelectedPlain(),
            pressed = makeSelectedPressedPlain(),
            disabled = makeDisabledPlain(),
        ),
    )
}
```

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceStateSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class AppearanceStateSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "доступен: ${case.arg1}, нажат или в фокусе: ${case.arg2}" },
        case(
            arg1 = true,
            arg2 = false,
            arg3 = makeDefaultPlain(),
        ),
        case(
            arg1 = true,
            arg2 = true,
            arg3 = makeActivePlain(),
        ),
        case(
            arg1 = false,
            arg2 = false,
            arg3 = makeDisabledPlain(),
        ),
        case(
            arg1 = false,
            arg2 = true,
            arg3 = makeDisabledPlain(),
        ),
    ) { isEnabled, isActive, expected ->
        shouldReturnTest(expected) {
            makeControl().getPlain(isEnabled, isPressed = isActive)
        }
        shouldReturnTest(expected) {
            makeFocusable().getPlain(isEnabled, isFocused = isActive)
        }
    }

    withGivens(
        nameFn = { case -> "выбран: ${case.arg1}, нажат: ${case.arg2}" },
        case(
            arg1 = false,
            arg2 = false,
            arg3 = makeDefaultPlain(),
        ),
        case(
            arg1 = true,
            arg2 = false,
            arg3 = makeSelectedPlain(),
        ),
        case(
            arg1 = true,
            arg2 = true,
            arg3 = makeSelectedPressedPlain(),
        ),
    ) { isSelected, isPressed, expected ->
        shouldReturnTest(expected) {
            makeSelectable().getPlain(
                isSelected,
                isEnabled = true,
                isPressed,
            )
        }
    }

    withGivens(
        nameFn = { case -> "обычный вид: ${case.arg1::class.simpleName}" },
        case(makeDefaultPlain()),
        case(makeControl()),
        case(makeFocusable()),
        case(makeSelectable()),
    ) { appearance ->
        shouldReturnTest(makeDefaultPlain()) {
            appearance.getDefaultPlain()
        }
    }
})
```

- [x] 2. Минимальный код: по функции на вариант `Appearance`. `getDefaultPlain` понадобится вырезу под индикатор (задача 11).

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceState.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance

/**
 * Вид нажимаемого компонента. Недоступный важнее нажатого.
 */
public fun Appearance.Control.getPlain(isEnabled: Boolean, isPressed: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled
        isPressed -> pressed
        else -> default
    }
}

/**
 * Вид компонента с фокусом ввода. Недоступный важнее фокуса.
 */
public fun Appearance.Focusable.getPlain(isEnabled: Boolean, isFocused: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled
        isFocused -> focused
        else -> default
    }
}

/**
 * Вид выбираемого компонента: сначала положение выбора, внутри него — состояние нажатия.
 */
public fun Appearance.Selectable.getPlain(
    isSelected: Boolean,
    isEnabled: Boolean,
    isPressed: Boolean,
): Appearance.Plain {
    val control = if (isSelected) selected else unselected
    return control.getPlain(isEnabled, isPressed)
}

// Вид в обычном состоянии: по нему берётся форма компонента, состояние которого снаружи неизвестно.
internal fun Appearance.getDefaultPlain(): Appearance.Plain {
    return when (this) {
        is Appearance.Plain -> this
        is Appearance.Control -> default
        is Appearance.Focusable -> default
        is Appearance.Selectable -> unselected.default
    }
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceStateSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появились три `getPlain`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Выбирать вид компонента по состоянию»

### Задача 10: Слои оформления
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ComponentAppearance.kt` — слои оформления
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/ScreenPixel.kt` — цвет точки экрана
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ComponentAppearanceSpec.kt`, `ComponentAppearanceSpecData.kt` — порядок слоёв и обрезка

- [x] 1. Тест: цвет точки экрана для каждого слоя, обрезка с `clip` и без, обводка нулевой толщины, тень.

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/ScreenPixel.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntOffset

/**
 * Цвет точки элемента с меткой [tag].
 *
 * Исключение KT-TEST-6: Compose отдаёт снимок экрана картинкой, а сравнить можно только цвет точки.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.getScreenPixel(tag: String, point: IntOffset): Color {
    val pixels = onNodeWithTag(tag).captureToImage()
        .toPixelMap()
    return pixels[point.x, point.y]
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ComponentAppearanceSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.appearance.AppearanceStroke
import io.github.nakulov.uidesign.foundation.borderwidth.BorderWidth
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.github.nakulov.uidesign.runtime.ColorValue

fun makeRoundedAppearance(): Appearance.Plain {
    return Appearance.Plain(background = makeFill(hex = "#FF0000"), cornerRadius = CornerRadius.Xl)
}

fun makeOverlayAppearance(): Appearance.Plain {
    return makeRoundedAppearance().copy(overlay = makeFill(hex = "#0000FF"))
}

fun makeStrokeAppearance(width: BorderWidth): Appearance.Plain {
    return makeOverlayAppearance().copy(
        stroke = AppearanceStroke(width = width, color = makeColor(hex = "#00FF00")),
    )
}

fun makeShadowAppearance(): Appearance.Plain {
    return makeRoundedAppearance().copy(shadow = Elevation.Xl)
}

/** Середина компонента. */
fun makeCenterPoint(): IntOffset {
    return IntOffset(x = 90, y = 90)
}

/** Чёрный квадрат содержимого. */
fun makeContentPoint(): IntOffset {
    return IntOffset(x = 55, y = 55)
}

/** Угол компонента, который срезает скругление. */
fun makeCornerPoint(): IntOffset {
    return IntOffset(x = 41, y = 41)
}

private fun makeFill(hex: String): AppearanceFill {
    return AppearanceFill.Solid(value = makeColor(hex))
}

private fun makeColor(hex: String): ColorRole {
    return ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ComponentAppearanceSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getScreenPixel
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.foundation.borderwidth.BorderWidth
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be

private const val SCREEN_TAG = "screen"

@OptIn(ExperimentalTestApi::class)
class ComponentAppearanceSpec : BehaviorSpec({
    // Белый экран 180, на нём компонент 100 с отступом 40; содержимое — чёрный квадрат 20 в углу компонента.
    val screen = Modifier.testTag(SCREEN_TAG)
        .background(Color.White)
        .size(size = 180.dp)
    val content = Modifier.size(size = 20.dp)
        .background(Color.Black)

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "фон",
            arg2 = makeRoundedAppearance(),
            arg3 = makeCenterPoint(),
            arg4 = be(Color.Red),
        ),
        case(
            arg1 = "без фона — прозрачный",
            arg2 = Appearance.Plain(),
            arg3 = makeCenterPoint(),
            arg4 = be(Color.White),
        ),
        case(
            arg1 = "содержимое над фоном",
            arg2 = makeRoundedAppearance(),
            arg3 = makeContentPoint(),
            arg4 = be(Color.Black),
        ),
        case(
            arg1 = "наложение над содержимым",
            arg2 = makeOverlayAppearance(),
            arg3 = makeContentPoint(),
            arg4 = be(Color.Blue),
        ),
        case(
            arg1 = "наложение обрезано по скруглению и без clip",
            arg2 = makeOverlayAppearance(),
            arg3 = makeCornerPoint(),
            arg4 = be(Color.Black),
        ),
        case(
            arg1 = "содержимое с clip обрезано по скруглению",
            arg2 = makeRoundedAppearance().copy(clip = true),
            arg3 = makeCornerPoint(),
            arg4 = be(Color.White),
        ),
        case(
            arg1 = "обводка над наложением",
            arg2 = makeStrokeAppearance(BorderWidth.L),
            arg3 = IntOffset(x = 41, y = 90),
            arg4 = be(Color.Green),
        ),
        case(
            arg1 = "обводка нулевой толщины не рисуется",
            arg2 = makeStrokeAppearance(BorderWidth.Zero),
            arg3 = IntOffset(x = 40, y = 90),
            arg4 = be(Color.Blue),
        ),
        case(
            arg1 = "тень видна под компонентом",
            arg2 = makeShadowAppearance(),
            arg3 = IntOffset(x = 90, y = 145),
            arg4 = be(Color.White).invert(),
        ),
    ) { name, appearance, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val component = Modifier.padding(all = 40.dp)
                .size(size = 100.dp)
                .withComponentAppearance(appearance, SampleTheme())
            getUiResult({
                Box(screen) {
                    Box(component) { Box(content) }
                }
            }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }
})
```

- [x] 2. Минимальный код: слои в порядке модели.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ComponentAppearance.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.getColor
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.appearance.AppearanceStroke
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.elevation.Elevation

/**
 * Слои оформления снизу вверх: тень, фон, содержимое, наложение, обводка. Наложение обрезается по скруглению всегда,
 * содержимое — только с `clip`.
 */
public fun Modifier.withComponentAppearance(appearance: Appearance.Plain, theme: ComponentTheme): Modifier {
    val shape = makeShape(appearance.cornerRadius)
    val background = appearance.background
        ?.let { fill -> theme.getColor(fill) }
    val overlay = appearance.overlay
        ?.let { fill -> theme.getColor(fill) }
    return withShadow(
        appearance.shadow,
        shape,
        theme,
    )
        .background(background ?: Color.Transparent, shape)
        .withStroke(
            appearance.stroke,
            shape,
            theme,
        )
        .withOverlay(overlay, shape)
        .withClip(appearance.clip, shape)
}

// Радиус больше половины меньшей стороны Compose уменьшает сам, поэтому full даёт полукруги.
private fun makeShape(cornerRadius: CornerRadius?): Shape {
    val radius = cornerRadius?.value ?: 0
    return RoundedCornerShape(radius.dp)
}

private fun ComponentTheme.getColor(fill: AppearanceFill): Color {
    return when (fill) {
        is AppearanceFill.Solid -> getColor(fill.value)
    }
}

private fun Modifier.withShadow(
    elevation: Elevation?,
    shape: Shape,
    theme: ComponentTheme,
): Modifier {
    val style = elevation?.value ?: return this
    val shadow = Shadow(
        radius = style.blur
            .dp,
        color = theme.getColor(style.color),
        spread = style.spread
            .dp,
        offset = makeOffset(style.offsetX, style.offsetY),
    )
    return dropShadow(shape, shadow)
}

private fun makeOffset(x: Float, y: Float): DpOffset = DpOffset(x.dp, y.dp)

private fun Modifier.withStroke(
    stroke: AppearanceStroke?,
    shape: Shape,
    theme: ComponentTheme,
): Modifier {
    val borderWidth = stroke?.width ?: return this
    val width = borderWidth.value
    // border с нулевой толщиной рисует линию в один пиксель.
    if (width == 0) return this
    return border(
        width.dp,
        theme.getColor(stroke.color),
        shape,
    )
}

private fun Modifier.withOverlay(color: Color?, shape: Shape): Modifier {
    if (color == null) return this
    return drawWithContent {
        drawContent()
        val outline = shape.createOutline(
            size,
            layoutDirection,
            density = this,
        )
        drawOutline(outline, color)
    }
}

private fun Modifier.withClip(isClipped: Boolean, shape: Shape): Modifier {
    if (!isClipped) return this
    return clip(shape)
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ComponentAppearanceSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появился `withComponentAppearance`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Рисовать оформление компонента»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Компонент оформлен по `appearance`: слои в порядке модели, вид по состоянию (`ComponentAppearanceSpec`, `AppearanceStateSpec`)
- [x] Крайние случаи: нет фона, обводка нулевой толщины, наложение без `clip`, недоступный и нажатый сразу — есть в спеках

## PR 5: Модуль компонента получает коробку одним вызовом
**Объём:** пакеты `event` и `indicator`, `ComponentRoot`, плагин компонента, правила проекта; 20 файлов

### Задача 11: Место индикатора и форма выреза
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorForm.kt` — место и форма
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorFormSpec.kt`, `IndicatorFormSpecData.kt` — углы, письмо справа налево, зазор

- [x] 1. Тест: вершина прямого угла в обоих направлениях письма, середина дуги, форма с зазором и без.

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorFormSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.spacing.Spacing

fun makeCarrierSize(): IntSize {
    return IntSize(width = 200, height = 100)
}

fun makeBadgeIndicator(cornerRadius: CornerRadius?, gap: Spacing?): ComponentIndicator {
    return ComponentIndicator(
        anchor = ComponentIndicatorAnchor.TopEnd,
        content = Badge(appearance = Appearance.Plain(cornerRadius = cornerRadius)),
        gap = gap,
    )
}
```

`uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorFormSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class IndicatorFormSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "вершина прямого угла: ${case.arg1}, ${case.arg2}" },
        case(
            arg1 = ComponentIndicatorAnchor.TopStart,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset.Zero,
        ),
        case(
            arg1 = ComponentIndicatorAnchor.TopEnd,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset(x = 200f, y = 0f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.BottomStart,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset(x = 0f, y = 100f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.BottomEnd,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset(x = 200f, y = 100f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.TopStart,
            arg2 = LayoutDirection.Rtl,
            arg3 = Offset(x = 200f, y = 0f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.BottomEnd,
            arg2 = LayoutDirection.Rtl,
            arg3 = Offset(x = 0f, y = 100f),
        ),
    ) { anchor, direction, expected ->
        shouldReturnTest(expected) {
            anchor.getPoint(
                makeCarrierSize(),
                cornerRadius = 0f,
                direction,
            )
        }
    }

    // Середина дуги: 0,29 радиуса от обеих сторон.
    withGivens(
        nameFn = { case -> "середина дуги, радиус: ${case.arg1}" },
        case(arg1 = 40f, arg2 = IntOffset(x = 12, y = 12)),
        case(arg1 = 9999f, arg2 = IntOffset(x = 15, y = 15)),
    ) { radius, expected ->
        shouldReturnTest(expected) {
            val point = ComponentIndicatorAnchor.TopStart.getPoint(
                makeCarrierSize(),
                radius,
                LayoutDirection.Ltr,
            )
            point.toTopLeft(IntSize.Zero)
        }
    }

    shouldReturnTest(expected = IntOffset(x = 190, y = -10), options = TestOptions(name = "центр — в точке угла")) {
        Offset(x = 200f, y = 0f).toTopLeft(IntSize(width = 20, height = 20))
    }

    withGivens(
        nameFn = { case -> "форма выреза: радиус ${case.arg1}, зазор ${case.arg2}" },
        case(
            arg1 = CornerRadius.S,
            arg2 = Spacing.Xs,
            arg3 = RoundedCornerShape(size = 12.dp),
        ),
        case(
            arg1 = CornerRadius.S,
            arg2 = null,
            arg3 = RoundedCornerShape(size = 8.dp),
        ),
        case(
            arg1 = null,
            arg2 = Spacing.Xs,
            arg3 = RectangleShape,
        ),
    ) { radius, gap, expected ->
        shouldReturnTest(expected) {
            makeBadgeIndicator(radius, gap).getCutoutShape()
        }
    }
})
```

- [x] 2. Минимальный код: точка угла и форма выреза.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorForm.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import io.github.nakulov.uidesign.compose.core.appearance.getDefaultPlain
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import kotlin.math.sqrt

// Середина дуги отстоит от обеих сторон угла на r · (1 − 1/√2).
private val ARC_MIDDLE = 1 - 1 / sqrt(x = 2f)

// Центр индикатора — в вершине прямого угла или в середине дуги скруглённого. Радиус — в пикселях.
internal fun ComponentIndicatorAnchor.getPoint(
    carrier: IntSize,
    cornerRadius: Float,
    layoutDirection: LayoutDirection,
): Offset {
    val inset = cornerRadius.coerceAtMost(minOf(carrier.width, carrier.height) / 2f) * ARC_MIDDLE
    val isStart = this == ComponentIndicatorAnchor.TopStart || this == ComponentIndicatorAnchor.BottomStart
    val isTop = this == ComponentIndicatorAnchor.TopStart || this == ComponentIndicatorAnchor.TopEnd
    val isLeft = isStart == (layoutDirection == LayoutDirection.Ltr)
    return Offset(
        x = if (isLeft) inset else carrier.width - inset,
        y = if (isTop) inset else carrier.height - inset,
    )
}

internal fun Offset.toTopLeft(size: IntSize): IntOffset {
    val half = Offset(size.width / 2f, size.height / 2f)
    return (this - half).round()
}

// Форма индикатора, расширенная на зазор. Прямые углы остаются прямыми.
internal fun ComponentIndicator.getCutoutShape(): Shape {
    val appearance = content.appearance
        .getDefaultPlain()
    val radius = appearance.cornerRadius
        ?.value ?: 0
    val space = gap?.value ?: 0
    return if (radius == 0) {
        RectangleShape
    } else {
        RoundedCornerShape((radius + space).dp)
    }
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*IndicatorFormSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`; публичный API не изменился, `updateKotlinAbi` не нужна
- [x] 5. Коммит — тест и код вместе: «Считать место и форму индикатора»

### Задача 12: Готовый корень компонента
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/event/ComponentPress.kt`, `…/event/PressModifier.kt`, `…/event/ForwardedPress.kt` — нажатия
- Создать: `…/indicator/IndicatorCutout.kt`, `…/indicator/CutoutModifier.kt`, `…/indicator/IndicatorMeasurePolicy.kt`, `…/indicator/IndicatorLayout.kt` — индикаторы с вырезом
- Создать: `…/ComponentRoot.kt` — готовый корень
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/SampleScreen.kt`, `ComponentRootSpec.kt`, `ComponentRootSpecData.kt` — нажатия, вырез, индикаторы

Нажатия и индикаторы — одной задачей: касание индикатора передаётся носителю, проверить их можно только вместе в корне.

- [x] 1. Тест: нажатия на носитель, бейдж, вырез и карточку под ним; долгое нажатие, в том числе без `LongPress`; выключенный; состояние «нажат» и его отмена, когда бейдж исчез под пальцем; размер; вид с вырезом и тенью.

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/SampleScreen.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.compose.core.appearance.getDefaultPlain
import io.github.nakulov.uidesign.compose.core.event.ComponentPress
import io.github.nakulov.uidesign.compose.core.layout.ComponentOverlay
import io.github.nakulov.uidesign.compose.core.rendering.ComponentRenderersBridge
import io.github.nakulov.uidesign.compose.core.rendering.Render
import io.github.nakulov.uidesign.compose.core.rendering.RenderChild
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentId
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Белый экран 300 с отступом 40: любой компонент — коробка из [ComponentRoot], как в модуле компонента.
 *
 * Исключение KT-TEST-6: заменяет модули компонентов, от которых core не зависит. Мок здесь не подходит: отрисовка —
 * `@Composable`.
 */
@Composable
fun SampleScreen(
    component: Component,
    isCarrierEnabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    interactionConsumer: (Interaction) -> Unit = {},
) {
    val renderers = ComponentRenderersBridge { model, modifier, consumer ->
        val container = model as? Container
        val press = ComponentPress(
            interactionFunction = { event -> makeInteraction(event) },
            isEnabled = isCarrierEnabled || model.id != ComponentId(value = CARRIER_ID),
            events = container?.events,
            interactionSource = interactionSource,
        )
        ComponentRoot(
            component = model,
            appearance = model.appearance
                .getDefaultPlain(),
            modifier = modifier,
            interactionConsumer = consumer,
            press = press,
        ) {
            ComponentOverlay {
                container?.children
                    ?.forEach { child -> RenderChild(child, interactionConsumer = consumer) }
            }
        }
    }
    val screen = Modifier.testTag(SCREEN_TAG)
        .background(Color.White)
        .size(size = 300.dp)
        .padding(all = 40.dp)
    UiDesign(SampleTheme(), renderers) {
        Box(screen) { Render(component, interactionConsumer = interactionConsumer) }
    }
}

private fun makeInteraction(event: ContainerEvent): Interaction {
    return when (event) {
        is ContainerEvent.Click -> ContainerInteraction.Click(event = event)
        is ContainerEvent.LongPress -> ContainerInteraction.LongPress(event = event)
    }
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/ComponentRootSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.geometry.Offset
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerArrangement
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.components.container.ContainerVerticalAlignment
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentId
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.github.nakulov.uidesign.foundation.size.Size
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.github.nakulov.uidesign.runtime.ColorValue
import io.github.nakulov.uidesign.runtime.Interaction

const val SCREEN_TAG = "screen"
const val CARRIER_ID = "carrier"

/** Носитель 100 с красным фоном; в правом верхнем углу — синий бейдж 20 с зазором 4. */
fun makeCarrier(events: Set<ContainerEvent>?): Container {
    return makeCarrierWith(events, makeBadge())
}

/** Вместо бейджа — индикатор со своими событиями. */
fun makeActiveBadgeCarrier(events: Set<ContainerEvent>, badgeEvents: Set<ContainerEvent>): Container {
    return makeCarrierWith(events, makeContainer(size = 20).copy(events = badgeEvents))
}

/** С тенью; зелёное содержимое шире носителя и выступает за него вправо. */
fun makeShadowCarrier(): Container {
    val carrier = makeCarrier(events = null)
    return carrier.copy(
        appearance = makeAppearance(hex = "#FF0000").copy(shadow = Elevation.Xl),
        children = listOf(makeWideChild()),
    )
}

fun makeCard(events: Set<ContainerEvent>, child: Component): Container {
    return makeContainer(size = 200).copy(
        appearance = Appearance.Plain(),
        events = events,
        children = listOf(child),
    )
}

fun makeSentClick(event: ContainerEvent.Click): List<Interaction> {
    return listOf(ContainerInteraction.Click(event = event))
}

fun makeSentLongPress(event: ContainerEvent.LongPress): List<Interaction> {
    return listOf(ContainerInteraction.LongPress(event = event))
}

fun makeCarrierPoint(): Offset {
    return Offset(x = 90f, y = 90f)
}

/** Часть бейджа внутри носителя. */
fun makeBadgePoint(): Offset {
    return Offset(x = 136f, y = 44f)
}

/** Часть бейджа за границей носителя. */
fun makeOuterBadgePoint(): Offset {
    return Offset(x = 146f, y = 34f)
}

/** Зазор между бейджем и носителем. */
fun makeGapPoint(): Offset {
    return Offset(x = 128f, y = 45f)
}

private fun makeCarrierWith(events: Set<ContainerEvent>?, badge: Component): Container {
    return makeContainer(size = 100).copy(
        id = ComponentId(value = CARRIER_ID),
        events = events,
        indicators = listOf(makeIndicator(badge)),
    )
}

private fun makeBadge(): Badge {
    return Badge(layout = makeLayout(size = 20), appearance = makeAppearance(hex = "#0000FF"))
}

private fun makeWideChild(): Container {
    return makeContainer(size = 50).copy(
        layout = makeLayout(size = 50).copy(width = makeDimension(size = 180)),
        appearance = makeAppearance(hex = "#00FF00"),
    )
}

private fun makeContainer(size: Int): Container {
    return Container(
        layout = makeLayout(size),
        appearance = makeAppearance(hex = "#FF0000"),
        arrangement = ContainerArrangement.Overlay(
            horizontal = ContainerHorizontalAlignment.Start,
            vertical = ContainerVerticalAlignment.Top,
        ),
    )
}

private fun makeIndicator(content: Component): ComponentIndicator {
    return ComponentIndicator(
        anchor = ComponentIndicatorAnchor.TopEnd,
        content = content,
        gap = Spacing.Xs,
    )
}

private fun makeLayout(size: Int): Layout {
    return Layout(width = makeDimension(size), height = makeDimension(size))
}

private fun makeDimension(size: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
}

private fun makeAppearance(hex: String): Appearance.Plain {
    val color = ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
    return Appearance.Plain(background = AppearanceFill.Solid(value = color))
}
```

`uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/ComponentRootSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.runtime.Interaction
import io.github.nakulov.uidesign.runtime.Payload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be
import io.mockk.mockk

// Дольше задержки, с которой Compose показывает нажатие.
private const val PRESS_MILLIS = 200L

@OptIn(ExperimentalTestApi::class)
class ComponentRootSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val click = ContainerEvent.Click(payload = mockk<Payload>())
    val cardClick = ContainerEvent.Click(payload = mockk<Payload>())
    val longPress = ContainerEvent.LongPress(payload = mockk<Payload>())
    val pressable = makeCarrier(events = setOf(click, longPress))
    val longPressable = makeCarrier(events = setOf(longPress))

    withGivens(
        nameFn = { case -> "нажатие: ${case.arg1}" },
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на бейдж без событий — получает носитель",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на бейдж за границей носителя — получает носитель",
            arg2 = pressable,
            arg3 = makeOuterBadgePoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на вырез — не получает никто",
            arg2 = pressable,
            arg3 = makeGapPoint(),
            arg4 = emptyList(),
        ),
        case(
            arg1 = "на вырез в карточке — получает карточка",
            arg2 = makeCard(events = setOf(click), child = longPressable),
            arg3 = makeGapPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на индикатор со своими событиями",
            arg2 = makeActiveBadgeCarrier(events = setOf(longPress), badgeEvents = setOf(click)),
            arg3 = makeBadgePoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "только долгое нажатие, касание короткое",
            arg2 = longPressable,
            arg3 = makeCarrierPoint(),
            arg4 = emptyList(),
        ),
        case(
            arg1 = "на носитель в карточке — карточка не получает",
            arg2 = makeCard(events = setOf(cardClick), child = pressable),
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "только долгое нажатие в карточке, касание короткое",
            arg2 = makeCard(events = setOf(click), child = longPressable),
            arg3 = makeCarrierPoint(),
            arg4 = emptyList(),
        ),
        case(
            arg1 = "без событий — получает карточка",
            arg2 = makeCard(events = setOf(click), child = makeCarrier(events = null)),
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val sent = mutableListOf<Interaction>()
            getUiResult({ SampleScreen(component) { interaction -> sent += interaction } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
                sent.toList()
            }
        }
    }

    withGivens(
        nameFn = { case -> "долгое нажатие: ${case.arg1}" },
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
            arg4 = makeSentLongPress(longPress),
        ),
        case(
            arg1 = "на бейдж — получает носитель",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
            arg4 = makeSentLongPress(longPress),
        ),
        case(
            arg1 = "на носитель только с Click",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на бейдж, у носителя только Click",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeBadgePoint(),
            arg4 = makeSentClick(click),
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val sent = mutableListOf<Interaction>()
            getUiResult({ SampleScreen(component) { interaction -> sent += interaction } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { longClick(point) }
                sent.toList()
            }
        }
    }

    withGivens(
        nameFn = { case -> "выключенный носитель: ${case.arg1}" },
        case(
            arg1 = "нажатие на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
        ),
        case(
            arg1 = "нажатие на бейдж",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
        ),
        case(
            arg1 = "в карточке — карточка не получает",
            arg2 = makeCard(events = setOf(cardClick), child = pressable),
            arg3 = makeCarrierPoint(),
        ),
    ) { name, component, point ->
        shouldReturnTest(emptyList(), options = TestOptions(name)) {
            val sent = mutableListOf<Interaction>()
            getUiResult({
                SampleScreen(component, isCarrierEnabled = false) { interaction -> sent += interaction }
            }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
                sent.toList()
            }
        }
    }

    withGivens(
        nameFn = { case -> "носитель нажат, палец на экране: ${case.arg1}" },
        case(arg1 = "на носителе", arg2 = makeCarrierPoint()),
        case(arg1 = "на бейдже", arg2 = makeBadgePoint()),
    ) { name, point ->
        shouldReturnTest(listOf(true, false), options = TestOptions(name)) {
            val source = MutableInteractionSource()
            val states = mutableListOf<Boolean>()
            getUiResult({
                val isPressed = source.collectIsPressedAsState()
                states += isPressed.value
                SampleScreen(pressable, interactionSource = source)
            }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { down(point) }
                mainClock.advanceTimeBy(PRESS_MILLIS)
                waitForIdle()
                val held = states.last()
                onNodeWithTag(SCREEN_TAG).performTouchInput { up() }
                waitForIdle()
                listOf(held, states.last())
            }
        }
    }

    shouldReturnTest(
        expected = listOf(true, false),
        options = TestOptions(name = "бейдж исчез под пальцем — носитель не остаётся нажатым"),
    ) {
        val source = MutableInteractionSource()
        val states = mutableListOf<Boolean>()
        val shown = mutableStateOf(pressable)
        getUiResult({
            val isPressed = source.collectIsPressedAsState()
            states += isPressed.value
            SampleScreen(shown.value, interactionSource = source)
        }) {
            onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeBadgePoint()) }
            mainClock.advanceTimeBy(PRESS_MILLIS)
            waitForIdle()
            val held = states.last()
            shown.value = pressable.copy(indicators = null)
            waitForIdle()
            listOf(held, states.last())
        }
    }

    shouldReturnTest(
        expected = IntSize(width = 100, height = 100),
        options = TestOptions(name = "индикатор не меняет размер носителя, метка теста — id"),
    ) {
        getUiResult({ SampleScreen(pressable) }) {
            onNodeWithTag(CARRIER_ID).fetchSemanticsNode()
                .size
        }
    }

    withGivens(
        nameFn = { case -> "вид: ${case.arg1}" },
        case(
            arg1 = "фон носителя",
            arg2 = IntOffset(x = 90, y = 110),
            arg3 = be(Color.Red),
        ),
        case(
            arg1 = "бейдж за границей носителя",
            arg2 = IntOffset(x = 146, y = 34),
            arg3 = be(Color.Blue),
        ),
        case(
            arg1 = "вырез — и в фоне, и в тени",
            arg2 = IntOffset(x = 128, y = 45),
            arg3 = be(Color.White),
        ),
        case(
            arg1 = "содержимое без clip видно за носителем",
            arg2 = IntOffset(x = 200, y = 80),
            arg3 = be(Color.Green),
        ),
        case(
            arg1 = "тень на месте",
            arg2 = IntOffset(x = 90, y = 145),
            arg3 = be(Color.White).invert(),
        ),
    ) { name, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(makeShadowCarrier()) }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }
})
```

- [x] 2. Минимальный код: нажатия, индикаторы, корень.

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/event/ComponentPress.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.interaction.MutableInteractionSource
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Нажатия компонента: события из модели и то, как компонент превращает своё событие в [Interaction]. По
 * [interactionSource] компонент узнаёт, что нажат.
 */
public data class ComponentPress<E : Event>(
    val interactionFunction: (E) -> Interaction,
    val isEnabled: Boolean = true,
    val events: Set<E>? = null,
    val interactionSource: MutableInteractionSource? = null,
)

// Выключенный компонент тоже нажимаемый: касание он не пропускает к внешнему.
internal val ComponentPress<*>?.isPressable: Boolean
    get() = this != null && (!isEnabled || hasLongPress || hasEvent { event -> event is Event.Click })

internal val ComponentPress<*>?.hasLongPress: Boolean
    get() = this != null && hasEvent { event -> event is Event.LongPress }

internal fun <E : Event> ComponentPress<E>.getAction(
    interactionConsumer: (Interaction) -> Unit,
    eventPredicate: (Event) -> Boolean,
): (() -> Unit)? {
    val event = events?.find(eventPredicate) ?: return null
    return { interactionConsumer(interactionFunction(event)) }
}

private fun ComponentPress<*>.hasEvent(eventPredicate: (Event) -> Boolean): Boolean {
    return events.orEmpty()
        .any(eventPredicate)
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/event/PressModifier.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Обрабатывает `Click` и `LongPress` из событий компонента. Нет ни одного — компонент не нажимается, и касание получает
 * внешний. Выключенный компонент касание не пропускает.
 */
public fun Modifier.withComponentPress(
    press: ComponentPress<*>?,
    interactionConsumer: (Interaction) -> Unit,
): Modifier {
    if (press == null || !press.isPressable) return this
    return combinedClickable(
        interactionSource = press.interactionSource,
        // Вид нажатия задаёт appearance модели, своей ряби нет.
        indication = null,
        enabled = press.isEnabled,
        onLongClick = press.getAction(interactionConsumer) { event -> event is Event.LongPress },
        onClick = press.getAction(interactionConsumer) { event -> event is Event.Click } ?: {},
    )
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/event/ForwardedPress.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.gestures.PressGestureScope
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

// Передаёт компоненту касания его части, нарисованной отдельно, например индикатора без своих событий. Для чтения с
// экрана и клавиатуры это не вторая кнопка: их обслуживает withComponentPress. Значения приходят через функции: новая
// лямбда при перерисовке не должна прерывать начатое нажатие.
internal fun Modifier.withForwardedPress(
    pressSupplier: () -> ComponentPress<*>?,
    consumerSupplier: () -> (Interaction) -> Unit,
    isPressable: Boolean,
    hasLongPress: Boolean,
): Modifier {
    if (!isPressable) return this
    val longPressConsumer = { _: Offset ->
        pressSupplier().send(consumerSupplier()) { event -> event is Event.LongPress }
    }
    return pointerInput(hasLongPress) {
        detectTapGestures(
            onPress = { position -> emitPress(pressSupplier(), position) },
            // Без LongPress долгое касание — обычный Click, как у самого компонента.
            onLongPress = longPressConsumer.takeIf { hasLongPress },
            onTap = {
                pressSupplier().send(consumerSupplier()) { event -> event is Event.Click }
            },
        )
    }
}

private suspend fun PressGestureScope.emitPress(press: ComponentPress<*>?, position: Offset) {
    if (press == null || !press.isEnabled) return
    val source = press.interactionSource ?: return
    val interaction = PressInteraction.Press(position)
    var end: PressInteraction = PressInteraction.Cancel(interaction)
    source.emit(interaction)
    try {
        if (tryAwaitRelease()) end = PressInteraction.Release(interaction)
    } finally {
        // Часть могла исчезнуть под пальцем: ожидание отменено, но компонент не должен остаться нажатым.
        source.tryEmit(end)
    }
}

private fun ComponentPress<*>?.send(interactionConsumer: (Interaction) -> Unit, eventPredicate: (Event) -> Boolean) {
    if (this == null || !isEnabled) return
    getAction(interactionConsumer, eventPredicate)?.invoke()
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorCutout.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

// Вырез под индикатор в координатах носителя.
internal data class IndicatorCutout(
    val offset: IntOffset,
    val size: IntSize,
    val shape: Shape,
)

// Индикатор стоит по центру своего выреза.
internal fun IndicatorCutout.getContentOffset(content: IntSize): IntOffset {
    return offset + IntOffset((size.width - content.width) / 2, (size.height - content.height) / 2)
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/CutoutModifier.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize

// Вырезает индикаторы из всего, что рисует носитель, вместе с тенью. Не слоем: слой обрезал бы и содержимое, которое
// выступает за носитель, а его обрезает только clip модели.
internal fun Modifier.withIndicatorCutouts(cutoutsSupplier: () -> List<IndicatorCutout>): Modifier = drawWithContent {
    val path = Path()
    cutoutsSupplier().forEach { cutout ->
        val size = cutout.size
        val outline = cutout.shape
            .createOutline(
                size.toSize(),
                layoutDirection,
                density = this,
            )
        val form = Path()
        form.addOutline(outline)
        val offset = cutout.offset
        path.addPath(form, offset.toOffset())
    }
    clipPath(path, ClipOp.Difference) {
        this@drawWithContent.drawContent()
    }
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorMeasurePolicy.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius

// Три содержимых: носитель, области вырезов, индикаторы; у второго и третьего — по узлу на индикатор. Размер — только
// носителя.
internal class IndicatorMeasurePolicy(
    private val indicators: List<ComponentIndicator>,
    private val cornerRadius: CornerRadius?,
    private val cutoutsConsumer: (List<IndicatorCutout>) -> Unit,
) : MultiContentMeasurePolicy {

    override fun MeasureScope.measure(measurables: List<List<Measurable>>, constraints: Constraints): MeasureResult {
        val (carriers, holes, contents) = measurables
        val carrier = carriers.first()
            .measure(constraints)
        val radius = cornerRadius?.value ?: 0
        val placeables = contents.map { content -> content.measure(Constraints()) }
        val cutouts = indicators.zip(placeables) { indicator, content ->
            makeCutout(
                indicator = indicator,
                content = content.intSize,
                carrier = carrier.intSize,
                cornerRadius = radius.dp,
            )
        }
        cutoutsConsumer(cutouts.filterIndexed { index, _ -> indicators[index].gap != null })
        val holePlaceables = holes.zip(cutouts) { hole, cutout -> hole.measure(makeFixedConstraints(cutout.size)) }
        return layout(carrier.width, carrier.height) {
            carrier.place(IntOffset.Zero)
            holePlaceables.zip(cutouts) { hole, cutout -> hole.place(cutout.offset) }
            placeables.zip(cutouts) { content, cutout -> content.place(cutout.getContentOffset(content.intSize)) }
        }
    }
}

private fun MeasureScope.makeCutout(
    indicator: ComponentIndicator,
    content: IntSize,
    carrier: IntSize,
    cornerRadius: Dp,
): IndicatorCutout {
    val gap = indicator.gap
        ?.value ?: 0
    val space = gap.dp
        .roundToPx() * 2
    val size = IntSize(content.width + space, content.height + space)
    val point = indicator.anchor
        .getPoint(
            carrier,
            cornerRadius.toPx(),
            layoutDirection,
        )
    return IndicatorCutout(
        offset = point.toTopLeft(size),
        size = size,
        shape = indicator.getCutoutShape(),
    )
}

private fun makeFixedConstraints(size: IntSize): Constraints = Constraints.fixed(size.width, size.height)

private val Placeable.intSize: IntSize
    get() = IntSize(width, height)
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorLayout.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import io.github.nakulov.uidesign.compose.core.rendering.RenderChild
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.runtime.Interaction

// Носитель с индикаторами у углов. Размер — только носителя. touchModifier получают индикаторы без своих событий.
@Composable
internal fun IndicatorLayout(
    indicators: List<ComponentIndicator>,
    cornerRadius: CornerRadius?,
    touchModifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
    modifier: Modifier,
    carrierAction: @Composable () -> Unit,
) {
    // Размер индикаторов известен только после измерения, а вырез читает его при рисовании.
    var cutouts by remember { mutableStateOf(emptyList<IndicatorCutout>()) }
    Layout(
        contents = listOf(
            { Box(Modifier.withIndicatorCutouts { cutouts }, propagateMinConstraints = true) { carrierAction() } },
            { indicators.forEach { indicator -> CutoutHole(indicator) } },
            {
                indicators.forEach { indicator ->
                    IndicatorContent(
                        indicator,
                        touchModifier,
                        interactionConsumer,
                    )
                }
            },
        ),
        modifier = modifier,
        measurePolicy = IndicatorMeasurePolicy(indicators, cornerRadius) { value -> cutouts = value },
    )
}

@Composable
private fun IndicatorContent(
    indicator: ComponentIndicator,
    touchModifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val content = indicator.content
    val modifier = if (content.events == null) touchModifier else Modifier
    Box(modifier) { RenderChild(content, interactionConsumer = interactionConsumer) }
}

// Нажатие на вырез до носителя не доходит: узел сверху забирает касание, но не поглощает — его получает то, что видно
// сквозь вырез.
@Composable
private fun CutoutHole(indicator: ComponentIndicator) {
    val hole = Modifier.clip(indicator.getCutoutShape())
        .pointerInput(Unit) {}
    val modifier = if (indicator.gap == null) Modifier else hole
    Box(modifier)
}
```

`uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/ComponentRoot.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.nakulov.uidesign.compose.core.appearance.withComponentAppearance
import io.github.nakulov.uidesign.compose.core.event.ComponentPress
import io.github.nakulov.uidesign.compose.core.event.hasLongPress
import io.github.nakulov.uidesign.compose.core.event.isPressable
import io.github.nakulov.uidesign.compose.core.event.withComponentPress
import io.github.nakulov.uidesign.compose.core.event.withForwardedPress
import io.github.nakulov.uidesign.compose.core.indicator.IndicatorLayout
import io.github.nakulov.uidesign.compose.core.layout.withComponentPadding
import io.github.nakulov.uidesign.compose.core.layout.withComponentSize
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentId
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Коробка компонента: размеры, отступы, оформление, нажатия и индикаторы базовой модели. Модуль компонента рисует
 * только [contentAction]. [appearance] — вид в текущем состоянии, его выбирает `getPlain`; без [press] компонент не
 * нажимается.
 */
@Composable
public fun ComponentRoot(
    component: Component,
    appearance: Appearance.Plain,
    modifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
    press: ComponentPress<*>? = null,
    contentAction: @Composable () -> Unit,
) {
    val currentPress by rememberUpdatedState(press)
    val currentConsumer by rememberUpdatedState(interactionConsumer)
    IndicatorLayout(
        indicators = component.indicators
            .orEmpty(),
        cornerRadius = appearance.cornerRadius,
        touchModifier = Modifier.withForwardedPress(
            pressSupplier = { currentPress },
            consumerSupplier = { currentConsumer },
            isPressable = press.isPressable,
            hasLongPress = press.hasLongPress,
        ),
        interactionConsumer = interactionConsumer,
        modifier = modifier.withTestTag(component.id)
            .withComponentSize(component.layout),
    ) {
        Box(
            modifier = Modifier.withComponentPress(press, interactionConsumer)
                .withComponentAppearance(appearance, localComponentTheme.current)
                .withComponentPadding(component.padding),
            propagateMinConstraints = true,
        ) {
            contentAction()
        }
    }
}

private fun Modifier.withTestTag(id: ComponentId?): Modifier {
    if (id == null) return this
    return testTag(id.value)
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ComponentRootSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/` появились `ComponentRoot`, `ComponentPress` и `withComponentPress`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и `api/` вместе: «Добавить готовый корень компонента»

### Задача 13: Плагин компонента подключает `core`
- Изменить: `build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts` — `uidesign.shared` и `core`
- Изменить: `docs/project/modules.md` — что даёт плагин компонента
- Изменить: `docs/project/components.md` — как собрать компонент, ссылка на отступления

Тест: не применим — логики нет, модулей компонентов в репозитории ещё нет. Плагин и пример из документации проверены при плане: временный модуль компонента в копии проекта собран для Android и десктопа.

- [x] 1. Плагин — файл целиком.

`build-logic/convention/src/main/kotlin/uidesign.component.gradle.kts`:
```kotlin
// Модуль компонента: общий модуль с Compose (uidesign.shared) и коробка компонента из uidesign-compose-core.
plugins {
    id(/* id = */ "uidesign.shared")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Приложение получает обёртку UiDesign и Render вместе с любым компонентом.
            api(project(":uidesign-compose-core"))
        }
    }
}
```

- [x] 2. `docs/project/modules.md`: после таблицы «Какой плагин выбрать», перед фразой «Остальные плагины `build-logic`…», добавить:
```markdown
`uidesign.component` — это `uidesign.shared` и `uidesign-compose-core`: коробку компонента модуль получает без своих зависимостей.

```

- [x] 3. `docs/project/components.md`: перед разделом «Что делать при расхождении» добавить раздел:
````markdown
## Как собрать компонент

Коробку — размеры, отступы, оформление, нажатия, индикаторы — рисует `ComponentRoot` из `uidesign-compose-core`. Модуль компонента выбирает вид и содержимое по состоянию, переводит свои события в `Interaction` и рисует содержимое:

```kotlin
@Composable
public fun Pressable(
    component: Pressable,
    modifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    ComponentRoot(
        component = component,
        appearance = component.appearance
            .getPlain(component.enabled, isPressed),
        modifier = modifier,
        interactionConsumer = interactionConsumer,
        press = ComponentPress(
            interactionFunction = { event -> makeInteraction(event) },
            isEnabled = component.enabled,
            events = component.events,
            interactionSource = interactionSource,
        ),
    ) {
        ComponentOverlay(contentAlignment = Alignment.Center) {
            RenderChild(component.getChild(isPressed), interactionConsumer = interactionConsumer)
        }
    }
}

private fun Pressable.getChild(isPressed: Boolean): Component {
    return when {
        !enabled -> states.disabled
        isPressed -> states.pressed
        else -> states.default
    }
}

private fun makeInteraction(event: PressableEvent): PressableInteraction {
    return when (event) {
        is PressableEvent.Click -> PressableInteraction.Click(event = event)
        is PressableEvent.LongPress -> PressableInteraction.LongPress(event = event)
    }
}
```

- Детей рисует `RenderChild`, а не `Render`: `Render` — для корня экрана.
- Дети не друг над другом — своя раскладка: `layout` ребёнка даёт `childLayout`, размер `fill` — `getFillSize`.
- Цвет и стиль текста — из темы: `localComponentTheme.current`, `getColor`, `getTextStyle`.
- Код, нужный одному компоненту, остаётся в его модуле.

````
В конец раздела «Отступления от банка» добавить строку:
```markdown
- `KT-NAME-12`, `KT-KIT-3` — где лежат спеки и чем заменить интерфейс с `@Composable`-функциями в тестах: [modules.md](modules.md#отступления-от-банка).
```

- [x] 4. Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Подключить коробку компонента в плагин»

### Задача 14: Тесты из Claude не забирают фокус на маке
- Изменить: `.claude/settings.json` — флаг для Java-процессов, которые запускает Claude

Тест: не применим — логики нет. Флаг проверен замером 2026-12-28: `desktopTest` прошёл, активное приложение не сменилось. То же решение в android-arch (#265).

- [x] 1. `.claude/settings.json`: первым ключом добавить блок `env`, остальное не менять:
```json
  "env": {
    "JAVA_TOOL_OPTIONS": "-Dapple.awt.UIElement=true"
  },
```
- [x] 2. Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] 3. Коммит — «Не забирать фокус тестами из Claude»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Коробка — одним вызовом `ComponentRoot` (`SampleScreen` рисует так все модели)
- [x] Крайние случаи: бейдж за границей носителя, вырез, выключенный, только долгое нажатие, долгое касание без `LongPress`, бейдж исчез под пальцем, содержимое без `clip` — есть в спеках
- [x] Критерии цели:
  - [x] модуль компонента одним вызовом получает коробку и рисует только содержимое — `ComponentRoot`, пример в `components.md`
  - [x] на каждый случай из опытов груминга есть тест — `ComponentOverlaySpec` (размеры), `ComponentRootSpec` (вырез, тень, касания в карточке)
  - [x] `./gradlew build` проходит
- [x] Документация: `docs/project/modules.md`, `docs/project/components.md` — задача 13

## Открыто
- Нет

## После завершения
- Ручная проверка вида на Android — в витрине (#2): носитель с тенью, скруглением и бейджем с зазором. Ожидание: край выреза ровный, тень не обрезана, размытие тени как в Figma. Край рваный — запасной вариант из «Обзора решения».
- `testTag` перейти на поле `testId`, когда оно появится в моделях (Nakulov/ui-design-system#479).
