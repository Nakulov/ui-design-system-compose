# Общая часть компонента применяется одним вызовом makeComponent

**Цель:** компонент применяет всю общую часть модели `Component` одним вызовом `makeComponent`, а частые размеры `Layout` берутся готовыми.
**Архитектура:** `makeComponent` — составное расширение `Modifier`: вызывает готовые `makeLayout`, `makeAppearance`, `makeEvents`, `makePadding` и новое `makeTestId` в одном порядке. Функций две: для нажимаемых компонентов и для остальных. Заготовки размеров — расширения `Layout.Companion`.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0, `uidesign-models` 0.3.0, Kotest и KotestKit.

---

## Ограничения
- Не трогать: `uidesign-compose-sample` — показывать нечего, пока нет первого компонента
- Не трогать: `makeLayout`, `makeAppearance`, `makeEvents`, `makePadding` — вызываем как есть
- `id` и `layout.position` не применяются — их применяет родитель (`ScrollList`, `Container`)
- UI-тесты не пишем, только unit; в KDoc про UI-тесты не пишем
- Отступление: `KT-NAME-3` — в `ComponentModifierExt.kt` и `LayoutExt.kt` несколько функций: рядом с моделью расширение не положить — согласовано: `docs/project/deviations.md`
- Отступление: `KT-NAME-12` — спеки лежат в `commonTest`: так они запускаются и на Android JVM — согласовано: `docs/project/deviations.md`
- Отступление: `KT-TEST-7` — `makeComponent` не входит в подсчёт покрытия: это `@Composable` — согласовано: `docs/project/deviations.md`
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: две функции `Modifier.makeComponent`, внутренняя `Modifier.makeTestId`, заготовки `Layout.fillWidth`, `Layout.fillHeight`, `Layout.fill`, `Layout.hug`, `Layout.makeSquare(size)`; `ARCH-4` называет `makeComponent`.
- Какую проблему решает, что даёт: порядок общих модификаторов задан в одном месте, компонент не вызывает их по отдельности (`ARCH-4`); частые размеры пишутся одним словом.
- Как встраивается: следующие задачи — сами компоненты — начинают с `modifier.makeComponent(…)`.
- Критерии цели:
  - `makeComponent` для нажимаемых: `testId` → размеры → вид → нажатия → отступы; обработчик получает события типа компонента
  - `makeComponent` для остальных: то же без нажатий, источник необязателен
  - пять заготовок `Layout` дают размеры из таблицы груминга
  - `ComponentTestIdModifierExtSpec` и `LayoutExtSpec` проходят на десктопе и на Android JVM
  - `./gradlew :uidesign-compose-core:check` зелёный, порог покрытия 100

## Контекст
- Задействованные файлы (корень пакета — `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/`):
  - `layout/LayoutModifierExt.kt` — `makeLayout(layout)`
  - `appearance/AppearanceModifierExt.kt` — `@Composable makeAppearance(appearance, isEnabled, isSelected, interactionSource)`
  - `event/EventModifierExt.kt` — `makeEvents(events, interactionSource, isEnabled, eventConsumer)`
  - `padding/PaddingModifierExt.kt` — `makePadding(padding)`
  - `docs/project/architecture.md:43-47` — `ARCH-4`
- Паттерны: цепочки модификаторов сравниваются в спеке — `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/LayoutModifierExtSpec.kt`
- Зависимости: новых нет; `remember`, `testTag` и `MutableInteractionSource` уже доступны модулю
- Код плана собран на копии проекта: `:uidesign-compose-core:check` — `BUILD SUCCESSFUL`. Там же пробные вызовы для `Container`, `Pressable`, `ScrollList` и `TextField`: `when` по `ContainerEvent` собирается без `else`, нужная из двух функций выбирается сама

## Структура файлов
Карта пакетов `uidesign-compose-core`:
- `component` — общая часть компонента
- `layout` — размеры компонента (пакет есть)
- Источник структуры: `docs/project/layout.md` (`LAYOUT-1`, `LAYOUT-2`)

Отвечает за метку компонента:
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentTestIdModifierExt.kt` — метка из `testId`; вход: `makeTestId(testId: ComponentTestId?): Modifier`
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentTestIdModifierExtSpec.kt` — метка задана и не задана
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentTestIdModifierExtSpecData.kt` — метка для спеки

Отвечает за общую часть компонента:
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentModifierExt.kt` — порядок общих модификаторов; вход: две `makeComponent`
- Изменить: `docs/project/architecture.md:43-47` — `ARCH-4` называет `makeComponent` и показывает пример

Отвечает за готовые размеры:
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/LayoutExt.kt` — заготовки `Layout`
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/LayoutExtSpec.kt` — размеры каждой заготовки

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — отдельный параметр `events` у `makeComponent`; готовые значения `Layout`
- Решения:
  - `events` — отдельный параметр: в `Component` это `Set<Event>?`, тип компонента терялся бы; забытое новое событие — ошибка сборки
  - `interactionSource` у нажимаемых по умолчанию создаёт `makeComponent`: сам по себе он нужен только `Pressable`
  - у остальных компонентов источник по умолчанию `null`: пишет в него только поле ввода
  - `isSelected` — ради `Appearance.Selectable`, который есть в моделях
  - `makeTestId` без `@Composable` — проверяется unit-тестом (`ARCH-5`)
- Как вписывается в систему: `ARCH-4` — одно расширение общей части, `LAYOUT-2` — имена файлов
- Обратная совместимость: не нужна — готовые функции не меняются
- Запасной: нет — код уже собран и проверен на копии
- Отклонено:
  - `makeComponent` только с `component` — обработчик получает общий `Event`, нужен `else`, новое событие молча не сработает
  - одна функция на все компоненты — `TextField` и `ScrollList` передавали бы обработчик, который не сработает, а выключенное поле гасило бы нажатия
  - `createLayout(width, height)` — частые случаи длиннее, `min` и `max` не задать
  - имена `max…` у заготовок — `max` в `LayoutDimension` уже значит верхнюю границу

## Технические детали
- Поток обработки: `modifier` родителя → `makeTestId` → `makeLayout` → `makeAppearance` → `makeEvents` (только у нажимаемых) → `makePadding`
- Заготовки, ширина × высота: `fillWidth` — `Fill` × `Hug`; `fillHeight` — `Hug` × `Fill`; `fill` — `Fill` × `Fill`; `hug` — `Hug` × `Hug`; `makeSquare(size)` — `Fixed(size)` × `Fixed(size)`. `position` — `Flow`, `min` и `max` не заданы

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: основа для сборки компонентов готова
  - [x] Задача 1: метка компонента из `testId`
  - [x] Задача 2: общая часть компонента одним вызовом
  - [ ] Задача 3: готовые размеры `Layout`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Порядок модификаторов посмотреть на экране с первым компонентом

## PR 1: основа для сборки компонентов готова
**Объём:** `uidesign-compose-core` — 3 файла кода, 2 спеки и данные одной из них; `docs/project/architecture.md` — `ARCH-4`; ≈ 7 файлов

### Задача 1: метка компонента из `testId`
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentTestIdModifierExt.kt` — метка из `testId`
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentTestIdModifierExtSpec.kt` — метка задана и не задана
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentTestIdModifierExtSpecData.kt` — метка для спеки

- [x] 1. Тест: метка добавлена в конец цепочки; `null` цепочку не меняет
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.component

  import androidx.compose.foundation.layout.padding
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.platform.testTag
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.core.component.definitions.ComponentTestId
  import io.kotest.core.spec.style.BehaviorSpec

  class ComponentTestIdModifierExtSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "testId: ${case.arg1}" },
          case(
              arg1 = ComponentTestId(value = TEST_ID),
              arg2 = Modifier.padding(8.dp)
                  .testTag(TEST_ID),
          ),
          case(arg1 = null, arg2 = Modifier.padding(8.dp)),
      ) { testId, expected ->
          shouldReturnTest(expected, options = TestOptions(name = "цепочка модификаторов")) {
              Modifier.padding(8.dp)
                  .makeTestId(testId)
          }
      }
  })
  ```
  Данные — `ComponentTestIdModifierExtSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.component

  const val TEST_ID = "checkout.payButton"
  ```
- [x] 2. Минимальный код: `makeTestId`
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.component

  import androidx.compose.ui.Modifier
  import androidx.compose.ui.platform.testTag
  import io.github.nakulov.uidesign.core.component.definitions.ComponentTestId

  internal fun Modifier.makeTestId(testId: ComponentTestId?): Modifier {
      if (testId == null) return this
      return testTag(testId.value)
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ComponentTestIdModifierExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Метка компонента ставится расширением makeTestId»

### Задача 2: общая часть компонента одним вызовом
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentModifierExt.kt` — порядок общих модификаторов
- Изменить: `docs/project/architecture.md:43-47` — `ARCH-4` называет `makeComponent`

- [x] 1. Тест: не применим — обе функции `@Composable`, в них только вызовы готовых частей по порядку; `@Composable` вне подсчёта покрытия (`docs/project/deviations.md`, `KT-TEST-7`)
- [x] 2. Минимальный код: две `makeComponent` и общая приватная `makeFrame`
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.component

  import androidx.compose.foundation.interaction.InteractionSource
  import androidx.compose.foundation.interaction.MutableInteractionSource
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.compose.ui.Modifier
  import io.github.nakulov.uidesign.compose.core.appearance.makeAppearance
  import io.github.nakulov.uidesign.compose.core.event.makeEvents
  import io.github.nakulov.uidesign.compose.core.layout.makeLayout
  import io.github.nakulov.uidesign.compose.core.padding.makePadding
  import io.github.nakulov.uidesign.core.component.Component
  import io.github.nakulov.uidesign.core.event.Event

  /**
   * Применяет общую часть нажимаемого компонента [component]: метку `testId`, размеры, вид, нажатия и отступы.
   * Своё компонент добавляет после неё.
   *
   * [events] — события того же компонента, например `container.events`. Отдельный параметр сохраняет их тип:
   * [eventConsumer] получает `ContainerEvent`, а не общий `Event`.
   *
   * [interactionSource] передаёт компонент, который сам следит за нажатием, например меняет по нему содержимое.
   *
   * `id` и `layout.position` не применяются: они нужны родителю.
   */
  @Composable
  public fun <E : Event> Modifier.makeComponent(
      component: Component,
      events: Set<E>?,
      interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
      isEnabled: Boolean = true,
      isSelected: Boolean = false,
      eventConsumer: (E) -> Unit,
  ): Modifier {
      // Нажатия — после вида: обрезка по скруглению ограничивает и область нажатия. И до отступов: они тоже нажимаются.
      return makeFrame(
          component = component,
          interactionSource = interactionSource,
          isEnabled = isEnabled,
          isSelected = isSelected,
      )
          .makeEvents(
              events = events,
              interactionSource = interactionSource,
              isEnabled = isEnabled,
              eventConsumer = eventConsumer,
          )
          .makePadding(component.padding)
  }

  /**
   * Применяет общую часть компонента [component], который не обрабатывает `click` и `longPress`: метку `testId`,
   * размеры, вид и отступы. Своё компонент добавляет после неё.
   *
   * [interactionSource] — источник, в который компонент сообщает о фокусе, например источник поля ввода; `null` —
   * следить не за чем.
   *
   * `id` и `layout.position` не применяются: они нужны родителю.
   */
  @Composable
  public fun Modifier.makeComponent(
      component: Component,
      interactionSource: InteractionSource? = null,
      isEnabled: Boolean = true,
      isSelected: Boolean = false,
  ): Modifier {
      return makeFrame(
          component = component,
          interactionSource = interactionSource,
          isEnabled = isEnabled,
          isSelected = isSelected,
      )
          .makePadding(component.padding)
  }

  // Отступы добавляет вызывающий, последними: размеры, фон и обводка относятся к компоненту вместе с отступами.
  @Composable
  private fun Modifier.makeFrame(
      component: Component,
      interactionSource: InteractionSource?,
      isEnabled: Boolean,
      isSelected: Boolean,
  ): Modifier {
      // Размеры — до вида: фон и обводка рисуются по границе заданного размера.
      return makeTestId(component.testId)
          .makeLayout(component.layout)
          .makeAppearance(
              appearance = component.appearance,
              isEnabled = isEnabled,
              isSelected = isSelected,
              interactionSource = interactionSource,
          )
  }
  ```
- [x] 3. Документация: в `docs/project/architecture.md`, `ARCH-4`, после строки «- Причина порядка записана в его коде: …» (строка 47) добавить
  ````markdown
  - Это расширение — `makeComponent`. События нажимаемый компонент передаёт отдельно: так сохраняется их тип.

  ```kotlin
  // Разрешено
  modifier.makeComponent(container, container.events) { event -> … }

  // Запрещено — порядок задаёт сам компонент
  modifier.makeLayout(container.layout)
      .makePadding(container.padding)
  ```
  ````
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — код и документация вместе: «Общая часть компонента применяется одним вызовом makeComponent»

### Задача 3: готовые размеры `Layout`
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/layout/LayoutExt.kt` — заготовки `Layout`
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/layout/LayoutExtSpec.kt` — размеры каждой заготовки

- [ ] 1. Тест: каждая заготовка равна `Layout`, записанному полностью
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.layout

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.kotest.core.spec.style.BehaviorSpec

  class LayoutExtSpec : BehaviorSpec({
      shouldReturnTest(
          expected = Layout(
              width = LayoutDimension(sizing = LayoutSizing.Fill),
              height = LayoutDimension(sizing = LayoutSizing.Hug),
          ),
          options = TestOptions(name = "fillWidth"),
      ) {
          Layout.fillWidth
      }

      shouldReturnTest(
          expected = Layout(
              width = LayoutDimension(sizing = LayoutSizing.Hug),
              height = LayoutDimension(sizing = LayoutSizing.Fill),
          ),
          options = TestOptions(name = "fillHeight"),
      ) {
          Layout.fillHeight
      }

      shouldReturnTest(
          expected = Layout(
              width = LayoutDimension(sizing = LayoutSizing.Fill),
              height = LayoutDimension(sizing = LayoutSizing.Fill),
          ),
          options = TestOptions(name = "fill"),
      ) {
          Layout.fill
      }

      shouldReturnTest(
          expected = Layout(
              width = LayoutDimension(sizing = LayoutSizing.Hug),
              height = LayoutDimension(sizing = LayoutSizing.Hug),
          ),
          options = TestOptions(name = "hug"),
      ) {
          Layout.hug
      }

      shouldReturnTest(
          expected = Layout(
              width = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xl3)),
              height = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xl3)),
          ),
          options = TestOptions(name = "makeSquare"),
      ) {
          Layout.makeSquare(Size.Xl3)
      }
  })
  ```
- [ ] 2. Минимальный код: четыре свойства и `makeSquare`
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.layout

  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.foundation.size.Size

  /** Ширина — всё доступное место, высота — по содержимому. */
  public val Layout.Companion.fillWidth: Layout
      get() = Layout(
          width = LayoutDimension(sizing = LayoutSizing.Fill),
          height = LayoutDimension(sizing = LayoutSizing.Hug),
      )

  /** Ширина — по содержимому, высота — всё доступное место. */
  public val Layout.Companion.fillHeight: Layout
      get() = Layout(
          width = LayoutDimension(sizing = LayoutSizing.Hug),
          height = LayoutDimension(sizing = LayoutSizing.Fill),
      )

  public val Layout.Companion.fill: Layout
      get() = Layout(
          width = LayoutDimension(sizing = LayoutSizing.Fill),
          height = LayoutDimension(sizing = LayoutSizing.Fill),
      )

  public val Layout.Companion.hug: Layout
      get() = Layout(
          width = LayoutDimension(sizing = LayoutSizing.Hug),
          height = LayoutDimension(sizing = LayoutSizing.Hug),
      )

  public fun Layout.Companion.makeSquare(size: Size): Layout {
      val side = LayoutDimension(sizing = LayoutSizing.Fixed(value = size))
      return Layout(width = side, height = side)
  }
  ```
- [ ] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*LayoutExtSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе: «Частые размеры есть готовыми в Layout»

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: обе `makeComponent` публичные и собираются, порядок вызовов — как в «Потоке обработки»; `LayoutExtSpec` зелёная
- [ ] Крайние случаи обработаны: `testId` не задан; `events` `null` или пустой — нажатие получает внешний компонент (`makeEvents`)
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: `ARCH-4` в `docs/project/architecture.md` называет `makeComponent`

## Открыто
- Нет

## После завершения
- Ручная проверка, с первым компонентом в сэмпле: фон закрывает отступы, нажатие срабатывает и на отступах, содержимое сдвинуто внутрь
