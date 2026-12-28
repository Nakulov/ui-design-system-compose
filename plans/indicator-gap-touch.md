# Касание в зазоре индикатора получает то, что видно сквозь зазор

**Цель:** нажатие в зазор вокруг бейджа получает нижний сосед по `ComponentOverlay`, а без него — родитель.
**Архитектура:** носитель и бейдж с зазором рисуются каждый в своём слое с формой «всё вокруг, кроме вырезов». По форме слоя Compose и обрезает рисование, и ищет цель касания, поэтому узел `CutoutHole` и обрезка `clipPath` удаляются.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0 (`graphicsLayer`, `Shape`), Kotest, KotestKit, MockK.

---

## Ограничения
- Не трогать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorForm.kt` и `IndicatorCutout.kt` — решение груминга #18.
- Публичный API модуля не меняется: файлы `api/` остаются прежними, `updateKotlinAbi` не нужен.
- Порог покрытия 100 в `uidesign-compose-core/build.gradle.kts` не снижается (KT-TEST-7).
- Отступление: `KT-NAME-12` — спека без экрана `GapCutoutSpec` лежит в `commonTest`: так она выполняется и на Android JVM — согласовано: `docs/project/modules.md`
- Отступление: `KT-NAME-6` — функции `@Composable` называются с заглавной буквы: соглашение Compose — согласовано: `docs/project/components.md`
- До начала выполнения пользователь откатывает незакоммиченную правку `gradle.properties` на `dev`: из-за неё `task start` отказывает. Строку вносит задача 3.

## Обзор
- Что реализуется: зазор индикатора становится ничьим — в нём не рисуют и не ловят касания ни носитель, ни бейдж.
- Какую проблему решает, что даёт: нажатие в зазор сейчас пропадает, если под компонентом лежит сосед, а не родитель.
- Как встраивается: внутри пакета `indicator`; `ComponentRoot` вызывает `IndicatorLayout` как раньше.
- Критерии цели:
  - нажатие в зазор получает нижний сосед, без него — родитель, в том числе у носителя меньше 48 dp;
  - зазор бейджа со своими событиями бейджу не принадлежит;
  - у круглого бейджа зазор идёт по кругу: углы его прямоугольника вне круга — тоже зазор;
  - бейдж без своих событий по-прежнему передаёт касания носителю, в том числе рядом с собой за зазором;
  - бейдж вырос — зазор для касаний сдвинулся вместе с вырезом;
  - тень бейджа в зазоре обрезана, за зазором видна;
  - зазор в пикселях у носителя и бейджа одинаковый при дробной плотности;
  - прежние тесты модуля и `./gradlew build` проходят;
  - `org.gradle.tooling.parallel=true` — в `gradle.properties` отдельным коммитом.

## Контекст
`<core>` — `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core`.
- Задействованные файлы:
  - `<core>/indicator/IndicatorLayout.kt:60` — `CutoutHole` забирает касание, не поглощая: дальше оно идёт только родителям. Причина бага.
  - `<core>/indicator/CutoutModifier.kt:14` — вырез рисуется через `clipPath`, на касания не влияет.
  - `<core>/indicator/IndicatorMeasurePolicy.kt:16` — измеряет носитель, области вырезов и индикаторы, считает вырезы.
- Паттерны: данные спеки — в `<Имя>SpecData.kt`; экран в тестах — `SampleScreen`; точки и носители — `ComponentRootSpecData.kt`.
- Зависимости: `IndicatorLayout` вызывает только `<core>/ComponentRoot.kt`.
- Код плана прогнан на копии репозитория (2026-12-28, десктоп и Android JVM): состояние после задачи 1 проходит `:uidesign-compose-core:check`, готовое — `./gradlew build`. На устройстве Android не запускался.

## Структура файлов
Пути — от `uidesign-compose-core/src/`, пакет `io/github/nakulov/uidesign/compose/core/indicator`.

Отвечает за размер зазора:
- Создать: `commonMain/kotlin/…/indicator/GapCutout.kt` — вырез индикатора в координатах его содержимого; вход: `Density.makeGapCutout(indicator, content): IndicatorCutout`
- Создать: `commonTest/kotlin/…/indicator/GapCutoutSpec.kt` — округление зазора; данные — `makeBadgeIndicator` из `IndicatorFormSpecData.kt:15`

Отвечает за то, что зазор ничей:
- Создать: `commonMain/kotlin/…/indicator/SurroundingShape.kt` — форма «всё вокруг, кроме вырезов»
- Изменить: `commonMain/kotlin/…/indicator/CutoutModifier.kt` — целиком: слои вместо `clipPath`; входы: `Modifier.withIndicatorCutouts(cutoutsSupplier)`, `Modifier.withIndicatorGap(indicator)`
- Изменить: `commonMain/kotlin/…/indicator/IndicatorLayout.kt` — целиком: без `CutoutHole`, бейдж в своём слое
- Изменить: `commonMain/kotlin/…/indicator/IndicatorMeasurePolicy.kt:16,48` — вырез из `makeGapCutout`, два содержимых вместо трёх
- Изменить: `desktopTest/kotlin/…/indicator/IndicatorLayoutSpec.kt` — касания в зазоре, тень бейджа
- Создать: `desktopTest/kotlin/…/indicator/IndicatorLayoutSpecData.kt` — соседи, маленький носитель, выросший бейдж, бейдж с тенью, точки
- Изменить: `desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/ComponentRootSpecData.kt:31,92,150` — общие `make…` и цвет бейджа открыты для соседней спеки; новая `makeEmptyCard(events): Container`

Отвечает за настройки сборки:
- Изменить: `gradle.properties` (в корне репозитория) — параллельная синхронизация в IDE

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — слой с формой «всё вокруг минус вырезы».
- Решения:
  - одна `SurroundingShape` на носитель и бейдж — рисование и касания берутся из одной формы и не расходятся;
  - бейдж в своём слое, область касания — отдельным узлом внутри него: Compose расширяет касания маленького узла до 48 dp, и на узле слоя они перекрыли бы зазор;
  - из зазора бейджа вычитается форма самого бейджа, а не его прямоугольник — изменено при плане (2026-12-28, согласовано с пользователем): у круглого бейджа углы прямоугольника лежат в видимом зазоре, и нажатие там получал бы носитель;
  - вырез считает одна функция `makeGapCutout` — при плотности 2,625 зазор 4 dp это 10,5 пикселя, и два разных округления разошлись бы на пиксель;
  - слой носителя есть, только когда у индикатора есть `gap`: компоненты без зазора слоя не получают;
  - запас формы — 10 000 пикселей: тень и содержимое, которые выступают за компонент, не обрезаются.
- Как вписывается в систему: меняется только пакет `indicator`.
- Обратная совместимость: публичный API прежний; вид меняется в одном — тень бейджа в зазоре обрезана, принято на груминге.
- Запасной: нет — остальные варианты отклонены на груминге.
- Отклонено:
  - сузить обещание до родителя — баг остаётся;
  - `sharePointerInputWithSiblings` — не знает точку касания, сосед получал бы нажатия по всему носителю.

## Технические детали
- Поток: измерение → вырезы в координатах носителя → состояние `cutouts` → слой носителя читает его и строит форму. Бейджу состояние не нужно: размер содержимого форма получает от своего слоя.
- Форма носителя: прямоугольник с запасом минус вырезы. Форма бейджа: то же, но форма самого бейджа (`getCutoutShape` без `gap`) из выреза вычтена, поэтому бейдж остаётся.
- Касание: зазор — нижний сосед, нет его — родитель; бейдж без своих событий — носитель; бейдж со своими событиями — бейдж.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: зазор индикатора пропускает касание к тому, что под ним видно
  - [x] Задача 1: зазор считается в одном месте
  - [x] Задача 2: в зазоре не рисуют и не ловят касания ни носитель, ни бейдж
  - [x] Задача 3: синхронизация в IDE остаётся параллельной
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- проверка на Android в витрине (#2)

## PR 1: зазор индикатора пропускает касание к тому, что под ним видно
**Объём:** пакет `indicator` — исправление и тесты; `gradle.properties` — настройка IDE, по решению груминга едет этим же PR и называется в его теле; 10 файлов

### Задача 1: зазор считается в одном месте
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/GapCutout.kt` — вырез индикатора в координатах его содержимого
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorMeasurePolicy.kt:48` — `makeCutout` берёт размер выреза из `makeGapCutout`
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/indicator/GapCutoutSpec.kt` — округление зазора

- [x] 1. Тест: зазор 4 dp при плотности 2,625 — 11 пикселей с каждой стороны; при плотности 1 — 4; без зазора вырез равен содержимому. Файл `GapCutoutSpec.kt`:

```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class GapCutoutSpec : BehaviorSpec({
    // 4 dp при плотности 2,625 — это 10,5 пикселя.
    withGivens(
        nameFn = { case -> "вырез бейджа 50 на 40, плотность: ${case.arg1}, зазор: ${case.arg2}" },
        case(
            arg1 = 2.625f,
            arg2 = Spacing.Xs,
            arg3 = IndicatorCutout(
                offset = IntOffset(x = -11, y = -11),
                size = IntSize(width = 72, height = 62),
                shape = RoundedCornerShape(size = 12.dp),
            ),
        ),
        case(
            arg1 = 1f,
            arg2 = Spacing.Xs,
            arg3 = IndicatorCutout(
                offset = IntOffset(x = -4, y = -4),
                size = IntSize(width = 58, height = 48),
                shape = RoundedCornerShape(size = 12.dp),
            ),
        ),
        case(
            arg1 = 2.625f,
            arg2 = null,
            arg3 = IndicatorCutout(
                offset = IntOffset.Zero,
                size = IntSize(width = 50, height = 40),
                shape = RoundedCornerShape(size = 8.dp),
            ),
        ),
    ) { density, gap, expected ->
        shouldReturnTest(expected) {
            Density(density).makeGapCutout(makeBadgeIndicator(CornerRadius.S, gap), IntSize(width = 50, height = 40))
        }
    }
})
```

- [x] 2. Минимальный код: общая функция выреза. Файл `GapCutout.kt`:

```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.component.ComponentIndicator

// Содержимое индикатора вместе с зазором, в координатах содержимого. Зазор — в целых пикселях: носитель и бейдж берут
// вырез отсюда, иначе при дробной плотности их границы разошлись бы на пиксель.
internal fun Density.makeGapCutout(indicator: ComponentIndicator, content: IntSize): IndicatorCutout {
    val gap = indicator.gap
        ?.value ?: 0
    val space = gap.dp
        .roundToPx()
    return IndicatorCutout(
        offset = IntOffset(-space, -space),
        size = IntSize(content.width + space * 2, content.height + space * 2),
        shape = indicator.getCutoutShape(),
    )
}
```

  В `IndicatorMeasurePolicy.kt` функция `makeCutout` целиком (импорты не меняются):

```kotlin
private fun MeasureScope.makeCutout(
    indicator: ComponentIndicator,
    content: IntSize,
    carrier: IntSize,
    cornerRadius: Dp,
): IndicatorCutout {
    val cutout = makeGapCutout(indicator, content)
    val point = indicator.anchor
        .getPoint(
            carrier,
            cornerRadius.toPx(),
            layoutDirection,
        )
    return cutout.copy(offset = point.toTopLeft(cutout.size))
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*GapCutoutSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`: прежние тесты вида и нажатий проходят, поведение не изменилось
- [x] 5. Коммит — тест и код вместе

### Задача 2: в зазоре не рисуют и не ловят касания ни носитель, ни бейдж
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/SurroundingShape.kt` — форма «всё вокруг, кроме вырезов»
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/CutoutModifier.kt` — слои вместо `clipPath`
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorLayout.kt` — без `CutoutHole`, бейдж в своём слое
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorMeasurePolicy.kt:16` — два содержимых вместо трёх
- Изменить: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorLayoutSpec.kt` — касания в зазоре, тень бейджа
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/indicator/IndicatorLayoutSpecData.kt` — данные спеки
- Изменить: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/ComponentRootSpecData.kt:31,92,150` — общие `make…` открыты для соседней спеки

- [x] 1. Падающий тест: касания в зазоре и тень бейджа. В `ComponentRootSpecData.kt`:
  - константы — `BADGE_COLOR` без `private`, рядом с публичными:

```kotlin
const val CARRIER_TAG = "carrierTag"
const val BADGE_COLOR = "#0000FF"
private const val CARRIER_COLOR = "#FF0000"
private const val CONTENT_COLOR = "#00FF00"
```

  - `makeCard` заменить блоком ниже; приватные `makeTopIndicator`, `makeLayout`, `makeAppearance` в конце файла удалить — они переехали сюда публичными, импорты не меняются:

```kotlin
fun makeCard(events: Set<ContainerEvent>?, child: Component): Container {
    return makeEmptyCard(events).copy(children = listOf(child))
}

fun makeEmptyCard(events: Set<ContainerEvent>?): Container {
    return makeContainer(size = 200).copy(appearance = Appearance.Plain(), events = events)
}

fun makeTopIndicator(content: Component): ComponentIndicator {
    return ComponentIndicator(
        anchor = ComponentIndicatorAnchor.TopEnd,
        content = content,
        gap = Spacing.Xs,
    )
}

fun makeLayout(size: Int): Layout {
    return Layout(width = makeFixed(size), height = makeFixed(size))
}

fun makeAppearance(hex: String): Appearance.Plain {
    val color = ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
    return Appearance.Plain(background = AppearanceFill.Solid(value = color))
}
```

  Файл `IndicatorLayoutSpecData.kt`:

```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.geometry.Offset
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.compose.core.BADGE_COLOR
import io.github.nakulov.uidesign.compose.core.makeAppearance
import io.github.nakulov.uidesign.compose.core.makeCarrier
import io.github.nakulov.uidesign.compose.core.makeEmptyCard
import io.github.nakulov.uidesign.compose.core.makeLayout
import io.github.nakulov.uidesign.compose.core.makeTopIndicator
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.foundation.elevation.Elevation

/** Два соседа друг над другом: снизу — нажимаемая карточка 200, сверху — [upper]. */
fun makeSiblings(lowerEvents: Set<ContainerEvent>, upper: Component): Container {
    return makeEmptyCard(events = null).copy(children = listOf(makeEmptyCard(lowerEvents), upper))
}

/** Носитель 30: меньше области касания 48, которую Compose даёт маленьким компонентам. */
fun makeSmallCarrier(events: Set<ContainerEvent>): Container {
    return makeCarrier(events).copy(layout = makeLayout(size = 30))
}

/** Бейдж 40 вместо 20: зазор отодвигается от угла. */
fun makeGrownBadgeCarrier(events: Set<ContainerEvent>): Container {
    val badge = Badge(layout = makeLayout(size = 40), appearance = makeAppearance(BADGE_COLOR))
    return makeCarrier(events).copy(indicators = listOf(makeTopIndicator(badge)))
}

/** Тень — только у бейджа. */
fun makeShadowBadgeCarrier(): Container {
    val badge = Badge(
        layout = makeLayout(size = 20),
        appearance = makeAppearance(BADGE_COLOR).copy(shadow = Elevation.Xl),
    )
    return makeCarrier(events = null).copy(indicators = listOf(makeTopIndicator(badge)))
}

/** Зазор бейджа у носителя 30. */
fun makeSmallCarrierGapPoint(): Offset {
    return Offset(x = 58f, y = 48f)
}

/** Зазор круглого бейджа: угол прямоугольника бейджа вне его круга. */
fun makeRoundedGapPoint(): Offset {
    return Offset(x = 117f, y = 63f)
}

/** Рядом с бейджем: за зазором и за границей носителя. */
fun makeNearBadgePoint(): Offset {
    return Offset(x = 158f, y = 34f)
}

/** Носитель, пока бейдж 20; зазор, когда бейдж 40. */
fun makeGrownBadgeGapPoint(): Offset {
    return Offset(x = 118f, y = 45f)
}
```

  В `IndicatorLayoutSpec.kt` — всё от первого импорта до существующего `withGivens` «вид индикаторов» (он остаётся без изменений сразу после этого блока):

```kotlin
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.compose.core.SCREEN_TAG
import io.github.nakulov.uidesign.compose.core.SampleScreen
import io.github.nakulov.uidesign.compose.core.makeActiveBadgeCarrier
import io.github.nakulov.uidesign.compose.core.makeCard
import io.github.nakulov.uidesign.compose.core.makeCarrier
import io.github.nakulov.uidesign.compose.core.makeGapPoint
import io.github.nakulov.uidesign.compose.core.makeGaplessCarrier
import io.github.nakulov.uidesign.compose.core.makeRoundedCarrier
import io.github.nakulov.uidesign.compose.core.makeShadowCarrier
import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.runtime.Interaction
import io.github.nakulov.uidesign.runtime.Payload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class IndicatorLayoutSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // На экран мок идёт через лямбду: Compose сравнивает параметры, и verifySequence увидел бы лишние вызовы equals.
    val interactionConsumer = mockk<(Interaction) -> Unit>()
    val click = ContainerEvent.Click(payload = mockk<Payload>())
    val otherClick = ContainerEvent.Click(payload = mockk<Payload>())
    val clickInteraction = ContainerInteraction.Click(event = click)

    withGivens(
        nameFn = { case -> "нажатие ${case.arg1}, точка: ${case.arg3}" },
        case(
            arg1 = "в зазор над нижним соседом — получает сосед",
            arg2 = makeSiblings(lowerEvents = setOf(click), upper = makeCarrier(events = setOf(otherClick))),
            arg3 = makeGapPoint(),
        ),
        case(
            arg1 = "в зазор маленького носителя над соседом — получает сосед",
            arg2 = makeSiblings(lowerEvents = setOf(click), upper = makeSmallCarrier(events = setOf(otherClick))),
            arg3 = makeSmallCarrierGapPoint(),
        ),
        case(
            arg1 = "в зазор маленького носителя в карточке — получает карточка",
            arg2 = makeCard(events = setOf(click), child = makeSmallCarrier(events = setOf(otherClick))),
            arg3 = makeSmallCarrierGapPoint(),
        ),
        case(
            arg1 = "в зазор у круглого бейджа над соседом — получает сосед",
            arg2 = makeSiblings(
                lowerEvents = setOf(click),
                upper = makeRoundedCarrier().copy(events = setOf(otherClick)),
            ),
            arg3 = makeRoundedGapPoint(),
        ),
        case(
            arg1 = "в зазор бейджа со своими событиями — получает карточка",
            arg2 = makeCard(
                events = setOf(click),
                child = makeActiveBadgeCarrier(events = setOf(otherClick), badgeEvents = setOf(otherClick)),
            ),
            arg3 = makeGapPoint(),
        ),
        case(
            arg1 = "рядом с бейджем за зазором — получает носитель",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeNearBadgePoint(),
        ),
    ) { _, component, point ->
        justRun { interactionConsumer(any()) }
        `when` {
            getUiResult({ SampleScreen(component) { interaction -> interactionConsumer(interaction) } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
            }
            then {
                verifySequence { interactionConsumer(clickInteraction) }
            }
        }
    }

    given(name = "бейдж вырос, точка носителя стала зазором — нажатие получает сосед") {
        justRun { interactionConsumer(any()) }
        val small = makeCarrier(events = setOf(otherClick))
        val grown = makeGrownBadgeCarrier(events = setOf(otherClick))
        val shown = mutableStateOf(makeSiblings(lowerEvents = setOf(click), upper = small))
        // Снаружи экрана: при перерисовке Compose сравнил бы и мок, захваченный лямбдой экрана.
        val screenConsumer = { interaction: Interaction -> interactionConsumer(interaction) }
        `when` {
            getUiResult({ SampleScreen(shown.value, interactionConsumer = screenConsumer) }) {
                waitForIdle()
                shown.value = makeSiblings(lowerEvents = setOf(click), upper = grown)
                waitForIdle()
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(makeGrownBadgeGapPoint()) }
            }
            then {
                verifySequence { interactionConsumer(clickInteraction) }
            }
        }
    }

    withGivens(
        nameFn = { case -> "тень бейджа, точка: ${case.arg2}" },
        case(
            arg1 = "в зазоре обрезана",
            arg2 = IntOffset(x = 135, y = 52),
            arg3 = be(Color.White),
        ),
        case(
            arg1 = "за зазором видна",
            arg2 = IntOffset(x = 158, y = 45),
            arg3 = be(Color.White).invert(),
        ),
    ) { name, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(makeShadowBadgeCarrier()) }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }

```

- [x] 2. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*IndicatorLayoutSpec*'` — падает: `16 tests completed, 5 failed`
  - зазор у круглого бейджа — `Verification failed: calls are not exactly matching verification sequence`: вместо соседа нажатие получил носитель;
  - зазор над соседом, зазор маленького носителя над соседом, бейдж вырос — `Verification failed: number of calls happened not matching exact number of verification sequence`, список `Calls` пуст;
  - тень в зазоре — `expected:<Color(1.0, 1.0, 1.0, 1.0, …)> but was:<Color(0.9529412, …)>`.
  - Остальные новые случаи зелёные и на старом коде: закрепляют поведение, которое слой не должен сломать.
- [x] 3. Минимальный код: слои вместо `CutoutHole` и `clipPath`. Файл `SurroundingShape.kt`:

```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.roundToIntSize
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize

// Запас в пикселях больше любого экрана: слой не должен обрезать тень и содержимое, которые выступают за компонент.
private const val SURROUNDING_SPACE = 10_000f

// Всё вокруг компонента, кроме вырезов. contentShape — форма самого компонента: она остаётся, даже если лежит в вырезе.
internal class SurroundingShape(
    private val contentShape: Shape?,
    private val cutoutsFunction: (IntSize, Density) -> List<IndicatorCutout>,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val holes = Path()
        cutoutsFunction(size.roundToIntSize(), density).forEach { cutout ->
            val cutoutSize = cutout.size
            val outline = cutout.shape
                .createOutline(
                    cutoutSize.toSize(),
                    layoutDirection,
                    density,
                )
            val offset = cutout.offset
            holes.addPath(outline.toPath(), offset.toOffset())
        }
        val content = contentShape?.createOutline(
            size,
            layoutDirection,
            density,
        )
        val gaps = content?.let { outline -> holes - outline.toPath() } ?: holes
        val bounds = Rect(Offset.Zero, size)
        val surrounding = Outline.Rectangle(bounds.inflate(SURROUNDING_SPACE))
        return Outline.Generic(surrounding.toPath() - gaps)
    }
}

private fun Outline.toPath(): Path {
    val path = Path()
    path.addOutline(outline = this)
    return path
}
```

  Файл `CutoutModifier.kt` целиком:

```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import io.github.nakulov.uidesign.core.component.ComponentIndicator

// Зазор ничей: в нём не рисуют и не ловят касания ни носитель, ни бейдж. Поэтому слой, а не обрезка при рисовании:
// по форме слоя Compose ищет и цель касания.
internal fun Modifier.withIndicatorCutouts(cutoutsSupplier: () -> List<IndicatorCutout>): Modifier = graphicsLayer {
    val cutouts = cutoutsSupplier()
    clip = true
    shape = SurroundingShape(contentShape = null) { _, _ -> cutouts }
}

internal fun Modifier.withIndicatorGap(indicator: ComponentIndicator): Modifier {
    if (indicator.gap == null) return this
    // Без зазора форма выреза — форма самого бейджа: углы его прямоугольника у круглого бейджа — тоже зазор.
    val badge = indicator.copy(gap = null)
    return graphicsLayer {
        clip = true
        shape = SurroundingShape(badge.getCutoutShape()) { content, density ->
            listOf(density.makeGapCutout(indicator, content))
        }
    }
}
```

  Файл `IndicatorLayout.kt` целиком:

```kotlin
package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    // Размер индикаторов известен только после измерения, а слой носителя читает вырезы позже.
    var cutouts by remember { mutableStateOf(emptyList<IndicatorCutout>()) }
    val hasGap = indicators.any { indicator -> indicator.gap != null }
    val carrierModifier = if (hasGap) Modifier.withIndicatorCutouts { cutouts } else Modifier
    Layout(
        contents = listOf(
            { Box(carrierModifier, propagateMinConstraints = true) { carrierAction() } },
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

// Касания — внутри слоя, отдельным узлом: маленькому узлу Compose расширяет область касания до 48 dp, и на узле слоя
// она перекрыла бы зазор.
@Composable
private fun IndicatorContent(
    indicator: ComponentIndicator,
    touchModifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val content = indicator.content
    val modifier = if (content.events == null) touchModifier else Modifier
    Box(Modifier.withIndicatorGap(indicator)) {
        Box(modifier) { RenderChild(content, interactionConsumer = interactionConsumer) }
    }
}
```

  В `IndicatorMeasurePolicy.kt` — комментарий и класс целиком; функция `makeFixedConstraints` удаляется, импорты и `makeCutout` из задачи 1 не меняются:

```kotlin
// Два содержимых: носитель и индикаторы, по узлу на индикатор. Размер — только носителя.
internal class IndicatorMeasurePolicy(
    private val indicators: List<ComponentIndicator>,
    private val cornerRadius: CornerRadius?,
    private val cutoutsConsumer: (List<IndicatorCutout>) -> Unit,
) : MultiContentMeasurePolicy {

    override fun MeasureScope.measure(measurables: List<List<Measurable>>, constraints: Constraints): MeasureResult {
        val (carriers, contents) = measurables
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
        return layout(carrier.width, carrier.height) {
            carrier.place(IntOffset.Zero)
            placeables.zip(cutouts) { content, cutout -> content.place(cutout.getContentOffset(content.intSize)) }
        }
    }
}
```

- [x] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*IndicatorLayoutSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Задача 3: синхронизация в IDE остаётся параллельной
- Изменить: `gradle.properties:7` — строка для IDE с причиной

Тест: не применим — настройка сборки без логики.

- [x] 1. Добавить в конец `gradle.properties`, сразу после `org.gradle.configuration-cache=true`:

```properties
# Синхронизация в IDE остаётся параллельной, даже если выключить org.gradle.parallel. Нужен Gradle 9.4+.
org.gradle.tooling.parallel=true
```

- [x] 2. Запустить `./gradlew help` — `BUILD SUCCESSFUL`
- [x] 3. Коммит — отдельный, только `gradle.properties`

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `IndicatorLayoutSpec` и `ComponentRootSpec` зелёные
- [x] Крайние случаи обработаны: носитель меньше 48 dp, бейдж со своими событиями, круглый бейдж, выросший бейдж, дробная плотность
- [x] Критерии цели из «Обзора» — по пунктам
- [x] В теле PR названа правка `gradle.properties` — ✋ вручную: не автоматизируется, проверяет человек

## Открыто
Нет.

## После завершения
- Ручная проверка на Android в витрине (#2): бейдж с зазором и тенью поверх нажимаемого соседа → вырез чистый, тень в зазоре обрезана, край круглого бейджа ровный, нажатие в зазор получает сосед.
