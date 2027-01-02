# Нажатия компонента обрабатываются одним вызовом makeEvents и сопровождаются откликом

**Цель:** компонент обрабатывает `click` и `longPress` из своей модели одним вызовом `makeEvents`, а `makeAppearance` показывает отклик на нажатие.
**Архитектура:** `makeEvents` вешает `combinedClickable` без своего отклика и пишет нажатия в `MutableInteractionSource`. `makeAppearance` читает тот же источник и рисует волну: форму и порядок слоёв знает только он.
**Стек:** Kotlin 2.5.0, Compose Multiplatform 1.13.0 (Android и desktop), `uidesign-models` 0.3.0, `material-ripple` 1.13.0, KotestKit 2.3.1, mockk.

---

## Ограничения
- Не трогать: `uidesign-compose-sample` — экран для проверки появится с первым компонентом.
- Не трогать: `makeStroke`, `makeShadow`, `toShape`, `toColor` — вызываем как есть.
- Не менять сигнатуру `makeAppearance` — её согласовал #48.
- Порог покрытия 100 не снижать — `KT-TEST-7`.
- Компоненты Material не подключать: `material-ripple` — отдельная библиотека только с волной, подключается через `implementation`.

## Обзор
- Что реализуется: `makeEvents` в пакете `event/`, волна по форме компонента и её выбор по `Appearance`.
- Какую проблему решает, что даёт: сейчас каждому компоненту пришлось бы самому разбирать `events` (запрещает `ARCH-1`), а у `Container`, `Text` и `Image` нажатие не видно.
- Как встраивается: компонент создаёт один `MutableInteractionSource` и передаёт его в оба расширения. Порядок: `makeLayout` → `makeAppearance` → `makeEvents` → `makePadding`.
- Критерии цели:
  - `click` и `longPress` из `events` доходят до `eventConsumer`, `click` после `longPress` не приходит;
  - выключенный компонент гасит нажатие, доступный без `click` и `longPress` отдаёт его внешнему;
  - у `Control` и `Selectable` нажатие видно волной цвета `pressed.overlay`, обрезанной по форме; без `pressed.overlay` и у `Plain` — `LocalIndication`; у `Focusable` отклика нет;
  - `./gradlew :uidesign-compose-core:check` зелёный.

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceModifierExt.kt` — слои вида и состояние из `interactionSource`;
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExt.kt` — выбор `Plain` по состоянию;
  - модели `Event`, `EventClick`, `EventLongPress`, `PressableEvent` — из `uidesign-models`.
- Паттерны: `XExt.kt` — расчёты, `XModifierExt.kt` — применение к `Modifier` (`LAYOUT-2`); спека рядом с данными `…SpecData.kt`.
- Зависимости: `org.jetbrains.compose.material:material-ripple`, версия — `compose-multiplatform`.
- Весь код ниже собран и проверен на копии проекта (desktop, macOS): `check` зелёный после PR 1 и после PR 2. Состояния между задачами PR 2 отдельно не проверялись.

## Структура файлов
Карта пакетов `uidesign-compose-core`:
- `event` — обработка событий из моделей
- `appearance` — внешний вид компонента (пакет уже есть)
- Источник структуры: `docs/project/layout.md`, `LAYOUT-1`

Корень кода — `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/`, корень тестов — `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/`. Дальше пути — от них.

Обработка нажатий (PR 1):
- Создать: код `event/EventModifierExt.kt` — нажатия из `events`; вход: `Modifier.makeEvents(events, interactionSource, isEnabled, eventConsumer): Modifier`
- Создать: тесты `event/EventModifierExtSpec.kt`, `event/EventModifierExtSpecData.kt` — кто получает нажатие

Волна по форме (PR 2):
- Изменить: `gradle/libs.versions.toml:23`, `uidesign-compose-core/build.gradle.kts:11` — зависимость `material-ripple`
- Создать: код `appearance/ContentlessDrawScope.kt` — рисование без содержимого
- Создать: код `appearance/PressRippleNode.kt` — узел, который рисует волну по форме
- Создать: код `appearance/PressRipple.kt` — волна как `IndicationNodeFactory`; вход: `PressRipple(color, shape)`
- Создать: тесты `appearance/PressRippleSpec.kt`, `appearance/PressRippleSpecData.kt` — точки картинки до и после нажатия
- Создать: тесты `appearance/ImageExt.kt` — цвет точки картинки (исключение `KT-TEST-6`)

Выбор отклика по `Appearance` (PR 2):
- Создать: код `appearance/PressFeedback.kt` — вид отклика
- Создать: код `appearance/PressFeedbackModifierExt.kt` — применение отклика; вход: `Modifier.makePressFeedback(feedback, interactionSource): Modifier`
- Изменить: код `appearance/AppearanceExt.kt:25` — нажатый вид без `overlay`, новая `Appearance.toPressFeedback(isSelected): PressFeedback`
- Изменить: код `appearance/AppearanceModifierExt.kt:14` — слой отклика и KDoc
- Изменить: тесты `appearance/AppearanceExtSpec.kt`, `appearance/AppearanceExtSpecData.kt` — нажатый вид и выбор отклика
- Изменить: `docs/project/architecture.md:33` — отклик в списке частей `makeAppearance`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — жесты в `makeEvents`, волну рисует `makeAppearance` из того же `interactionSource`.
- Решения:
  - параметр — `eventConsumer`, а не `onEvent` — `KT-NAME-11`; изменено при плане, 2027-01-02;
  - цвет и форма волны — всегда из `pressed`: сменись они в момент нажатия, волна создалась бы заново и пропала;
  - `toPlain` нажатого `Control` и `Selectable` — без `overlay`: его рисует волна, вместе они затемнили бы компонент дважды (меняет решение #48);
  - отклик — `sealed interface PressFeedback`: выбор по модели проверяется обычной спекой, без Compose;
  - узел ripple обрезает волну только по прямоугольнику, поэтому обрезаем сами через `clipPath`.
- Как вписывается в систему: компонент заворачивает событие в `<Компонент>Interaction` сам, через `when`.
- Обратная совместимость: не нужна — компонентов, которые вызывают `makeAppearance`, ещё нет.
- Запасной: нет — подход проверен опытом.
- Отклонено: `makeAction(onClick, onDoubleClick, onLongPress)` — компонент сам разбирал бы `events` (`ARCH-1`).
- Отклонено: ripple внутри `makeAction` — нужна форма из чужой модели (`ARCH-3`).
- Отклонено: своя настройка `LocalRippleColor` — есть стандартный `LocalIndication`.

## Технические детали
- Слои снизу вверх: тень, фон, содержимое, отклик, `overlay`, обводка.
- Поток: палец → `combinedClickable` → `eventConsumer` и `MutableInteractionSource` → `makeAppearance` → вид `pressed` и волна.
- Известные ограничения:
  - при смене `isSelected` от нажатия волна обрывается, если цвет или скругление у `selected` и `unselected` разные;
  - приведение узла ripple к `DrawModifierNode` библиотека не обещает — при обновлении Compose это проверяет `PressRippleSpec`;
  - у `Plain` со скруглением без `isClip` отклик `LocalIndication` вылезает за углы.
- В KMP-модуле тесты запускает `desktopTest`; `:test` из README банка — для обычного JVM-модуля.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: нажатия из `events` обрабатываются одним вызовом `makeEvents`
  - [x] Задача 1: `makeEvents` вызывает `eventConsumer` по нажатию
  - [x] Приёмка
- PR 2: нажатие на компонент видно откликом
  - [x] Задача 2: волна рисуется по форме компонента
  - [ ] Задача 3: нажатый вид не содержит `overlay`
  - [ ] Задача 4: `makeAppearance` показывает отклик по `Appearance`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- посмотреть волну на Android с первым компонентом

## PR 1: нажатия из `events` обрабатываются одним вызовом `makeEvents`
**Объём:** пакет `event/` — функция и её спека; ≈ 3 файла

### Задача 1: `makeEvents` вызывает `eventConsumer` по нажатию
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/event/EventModifierExt.kt` — нажатия из `events`
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/event/EventModifierExtSpec.kt` — кто получает нажатие
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/event/EventModifierExtSpecData.kt` — события и сцены

- [x] 1. Тест: компонент внутри внешнего нажимаемого, девять случаев — кто получил нажатие

`EventModifierExtSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.unit.DpSize
import io.github.nakulov.uidesign.components.pressable.PressableEvent
import io.github.nakulov.uidesign.components.textfield.TextFieldEvent
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.JsonPayload
import io.mockk.every
import io.mockk.mockk
import kotlinx.serialization.json.JsonPrimitive

private const val SCENE_SIZE = 100

fun makeClick(): PressableEvent.Click {
    return PressableEvent.Click(payload = makePayload(action = "openProduct"))
}

fun makeOtherClick(): PressableEvent.Click {
    return PressableEvent.Click(payload = makePayload(action = "openProfile"))
}

fun makeLongPress(): PressableEvent.LongPress {
    return PressableEvent.LongPress(payload = makePayload(action = "copyLink"))
}

fun makeFocus(): TextFieldEvent.Focus {
    return TextFieldEvent.Focus(payload = makePayload(action = "trackFocus"))
}

fun makeSceneCenter(): Offset {
    return Offset(x = 50f, y = 50f)
}

fun makeNestedScene(
    events: Set<Event>?,
    isEnabled: Boolean,
    eventConsumer: (Event) -> Unit,
    outerAction: () -> Unit,
): ImageComposeScene {
    return ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
        val outerModifier = Modifier.fillMaxSize()
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = outerAction,
            )
        val innerModifier = Modifier.fillMaxSize()
            .makeEvents(
                events = events,
                interactionSource = MutableInteractionSource(),
                isEnabled = isEnabled,
                eventConsumer = eventConsumer,
            )
        Box(outerModifier) {
            Box(innerModifier)
        }
    }
}

fun makeInstantLongPressScene(events: Set<Event>, eventConsumer: (Event) -> Unit): ImageComposeScene {
    val viewConfiguration = makeInstantLongPressConfiguration()
    return ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
        val modifier = Modifier.fillMaxSize()
            .makeEvents(
                events,
                MutableInteractionSource(),
                eventConsumer = eventConsumer,
            )
        CompositionLocalProvider(LocalViewConfiguration provides viewConfiguration) {
            Box(modifier)
        }
    }
}

private fun makeInstantLongPressConfiguration(): ViewConfiguration {
    return mockk {
        every { longPressTimeoutMillis } returns 0L
        every { minimumTouchTargetSize } returns DpSize.Zero
        every { touchSlop } returns 0f
    }
}

private fun makePayload(action: String): JsonPayload {
    return JsonPayload(json = JsonPrimitive(action))
}
```

`EventModifierExtSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.ui.input.pointer.PointerEventType
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.event.Event
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class EventModifierExtSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val eventConsumer = mockk<(Event) -> Unit> {
        justRun { this@mockk.invoke(any()) }
    }
    val outerAction = mockk<() -> Unit> {
        justRun { this@mockk.invoke() }
    }

    withGivens(
        nameFn = { case -> "нажатие получает компонент: ${case.arg1}" },
        case(arg1 = "click", arg2 = setOf(makeClick())),
        case(arg1 = "click и longPress", arg2 = setOf(makeClick(), makeLongPress())),
        case(arg1 = "первый из двух click", arg2 = setOf(makeClick(), makeOtherClick())),
    ) { _, events ->
        val scene = makeNestedScene(
            events = events,
            isEnabled = true,
            eventConsumer = eventConsumer,
            outerAction = outerAction,
        )
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                verifySequence { eventConsumer(makeClick()) }
                confirmVerified(outerAction)
            }
        }
    }

    withGivens(
        nameFn = { case -> "нажатие не получает никто: ${case.arg1}" },
        case(arg1 = "выключен, есть click", arg2 = setOf(makeClick()), arg3 = false),
        case(arg1 = "выключен, событий нет", arg2 = null, arg3 = false),
        case(arg1 = "только longPress", arg2 = setOf(makeLongPress()), arg3 = true),
    ) { _, events, isEnabled ->
        val scene = makeNestedScene(
            events = events,
            isEnabled = isEnabled,
            eventConsumer = eventConsumer,
            outerAction = outerAction,
        )
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                confirmVerified(eventConsumer, outerAction)
            }
        }
    }

    withGivens(
        nameFn = { case -> "нажатие получает внешний компонент: ${case.arg1}" },
        case(arg1 = "событий нет", arg2 = null),
        case(arg1 = "только событие не про нажатие", arg2 = setOf(makeFocus())),
    ) { _, events ->
        val scene = makeNestedScene(
            events = events,
            isEnabled = true,
            eventConsumer = eventConsumer,
            outerAction = outerAction,
        )
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                verifySequence { outerAction() }
                confirmVerified(eventConsumer)
            }
        }
    }

    given(name = "долгое нажатие: click после longPress не приходит") {
        val scene = makeInstantLongPressScene(setOf(makeClick(), makeLongPress()), eventConsumer)
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                verifySequence { eventConsumer(makeLongPress()) }
            }
        }
    }
})
```

- [x] 2. Минимальный код: `makeEvents`

`EventModifierExt.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.core.event.EventClick
import io.github.nakulov.uidesign.core.event.EventLongPress

/**
 * Обрабатывает нажатия из набора [events]: `click` и `longPress`. Остальные события набора обрабатывает сам компонент.
 *
 * Вызывается после `makeAppearance` и до отступов: отступы компонента тоже нажимаются. Отклик на нажатие рисует
 * `makeAppearance`, если получил тот же [interactionSource]; без него нажатие сработает, но видно его не будет.
 *
 * Выключенный компонент гасит нажатие: оно не срабатывает и не уходит к внешнему компоненту. Доступный компонент
 * без `click` и `longPress` нажатие пропускает, его получает внешний компонент.
 *
 * [eventConsumer] получает сработавшее событие из [events]. После `longPress` событие `click` не приходит.
 */
public fun <E : Event> Modifier.makeEvents(
    events: Set<E>?,
    interactionSource: MutableInteractionSource,
    isEnabled: Boolean = true,
    eventConsumer: (E) -> Unit,
): Modifier {
    val click = events?.firstOrNull { event -> event is EventClick }
    val longPress = events?.firstOrNull { event -> event is EventLongPress }
    if (isEnabled && click == null && longPress == null) return this
    val longPressAction: (() -> Unit)? = longPress?.let { event -> { eventConsumer(event) } }
    return combinedClickable(
        interactionSource = interactionSource,
        // Отклик рисует makeAppearance: только он знает форму и порядок слоёв.
        indication = null,
        enabled = isEnabled,
        onLongClick = longPressAction,
        onClick = {
            click?.let { event -> eventConsumer(event) }
        },
    )
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*EventModifierExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Нажатия из events обрабатываются одним вызовом makeEvents»

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: нажатие доходит до `eventConsumer`
- [x] Крайние случаи обработаны: выключен, без событий, только `longPress`, два `click`, событие не про нажатие

## PR 2: нажатие на компонент видно откликом
**Объём:** пакет `appearance/` — волна и её выбор; зависимость `material-ripple`; `ARCH-3`; ≈ 15 файлов

### Задача 2: волна рисуется по форме компонента
- Изменить: `gradle/libs.versions.toml:23` — библиотека `material-ripple`
- Изменить: `uidesign-compose-core/build.gradle.kts:11` — зависимость модуля
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ContentlessDrawScope.kt` — рисование без содержимого
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressRippleNode.kt` — узел волны
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressRipple.kt` — волна для `Modifier.indication`
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/ImageExt.kt` — цвет точки картинки
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressRippleSpecData.kt` — сцена с кругом
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressRippleSpec.kt` — точки до и после нажатия

- [x] 1. Тест: волна закрашивает круг до края, содержимое в срезанном углу и пустой угол не меняются

`ImageExt.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image

// Исключение KT-TEST-6: картинку Skia нельзя сравнить с ожидаемым цветом, точку из неё достаёт только Bitmap.
fun Image.getColor(point: IntOffset): Color {
    val argb = Bitmap.makeFromImage(this)
        .getColor(point.x, point.y)
    return Color(argb)
}
```

`PressRippleSpecData.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val RIPPLE_SCENE_SIZE = 100

fun makeCenterPress(): PressInteraction.Press {
    return PressInteraction.Press(Offset(x = 50f, y = 50f))
}

// Синий круг с полупрозрачной чёрной волной; красный квадрат — содержимое в срезанном углу.
fun makeRoundRippleScene(interactionSource: InteractionSource): ImageComposeScene {
    return ImageComposeScene(width = RIPPLE_SCENE_SIZE, height = RIPPLE_SCENE_SIZE) {
        val circleModifier = Modifier.fillMaxSize()
            .background(Color.Blue, CircleShape)
            .indication(interactionSource, PressRipple(color = Color(color = 0x80000000), shape = CircleShape))
        val cornerModifier = Modifier.size(10.dp)
            .background(Color.Red)
        Box(circleModifier) {
            Box(cornerModifier)
        }
    }
}
```

`PressRippleSpec.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class PressRippleSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "до нажатия: ${case.arg1}" },
        case(
            arg1 = "центр",
            arg2 = Color.Blue,
            arg3 = IntOffset(x = 50, y = 50),
        ),
        case(
            arg1 = "содержимое в срезанном углу",
            arg2 = Color.Red,
            arg3 = IntOffset(x = 3, y = 3),
        ),
        case(
            arg1 = "пустой срезанный угол",
            arg2 = Color.Transparent,
            arg3 = IntOffset(x = 96, y = 3),
        ),
    ) { name, expected, point ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            makeRoundRippleScene(MutableInteractionSource()).render()
                .getColor(point)
        }
    }

    withGivens(
        nameFn = { case -> "волна разошлась: ${case.arg1}" },
        case(
            arg1 = "центр",
            arg2 = Color(color = 0xFF00007F),
            arg3 = IntOffset(x = 50, y = 50),
        ),
        case(
            arg1 = "край круга",
            arg2 = Color(color = 0xFF00007F),
            arg3 = IntOffset(x = 50, y = 4),
        ),
        case(
            arg1 = "содержимое в срезанном углу",
            arg2 = Color.Red,
            arg3 = IntOffset(x = 3, y = 3),
        ),
        case(
            arg1 = "пустой срезанный угол",
            arg2 = Color.Transparent,
            arg3 = IntOffset(x = 96, y = 3),
        ),
    ) { name, expected, point ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val interactionSource = MutableInteractionSource()
            val scene = makeRoundRippleScene(interactionSource)
            scene.render()
            interactionSource.tryEmit(makeCenterPress())
            // Анимация начинается с первого кадра после нажатия, к следующему волна уже разошлась.
            scene.render(nanoTime = 1_000_000_000)
            scene.render(nanoTime = 2_000_000_000)
                .getColor(point)
        }
    }
})
```

- [x] 2. Минимальный код: зависимость и волна

`gradle/libs.versions.toml` — строка перед `uidesign-models`:
```toml
compose-material-ripple = { module = "org.jetbrains.compose.material:material-ripple", version.ref = "compose-multiplatform" }
```

`uidesign-compose-core/build.gradle.kts` — строка после `api(libs.compose.foundation)`:
```kotlin
            implementation(libs.compose.material.ripple)
```

`ContentlessDrawScope.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.ui.graphics.drawscope.ContentDrawScope

internal class ContentlessDrawScope(
    private val scope: ContentDrawScope,
) : ContentDrawScope by scope {

    override fun drawContent() {
        // Содержимое уже нарисовано без обрезки: второй раз оно легло бы поверх и обрезалось по форме волны.
    }
}
```

`PressRippleNode.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.createRippleModifierNode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.Dp

internal class PressRippleNode(
    interactionSource: InteractionSource,
    color: Color,
    private val shape: Shape,
) : DelegatingNode(),
    DrawModifierNode {

    // Узел ripple сам обрезает волну только по прямоугольнику, поэтому рисуем его вручную. Тип DrawModifierNode
    // библиотека не обещает: при обновлении Compose это проверяет PressRippleSpec.
    private val rippleNode = delegate(
        createRippleModifierNode(
            interactionSource = interactionSource,
            bounded = true,
            radius = Dp.Unspecified,
            color = { color },
            rippleAlpha = {
                RippleAlpha(
                    draggedAlpha = 0f,
                    focusedAlpha = 0f,
                    hoveredAlpha = 0f,
                    pressedAlpha = color.alpha,
                )
            },
        ),
    ) as DrawModifierNode

    // DrawModifierNode рисует только со своим получателем: draw — расширение ContentDrawScope внутри узла.
    private val drawConsumer: DrawModifierNode.(ContentDrawScope) -> Unit = { scope -> scope.draw() }

    override fun ContentDrawScope.draw() {
        drawContent()
        val outline = shape.createOutline(
            size,
            layoutDirection,
            density = this,
        )
        val path = Path()
        path.addOutline(outline)
        val rippleScope = ContentlessDrawScope(this)
        clipPath(path) {
            rippleNode.drawConsumer(rippleScope)
        }
    }
}
```

`PressRipple.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.node.DelegatableNode

internal data class PressRipple(
    private val color: Color,
    private val shape: Shape,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return PressRippleNode(
            interactionSource,
            color,
            shape,
        )
    }
}
```

- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*PressRippleSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Волна нажатия рисуется по форме компонента»

### Задача 3: нажатый вид не содержит `overlay`
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExt.kt:25` — нажатое состояние `Control`
- Изменить: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExtSpecData.kt` — `overlay` у нажатых состояний

- [ ] 1. Падающий тест: в данных у `pressed` появляется `overlay`, ожидаемый вид `makePressedPlain()` и `makeSelectedPressedPlain()` остаётся без него. Сама спека не меняется.

`AppearanceExtSpecData.kt` — импорты:
```kotlin
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill
import io.github.nakulov.uidesign.foundation.color.ColorRoleCustom
import io.github.nakulov.uidesign.foundation.color.definitions.ThemedColor
import io.github.nakulov.uidesign.foundation.corners.CornerRadius
import io.github.nakulov.uidesign.runtime.ColorValue
```

Функции `makeControl` и `makeSelectable` — заменить:
```kotlin
fun makeControl(): Appearance.Control {
    return Appearance.Control(
        default = makeDefaultPlain(),
        pressed = makePressedPlain().copy(overlay = makePressedOverlay()),
        disabled = makeDisabledPlain(),
    )
}

fun makeSelectable(): Appearance.Selectable {
    return Appearance.Selectable(
        unselected = makeControl(),
        selected = Appearance.Control(
            default = makeSelectedDefaultPlain(),
            pressed = makeSelectedPressedPlain().copy(overlay = makeSelectedPressedOverlay()),
            disabled = makeSelectedDisabledPlain(),
        ),
    )
}
```

После `makeSelectedDisabledPlain` — добавить:
```kotlin
fun makePressedOverlay(): AppearanceFill {
    return makeFill(hex = "#00000014")
}

fun makeSelectedPressedOverlay(): AppearanceFill {
    return makeFill(hex = "#FFFFFF29")
}
```

В конец файла — добавить:
```kotlin
private fun makeFill(hex: String): AppearanceFill {
    val color = ColorValue(hex)
    return AppearanceFill.Solid(value = ColorRoleCustom(value = ThemedColor(light = color, dark = color)))
}
```

- [ ] 2. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceExtSpec*'` — падает: `overlay: Expected null but actual was Solid(…)` у «control: нажат», «selectable: не выбран и нажат», «selectable: выбран и нажат»
- [ ] 3. Минимальный код: нажатое состояние отдаётся без `overlay`

`AppearanceExt.kt` — заменить приватную `Appearance.Control.toPlain`:
```kotlin
private fun Appearance.Control.toPlain(isEnabled: Boolean, isPressed: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled

        // Наложение нажатого состояния рисует волна: вместе они затемнили бы компонент дважды.
        isPressed -> pressed.copy(overlay = null)

        else -> default
    }
}
```

- [ ] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceExtSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе: «Нажатый вид не содержит наложения: его рисует волна»

### Задача 4: `makeAppearance` показывает отклик по `Appearance`
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressFeedback.kt` — вид отклика
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressFeedbackModifierExt.kt` — применение отклика
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExt.kt:23` — `toPressFeedback`
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceModifierExt.kt:14` — слой отклика и KDoc
- Изменить: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExtSpec.kt:183`, `AppearanceExtSpecData.kt` — выбор отклика
- Изменить: `docs/project/architecture.md:33` — отклик в списке частей

- [ ] 1. Тест: отклик для каждого вида `Appearance`

`AppearanceExtSpecData.kt` — после `makeControl`:
```kotlin
fun makeControlWithoutOverlay(): Appearance.Control {
    return Appearance.Control(
        default = makeDefaultPlain(),
        pressed = makePressedPlain(),
        disabled = makeDisabledPlain(),
    )
}
```

`AppearanceExtSpec.kt` — импорт `io.github.nakulov.uidesign.foundation.corners.CornerRadius` и второй блок после существующего `withGivens`:
```kotlin
    withGivens(
        nameFn = { case -> "отклик на нажатие: ${case.arg1}" },
        case(
            arg1 = "plain",
            arg2 = PressFeedback.Default,
            arg3 = makeDefaultPlain(),
            arg4 = false,
        ),
        case(
            arg1 = "control",
            arg2 = PressFeedback.Ripple(fill = makePressedOverlay(), cornerRadius = CornerRadius.Custom(value = 2)),
            arg3 = makeControl(),
            arg4 = false,
        ),
        case(
            arg1 = "control: pressed без overlay",
            arg2 = PressFeedback.Default,
            arg3 = makeControlWithoutOverlay(),
            arg4 = false,
        ),
        case(
            arg1 = "selectable: не выбран",
            arg2 = PressFeedback.Ripple(fill = makePressedOverlay(), cornerRadius = CornerRadius.Custom(value = 2)),
            arg3 = makeSelectable(),
            arg4 = false,
        ),
        case(
            arg1 = "selectable: выбран",
            arg2 = PressFeedback.Ripple(
                fill = makeSelectedPressedOverlay(),
                cornerRadius = CornerRadius.Custom(value = 6),
            ),
            arg3 = makeSelectable(),
            arg4 = true,
        ),
        case(
            arg1 = "focusable",
            arg2 = PressFeedback.None,
            arg3 = makeFocusable(),
            arg4 = false,
        ),
    ) { name, expected, appearance, isSelected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            appearance.toPressFeedback(isSelected)
        }
    }
```

- [ ] 2. Минимальный код: выбор отклика и его слой

`PressFeedback.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill
import io.github.nakulov.uidesign.foundation.corners.CornerRadius

internal sealed interface PressFeedback {

    data object None : PressFeedback

    data object Default : PressFeedback

    data class Ripple(
        val fill: AppearanceFill,
        val cornerRadius: CornerRadius? = null,
    ) : PressFeedback
}
```

`AppearanceExt.kt` — после `internal fun Appearance.toPlain`:
```kotlin
internal fun Appearance.toPressFeedback(isSelected: Boolean): PressFeedback {
    return when (this) {
        is Appearance.Plain -> PressFeedback.Default

        is Appearance.Control -> toPressFeedback()

        is Appearance.Selectable -> {
            val control = if (isSelected) selected else unselected
            control.toPressFeedback()
        }

        // Поле ввода тоже сообщает о нажатиях, но отвечает на них видом focused.
        is Appearance.Focusable -> PressFeedback.None
    }
}
```

`AppearanceExt.kt` — после приватной `Appearance.Control.toPlain`:
```kotlin
// Цвет и форма — всегда из pressed: сменись они в момент нажатия, волна создалась бы заново и пропала.
private fun Appearance.Control.toPressFeedback(): PressFeedback {
    val fill = pressed.overlay ?: return PressFeedback.Default
    return PressFeedback.Ripple(fill = fill, cornerRadius = pressed.cornerRadius)
}
```

`PressFeedbackModifierExt.kt`:
```kotlin
package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import io.github.nakulov.uidesign.compose.core.color.toColor
import io.github.nakulov.uidesign.compose.core.corners.toShape
import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill

@Composable
internal fun Modifier.makePressFeedback(feedback: PressFeedback, interactionSource: InteractionSource): Modifier {
    return when (feedback) {
        is PressFeedback.None -> this

        is PressFeedback.Default -> indication(interactionSource, LocalIndication.current)

        is PressFeedback.Ripple -> {
            val shape = feedback.cornerRadius
                ?.toShape() ?: RectangleShape
            when (val fill = feedback.fill) {
                is AppearanceFill.Solid -> {
                    val color = fill.value
                        .toColor()
                    indication(interactionSource, PressRipple(color = color, shape = shape))
                }
            }
        }
    }
}
```

`AppearanceModifierExt.kt` — заменить KDoc и `makeAppearance`; `makePlain` и импорты не меняются:
```kotlin
/**
 * Применяет вид [appearance] для текущего состояния компонента: тень, фон, отклик на нажатие, наложение, обводку
 * и обрезку.
 *
 * Отступы добавляются после него: фон и обрезка идут по границе компонента, а не по отступам.
 *
 * [interactionSource] — источник нажатия и фокуса, тот же, что у `makeEvents` или поля ввода; `null` — компонент
 * не нажимается и не получает фокус, отклика на нажатие нет. Источник создаётся один раз: после подмены во время
 * нажатия компонент может остаться нажатым до следующего касания.
 *
 * Отклик на нажатие у `Control` и `Selectable` — волна цвета `pressed.overlay`, у `Focusable` его нет. У `Plain`
 * и там, где `pressed.overlay` не задан, — `LocalIndication`: его задаёт приложение, иначе Compose рисует серый
 * прямоугольник. По скруглению `LocalIndication` обрезается, только если включён `isClip`.
 */
@Composable
public fun Modifier.makeAppearance(
    appearance: Appearance,
    isEnabled: Boolean = true,
    isSelected: Boolean = false,
    interactionSource: InteractionSource? = null,
): Modifier {
    val isPressed = interactionSource?.collectIsPressedAsState()
        ?.value ?: false
    val isFocused = interactionSource?.collectIsFocusedAsState()
        ?.value ?: false
    val plain = appearance.toPlain(
        isEnabled = isEnabled,
        isSelected = isSelected,
        isPressed = isPressed,
        isFocused = isFocused,
    )
    val plainModifier = makePlain(plain)
    // Отклик — после clip: рисуется поверх содержимого, под наложением и обводкой, и обрезается вместе с содержимым.
    return interactionSource?.let { source ->
        plainModifier.makePressFeedback(appearance.toPressFeedback(isSelected), source)
    } ?: plainModifier
}
```

`docs/project/architecture.md`, `ARCH-3` — заменить строку:
```markdown
- Составная модель собирается из расширений своих частей: `makeAppearance` вызывает расширения тени, обводки, наложения, фона, скругления и отклика на нажатие.
```

- [ ] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceExtSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе: «makeAppearance показывает отклик на нажатие»

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: волна обрезана по форме (`PressRippleSpec`), отклик выбран по `Appearance` (`AppearanceExtSpec`)
- [ ] Слои `makeAppearance`: автотестов нет (`docs/project/deviations.md`), порядок проверен картинкой при плане — волна над фоном и содержимым, под обводкой. Код `makeAppearance` разошёлся с планом — проверить картинкой снова
- [ ] Крайние случаи обработаны: `pressed` без `overlay`, `Plain`, `Focusable`, содержимое в срезанном углу
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: `ARCH-3` в `docs/project/architecture.md` называет отклик

## Открыто
- Нет

## После завершения
- Ручная проверка на Android, с первым компонентом: нажать на кнопку со скруглением — волна расходится от пальца и не выходит за углы. Запуском на Android волна не проверялась, только по исходникам Compose.
