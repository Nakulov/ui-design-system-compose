# Вид компонента применяется одним вызовом makeAppearance

**Цель:** компонент применяет вид из модели `Appearance` для своего состояния одним вызовом `Modifier.makeAppearance`.
**Архитектура:** `makeAppearance` читает нажатие и фокус из `InteractionSource`, обычная функция `toPlain` выбирает `Appearance.Plain`, затем слои применяются в одном заданном порядке. Слои собираются из расширений частей: готовых `makeShadow`, `makeStroke`, `toShape` и новых `makeBackground`, `makeOverlay`.
**Стек:** Kotlin Multiplatform 2.5.0, Compose Multiplatform 1.13.0, `uidesign-models` 0.3.0, KotestKit 2.3.1

---

## Ограничения
- Не трогать: `appearance/AppearanceStrokeModifierExt.kt`, `elevation/`, `corners/`, `color/` в `uidesign-compose-core` — их функции только вызываются, публичность `makeStroke` и `makeShadow` не меняется (груминг #48)
- Не трогать: `uidesign-compose-sample` — экрана в этой задаче нет, вид смотрим с первым компонентом (груминг #48)
- Отступление: `KT-TEST-7` — функции `@Composable` не входят в подсчёт покрытия, поэтому `makeAppearance`, `makeBackground` и `makeOverlay` без автотестов, а вся отрисовка лежит внутри `@Composable` — согласовано: `docs/project/deviations.md`

## Обзор
- Что реализуется: `Modifier.makeAppearance(appearance, isEnabled, isSelected, interactionSource)` для всех вариантов `Appearance`.
- Какую проблему решает, что даёт: компонент не разбирает модель и не собирает слои сам (`ARCH-1`, `ARCH-4`).
- Как встраивается: пакет `appearance/` модуля `uidesign-compose-core`, рядом с `makeStroke`.
- Критерии цели:
  - `Container`, `Text`, `Image`, `ScrollList` смогут вызвать `makeAppearance(component.appearance)`, `Pressable` и `TextField` — с `isEnabled` и `interactionSource`;
  - выбор вида покрыт тестами для `Plain`, `Control`, `Focusable`, `Selectable`;
  - слои снизу вверх: тень, фон, содержимое, наложение, обводка;
  - `./gradlew :uidesign-compose-core:check` проходит с порогом покрытия 100.

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceStrokeModifierExt.kt:19` — `@Composable Modifier.makeStroke(stroke: AppearanceStroke, shape: Shape): Modifier`
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationModifierExt.kt:24` — `@Composable Modifier.makeShadow(elevation: Elevation, shape: Shape): Modifier`
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/corners/CornerRadiusExt.kt:8` — `CornerRadius.toShape(): Shape`
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/color/ColorRoleExt.kt` — `@Composable ColorRole.toColor(): Color`
  - `uidesign-compose-core/build.gradle.kts:11` — `compose-foundation` подключён через `implementation`
  - `docs/project/architecture.md:33` — перечень частей `makeAppearance`
- Паттерны: `XExt.kt` — преобразования, `XModifierExt.kt` — применение к `Modifier` (`LAYOUT-2`); отрисовка через `drawWithCache` — как в `makeShadow`.
- Зависимости: модели `Appearance`, `AppearanceFill` — `uidesign-models` 0.3.0; `InteractionSource`, `collectIsPressedAsState`, `collectIsFocusedAsState` — `compose-foundation`.
- Проверено при плане: код всех задач собран на копии проекта, `:uidesign-compose-core:check` прошёл; карточки отрисованы в PNG на десктопе — порядок слоёв верный, наложение скруглено и без `clip`, тень не обрезана, кромки фона при `clip` на глаз не видно, нажатие меняет вид, выключенная кнопка на него не отвечает.

## Структура файлов
Пакет один — `appearance/` (`LAYOUT-1`), новых пакетов нет. Пути — от `uidesign-compose-core/`.

Выбирает вид по состоянию:
- Создать: `src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExt.kt` — выбор `Plain` по состоянию; вход: `Appearance.toPlain(isEnabled, isSelected, isPressed, isFocused): Appearance.Plain`
- Создать: `src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExtSpec.kt` — выбор для всех вариантов и состояний
- Создать: `src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExtSpecData.kt` — модели с разными видами

Рисует заливку:
- Создать: `src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceFillModifierExt.kt` — заливка формы; вход: `Modifier.makeBackground(fill, shape): Modifier`, `Modifier.makeOverlay(fill, shape): Modifier`

Применяет вид:
- Создать: `src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceModifierExt.kt` — порядок слоёв вида; вход: `Modifier.makeAppearance(appearance, isEnabled, isSelected, interactionSource): Modifier`
- Изменить: `build.gradle.kts:11` — `compose-foundation` через `api`
- Изменить: `docs/project/architecture.md:33` (от корня репозитория) — полный перечень частей `makeAppearance`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — одна `makeAppearance` с выбором состояния внутри.
- Решения:
  - нажатие и фокус — из `InteractionSource`, того же, что у `clickable` или поля ввода — компонент не хранит их сам;
  - `isEnabled` и `isSelected` — параметры: `InteractionSource` о них не сообщает;
  - `interactionSource: InteractionSource? = null` — у компонентов без нажатия нет лишнего источника и подписок;
  - цепочка `makeShadow` → `makeStroke` → `makeOverlay` → `makeBackground` → `clip` — `clip` не обрезает тень, обводка ложится поверх наложения;
  - `compose-foundation` — через `api`: `InteractionSource` виден в публичной функции (меняет решение #44).
- Как вписывается в систему: расширение общей части компонента (`ARCH-4`) позже вызовет `makeAppearance` между `makeLayout` и `makePadding`.
- Обратная совместимость: не нужна — функция новая, существующие сигнатуры не меняются.
- Запасной: нет — код проверен на копии.
- Отклонено: публичная `toPlain(…)` до `makeAppearance` — у кнопки и поля два вызова.
- Отклонено: перегрузки `makeAppearance` под каждый вариант — лишние функции ради защиты от забытого состояния.
- Отклонено: `isPressed` и `isFocused` параметрами — их уже сообщает `InteractionSource`.
- Отклонено: `remember { MutableInteractionSource() }` по умолчанию — в пустой источник никто не пишет, лишний объект у каждого компонента.

## Технические детали
- Выбор вида:

  | Вариант | Правило |
  |---|---|
  | `Plain` | как есть, флаги не влияют |
  | `Control` | выключен → `disabled`, нажат → `pressed`, иначе `default`; фокус не влияет |
  | `Focusable` | выключен → `disabled`, в фокусе → `focused`, иначе `default`; нажатие не влияет |
  | `Selectable` | `selected` или `unselected` по `isSelected`, дальше как `Control` |

- Форма — одна на все слои: `cornerRadius?.toShape()` или `RectangleShape`.
- Слой, который в модели `null`, пропускается; пустой `Plain` возвращает `Modifier` без изменений.
- Своих исключений нет. Плавного перехода между состояниями нет: в контракте его нет.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: компонент применяет вид одним вызовом `makeAppearance`
  - [x] Задача 1: Выбор вида по состоянию
  - [x] Задача 2: Заливка фона и наложения
  - [ ] Задача 3: Вид одним вызовом
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- вид на Android — с первым компонентом

## PR 1: компонент применяет вид одним вызовом makeAppearance
**Объём:** 3 файла кода, спека и её данные, `build.gradle.kts`, `docs/project/architecture.md`; ≈ 7 файлов

### Задача 1: Выбор вида по состоянию
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExt.kt` — выбор `Plain` по состоянию
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExtSpec.kt` — все варианты и состояния
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceExtSpecData.kt` — модели с разными видами

- [x] 1. Тест: каждый вариант в каждом состоянии даёт свой `Plain`; у всех видов разный радиус, поэтому перепутанные состояния видны

  `AppearanceExtSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.appearance

  import io.github.nakulov.uidesign.core.appearance.Appearance
  import io.github.nakulov.uidesign.foundation.corners.CornerRadius

  fun makeControl(): Appearance.Control {
      return Appearance.Control(
          default = makeDefaultPlain(),
          pressed = makePressedPlain(),
          disabled = makeDisabledPlain(),
      )
  }

  fun makeFocusable(): Appearance.Focusable {
      return Appearance.Focusable(
          default = makeDefaultPlain(),
          focused = makeFocusedPlain(),
          disabled = makeDisabledPlain(),
      )
  }

  fun makeSelectable(): Appearance.Selectable {
      return Appearance.Selectable(
          unselected = makeControl(),
          selected = Appearance.Control(
              default = makeSelectedDefaultPlain(),
              pressed = makeSelectedPressedPlain(),
              disabled = makeSelectedDisabledPlain(),
          ),
      )
  }

  fun makeDefaultPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 1)
  }

  fun makePressedPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 2)
  }

  fun makeFocusedPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 3)
  }

  fun makeDisabledPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 4)
  }

  fun makeSelectedDefaultPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 5)
  }

  fun makeSelectedPressedPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 6)
  }

  fun makeSelectedDisabledPlain(): Appearance.Plain {
      return makeRoundedPlain(radius = 7)
  }

  private fun makeRoundedPlain(radius: Int): Appearance.Plain {
      return Appearance.Plain(cornerRadius = CornerRadius.Custom(value = radius))
  }
  ```

  `AppearanceExtSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.appearance

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class AppearanceExtSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> case.arg1 },
          case(
              arg1 = "plain: обычный",
              arg2 = makeDefaultPlain(),
              arg3 = makeDefaultPlain(),
              arg4 = true,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "plain: выключен, выбран, нажат и в фокусе",
              arg2 = makeDefaultPlain(),
              arg3 = makeDefaultPlain(),
              arg4 = false,
              arg5 = true,
              arg6 = true,
              arg7 = true,
          ),
          case(
              arg1 = "control: обычный",
              arg2 = makeDefaultPlain(),
              arg3 = makeControl(),
              arg4 = true,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "control: нажат",
              arg2 = makePressedPlain(),
              arg3 = makeControl(),
              arg4 = true,
              arg5 = false,
              arg6 = true,
              arg7 = false,
          ),
          case(
              arg1 = "control: выключен",
              arg2 = makeDisabledPlain(),
              arg3 = makeControl(),
              arg4 = false,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "control: выключен и нажат",
              arg2 = makeDisabledPlain(),
              arg3 = makeControl(),
              arg4 = false,
              arg5 = false,
              arg6 = true,
              arg7 = false,
          ),
          case(
              arg1 = "control: в фокусе",
              arg2 = makeDefaultPlain(),
              arg3 = makeControl(),
              arg4 = true,
              arg5 = false,
              arg6 = false,
              arg7 = true,
          ),
          case(
              arg1 = "focusable: обычный",
              arg2 = makeDefaultPlain(),
              arg3 = makeFocusable(),
              arg4 = true,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "focusable: в фокусе",
              arg2 = makeFocusedPlain(),
              arg3 = makeFocusable(),
              arg4 = true,
              arg5 = false,
              arg6 = false,
              arg7 = true,
          ),
          case(
              arg1 = "focusable: выключен",
              arg2 = makeDisabledPlain(),
              arg3 = makeFocusable(),
              arg4 = false,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "focusable: выключен и в фокусе",
              arg2 = makeDisabledPlain(),
              arg3 = makeFocusable(),
              arg4 = false,
              arg5 = false,
              arg6 = false,
              arg7 = true,
          ),
          case(
              arg1 = "focusable: нажат",
              arg2 = makeDefaultPlain(),
              arg3 = makeFocusable(),
              arg4 = true,
              arg5 = false,
              arg6 = true,
              arg7 = false,
          ),
          case(
              arg1 = "selectable: не выбран",
              arg2 = makeDefaultPlain(),
              arg3 = makeSelectable(),
              arg4 = true,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "selectable: не выбран и нажат",
              arg2 = makePressedPlain(),
              arg3 = makeSelectable(),
              arg4 = true,
              arg5 = false,
              arg6 = true,
              arg7 = false,
          ),
          case(
              arg1 = "selectable: не выбран и выключен",
              arg2 = makeDisabledPlain(),
              arg3 = makeSelectable(),
              arg4 = false,
              arg5 = false,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "selectable: выбран",
              arg2 = makeSelectedDefaultPlain(),
              arg3 = makeSelectable(),
              arg4 = true,
              arg5 = true,
              arg6 = false,
              arg7 = false,
          ),
          case(
              arg1 = "selectable: выбран и нажат",
              arg2 = makeSelectedPressedPlain(),
              arg3 = makeSelectable(),
              arg4 = true,
              arg5 = true,
              arg6 = true,
              arg7 = false,
          ),
          case(
              arg1 = "selectable: выбран и выключен",
              arg2 = makeSelectedDisabledPlain(),
              arg3 = makeSelectable(),
              arg4 = false,
              arg5 = true,
              arg6 = false,
              arg7 = false,
          ),
      ) { name, expected, appearance, isEnabled, isSelected, isPressed, isFocused ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              appearance.toPlain(
                  isEnabled = isEnabled,
                  isSelected = isSelected,
                  isPressed = isPressed,
                  isFocused = isFocused,
              )
          }
      }
  })
  ```
- [x] 2. Минимальный код: `AppearanceExt.kt`
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.appearance

  import io.github.nakulov.uidesign.core.appearance.Appearance

  internal fun Appearance.toPlain(
      isEnabled: Boolean,
      isSelected: Boolean,
      isPressed: Boolean,
      isFocused: Boolean,
  ): Appearance.Plain {
      return when (this) {
          is Appearance.Plain -> this

          is Appearance.Control -> toPlain(isEnabled, isPressed)

          is Appearance.Selectable -> {
              val control = if (isSelected) selected else unselected
              control.toPlain(isEnabled, isPressed)
          }

          is Appearance.Focusable -> toPlain(isEnabled, isFocused)
      }
  }

  private fun Appearance.Control.toPlain(isEnabled: Boolean, isPressed: Boolean): Appearance.Plain {
      return when {
          !isEnabled -> disabled
          isPressed -> pressed
          else -> default
      }
  }

  private fun Appearance.Focusable.toPlain(isEnabled: Boolean, isFocused: Boolean): Appearance.Plain {
      return when {
          !isEnabled -> disabled
          isFocused -> focused
          else -> default
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Вид компонента выбирается по его состоянию»

### Задача 2: Заливка фона и наложения
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceFillModifierExt.kt` — заливка формы
- Тест: не применим — функции `@Composable` (`KT-TEST-7`, `docs/project/deviations.md`); отрисовка проверена при плане

- [x] 1. Код: `AppearanceFillModifierExt.kt`; отрисовка наложения остаётся внутри `@Composable`, иначе упадёт порог покрытия
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.appearance

  import androidx.compose.foundation.background
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.draw.drawWithCache
  import androidx.compose.ui.graphics.Shape
  import androidx.compose.ui.graphics.drawOutline
  import io.github.nakulov.uidesign.compose.core.color.toColor
  import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill

  @Composable
  internal fun Modifier.makeBackground(fill: AppearanceFill, shape: Shape): Modifier {
      return when (fill) {
          is AppearanceFill.Solid -> {
              val color = fill.value
                  .toColor()
              background(color, shape)
          }
      }
  }

  @Composable
  internal fun Modifier.makeOverlay(fill: AppearanceFill, shape: Shape): Modifier {
      return when (fill) {
          is AppearanceFill.Solid -> {
              val color = fill.value
                  .toColor()
              drawWithCache {
                  val outline = shape.createOutline(
                      size,
                      layoutDirection,
                      density = this,
                  )
                  onDrawWithContent {
                      drawContent()
                      drawOutline(outline, color)
                  }
              }
          }
      }
  }
  ```
- [x] 2. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит: «Фон и наложение компонента рисуются из AppearanceFill»

### Задача 3: Вид одним вызовом
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceModifierExt.kt` — порядок слоёв вида
- Изменить: `uidesign-compose-core/build.gradle.kts:11` — `compose-foundation` через `api`
- Изменить: `docs/project/architecture.md:33` — полный перечень частей
- Тест: не применим — функции `@Composable` (`KT-TEST-7`, `docs/project/deviations.md`); выбор вида покрыт в задаче 1, отрисовка проверена при плане

- [ ] 1. Зависимость: в `uidesign-compose-core/build.gradle.kts` `InteractionSource` становится частью публичной функции
  ```kotlin
  // было
  implementation(libs.compose.foundation)

  // стало
  api(libs.compose.foundation)
  ```
- [ ] 2. Код: `AppearanceModifierExt.kt`
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.appearance

  import androidx.compose.foundation.interaction.InteractionSource
  import androidx.compose.foundation.interaction.collectIsFocusedAsState
  import androidx.compose.foundation.interaction.collectIsPressedAsState
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.draw.clip
  import androidx.compose.ui.graphics.RectangleShape
  import io.github.nakulov.uidesign.compose.core.corners.toShape
  import io.github.nakulov.uidesign.compose.core.elevation.makeShadow
  import io.github.nakulov.uidesign.core.appearance.Appearance

  /**
   * Применяет вид [appearance] для текущего состояния компонента: тень, фон, наложение, обводку и обрезку.
   *
   * Отступы добавляются после него: фон и обрезка идут по границе компонента, а не по отступам.
   *
   * [interactionSource] — источник нажатия и фокуса, тот же, что у `clickable` или поля ввода; `null` — компонент
   * не нажимается и не получает фокус. Источник создаётся один раз: после подмены во время нажатия компонент
   * может остаться нажатым до следующего касания.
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
      return makePlain(plain)
  }

  @Composable
  private fun Modifier.makePlain(plain: Appearance.Plain): Modifier {
      val shape = plain.cornerRadius
          ?.toShape() ?: RectangleShape
      // Тень — до clip: он обрезает всё, что выходит за границы компонента.
      val shadowed = plain.shadow
          ?.let { shadow -> makeShadow(shadow, shape) } ?: this
      // Обводка и наложение рисуют сначала всё, что после них, затем себя: обводка раньше — значит, выше.
      val stroked = plain.stroke
          ?.let { stroke -> shadowed.makeStroke(stroke, shape) } ?: shadowed
      val overlaid = plain.overlay
          ?.let { fill -> stroked.makeOverlay(fill, shape) } ?: stroked
      val filled = plain.background
          ?.let { fill -> overlaid.makeBackground(fill, shape) } ?: overlaid
      // clip — последний: обрезает только содержимое.
      return if (plain.isClip) filled.clip(shape) else filled
  }
  ```
- [ ] 3. Документация: в `docs/project/architecture.md`, правило `ARCH-3`
  ```text
  // было
  - Составная модель собирается из расширений своих частей: `makeAppearance` вызывает расширения заливки, обводки и скругления.

  // стало
  - Составная модель собирается из расширений своих частей: `makeAppearance` вызывает расширения тени, обводки, наложения, фона и скругления.
  ```
- [ ] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Вид компонента применяется одним вызовом makeAppearance»

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `makeAppearance` публичная, принимает любой `Appearance`, `makeBackground`, `makeOverlay` и `toPlain` — `internal`
- [ ] Крайние случаи обработаны: выключен и нажат, выключен и в фокусе, пустой `Plain`, `interactionSource = null`
- [ ] Слои, их порядок и `drawWithCache` в задачах 2 и 3 — как в плане: отрисовка уже проверена при плане. Правка только форматирования или имён повторной отрисовки не требует. Изменилось другое — на копии проекта во временной папке, не в рабочей: временная спека в `desktopTest` с зависимостью `compose.desktop.currentOs`, `ImageComposeScene` с плотностью 2, `render()` → `encodeToData()` → PNG. Карточки 100×100 dp с содержимым во всю площадь: все слои и полупрозрачное наложение без `clip`; то же с `clip`; `clip` и тень без обводки и наложения; `Control` до и после `PressInteraction.Press`; `Control` с `isEnabled = false`. Ожидание: тень снаружи, обводка поверх наложения, наложение скруглено и без `clip`, нажатая кнопка меняет вид, выключенная — нет
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: `docs/project/architecture.md`, `ARCH-3` — обновлена

## Открыто
- нет

## После завершения
- Ручная проверка: вид на Android — вместе с первым компонентом: порядок слоёв, край тени и кромка фона при `clip`
