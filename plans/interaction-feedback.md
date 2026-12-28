# Компонент показывает нажатие, наведение и фокус

**Цель:** нажимаемый компонент показывает волну при нажатии, подсветку при наведении и кольцо фокуса при работе с клавиатуры.
**Архитектура:** коробка `ComponentRoot` — один узел с цепочкой модификаторов; отклик рисует `indication` у `combinedClickable`, он стоит между наложением и обводкой. Волну, подсветку и кольцо рисует библиотека `material3-ripple`, цвет и вид отдаёт функция темы `ComponentTheme.getRipple`. Индикатор без своих событий передаёт компоненту и нажатие, и наведение.
**Стек:** Kotlin Multiplatform (Android, десктоп), Compose Multiplatform 1.13.0, `org.jetbrains.compose.material3:material3-ripple` 1.13.0, Kotest, KotestKit, mockk.

---

## Ограничения
- Весь код — в `commonMain`: API библиотеки и `ComponentTheme` общие, наведение и фокус бывают и на Android (журнал груминга).
- `material3` целиком в core не подключаем: понадобится сложному компоненту — подключится в его модуле (журнал груминга).
- Классы Material в публичный API не выходят: зависимость — `implementation`, снаружи видны только `ComponentRipple` и `ComponentFocusRing` (журнал груминга).
- Не трогать: модели `uidesign-models` — они общие для Android и iOS, отклик на касание у платформ разный (журнал груминга).

## Обзор
- Что реализуется: волна от точки касания, подсветка под мышью, двойное кольцо фокуса; настройка каждой части в теме.
- Какую проблему решает, что даёт: сейчас `PressModifier.kt:20` ставит `indication = null`: виден только вид `pressed` из модели, а наведение и фокус не видны совсем.
- Как встраивается: модули компонентов ничего не меняют, отклик появляется у всех, кто рисует коробку через `ComponentRoot`.
- Критерии цели:
  1. При нажатии видна волна поверх вида `pressed`; она над наложением и под обводкой, обрезана по скруглению, не меняет тень и бейдж. Содержимое нажимаемого компонента обрезано по скруглению и без `clip`.
  2. Под мышью компонент подсвечен.
  3. Кольцо фокуса видно после Tab и не видно после нажатия мышью; оно идёт по скруглению сразу за обводкой.
  4. Цвет по умолчанию контрастен видимому фону; полупрозрачный или не заданный фон — по `isDark`.
  5. Тема переопределяет отклик по виду компонента, выключает любую часть или весь отклик (`null`).
  6. У выключенного и ненажимаемого компонента отклика нет; выключили во время нажатия — волна гаснет.
  7. Смена темы во время нажатия меняет цвет и не обрывает волну.
  8. Нажатие на бейдж без своих событий пускает волну от точки касания, мышь над ним подсвечивает компонент.

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/ComponentRoot.kt` — коробка компонента
  - `…/core/appearance/ComponentAppearance.kt` — слои оформления одним модификатором
  - `…/core/event/PressModifier.kt`, `ForwardedPress.kt`, `ComponentPress.kt` — нажатия
  - `…/core/indicator/IndicatorLayout.kt` — раскладка индикаторов
  - `…/core/theme/ComponentTheme.kt`, `RoleColor.kt` — тема и цвет роли
- Паттерны: экранные спеки берут `SampleScreen`, `getUiResult`, `getScreenPixel`; тему для случая меняет `spyk(SampleTheme())`, как в `RoleColorSpec.kt`.
- Зависимости: `createRippleModifierNode(interactionSource, configuration)` и `RippleNodeConfiguration` из `material3-ripple`; `LocalInputModeManager` из Compose UI.
- Проверено на копии репозитория 2026-12-28: код блока 1 с задачей 3а отдельно, затем с задачей 4 и с задачами 4–5 проходит `:uidesign-compose-core:check` (тесты, detekt, покрытие 100). Вид на Android глазами не проверен.

В путях ниже:
- `<main>` — `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core`
- `<commonTest>` — `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core`
- `<desktopTest>` — `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core`

## Структура файлов
Новых пакетов и модулей нет.

Отвечает за выбор отклика темой:
- Создать: `<main>/theme/ComponentRipple.kt` — настройки отклика; вход: `ComponentRipple(color, pressAlpha, hoverAlpha, focusRing)`
- Создать: `<main>/theme/ComponentFocusRing.kt` — настройки кольца; вход: `ComponentFocusRing(outerColor, innerColor, outerWidth, innerWidth)`
- Создать: `<main>/theme/DefaultRipple.kt` — отклик по умолчанию; вход: `ComponentTheme.getDefaultRipple(appearance): ComponentRipple`
- Создать: `<main>/theme/FillColor.kt` — цвет заливки в теме; вход: `ComponentTheme.getColor(fill): Color`
- Изменить: `<main>/theme/ComponentTheme.kt:24` — функция `getRipple`
- Создать: `<commonTest>/theme/DefaultRippleSpec.kt`, `DefaultRippleSpecData.kt` — отклик по умолчанию

Отвечает за слои оформления:
- Изменить: `<main>/appearance/ComponentAppearance.kt:28` — порядок слоёв; вход: `Modifier.withComponentAppearance(appearance, theme, pressModifier)`
- Изменить: `<main>/ComponentRoot.kt:41` — источник взаимодействий, отклик
- Изменить: `<desktopTest>/ComponentRootSpecData.kt`, `<desktopTest>/SampleScreen.kt:34` — данные, тема экрана

Отвечает за отклик на взаимодействие:
- Создать: `<main>/event/RippleIndication.kt` — перевод `ComponentRipple` в настройки библиотеки
- Создать: `<main>/event/RememberRippleIndication.kt` — один экземпляр отклика на компонент; вход: `rememberRippleIndication(ripple, appearance)`
- Создать: `<main>/event/FocusConfiguration.kt` — кольцо в настройках библиотеки; вход: `makeFocusConfiguration(ring, appearance, inputModeManager)`
- Изменить: `<main>/event/PressModifier.kt:19` — параметр `indication`
- Изменить: `<main>/event/ForwardedPress.kt:15` — точка касания в координатах компонента, наведение
- Изменить: `<main>/indicator/IndicatorLayout.kt:18` — место индикатора в носителе
- Создать: `<desktopTest>/event/RippleIndicationSpec.kt` — волна, подсветка, слои
- Создать: `<desktopTest>/event/FocusConfigurationSpec.kt` — кольцо фокуса
- Создать: `<desktopTest>/event/ForwardedPressSpec.kt` — касание и наведение через бейдж
- Создать: `<desktopTest>/screen/PressPosition.kt` — место нажатия для сравнения

Отвечает за сборку и описание:
- Изменить: `gradle/libs.versions.toml:22`, `uidesign-compose-core/build.gradle.kts:4` — зависимость
- Изменить: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — эталон API, порождается командой
- Изменить: `docs/project/components.md:26` — кто рисует отклик

Части из `appearance`, `event` и `theme` собирает `ComponentRoot.kt`: `withComponentAppearance` получает нажатие готовым модификатором, поэтому `appearance` не зависит от `event` и цикла нет (`COM-PKG-3`). Цвет заливки живёт в `theme`: он нужен и `appearance`, и отклику по умолчанию.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — рипл рисует `material3-ripple` в core, настройки даёт тема приложения.
- Решения:
  - Порядок слоёв: тень, фон, содержимое, наложение, отклик, обводка. Всё — на одном узле: базовую коробку получает каждый компонент, лишний узел умножился бы на все экраны и списки (решение пользователя, 2026-12-28).
  - Отклик рисует `combinedClickable` через `indication`. Перед ним `clip` по скруглению, поэтому содержимое нажимаемого компонента обрезано и без `clip` в модели, а углы за скруглением касание не ловят (решение пользователя, 2026-12-28; заменяет решение груминга «рипл содержимое не обрезает»). Тень стоит до `clip` и не обрезается.
  - `withComponentAppearance` — `internal`: вне core её никто не вызывает (`KT-CLASS-6`; решение пользователя, 2026-12-28).
  - Отклик передаётся в библиотеку функцией, которая читает состояние: смена темы меняет цвет и не обрывает волну.
  - Кольцо — только при `InputMode.Keyboard`: на десктопе Compose даёт фокус и от нажатия мышью (решение пользователя, 2026-12-28). Прячет кольцо прозрачный цвет, а не `FocusConfiguration.None`: вид кольца библиотека выбирает в момент фокуса и смену режима могла бы ещё не увидеть.
  - Видимый фон — наложение, смешанное с фоном. Цвет — тот из чёрного и белого, что контрастнее по WCAG: граница — яркость 0,179.
  - Прозрачность — из Material 3: нажатие 0,1, наведение 0,08. Кольцо — две линии по 2 dp: цвет отклика снаружи, противоположный внутри.
  - Наведение на бейдж без своих событий подсвечивает компонент, как нажатие на него (решение пользователя, 2026-12-28).
- Как вписывается в систему: `ComponentRoot` принимает те же параметры, модули компонентов не меняются. Тема без своей `getRipple` получает отклик по умолчанию.
- Обратная совместимость: не нужна для `withComponentAppearance` и `withComponentPress` (новый параметр `indication`) — потребителей нет; `ComponentTheme` получает функцию с реализацией по умолчанию, существующие темы собираются.
- Запасной: `material-ripple` — переходим, если `material3-ripple` не соберётся под одну из целей. Кольца фокуса в нём нет, его пришлось бы рисовать самим.
- Отклонено:
  - отдельный слой отклика (`AppearanceLayers`, `RippleLayer`) — до двух лишних узлов на компонент ради содержимого за границей; сделан в задачах 2 и 3, заменён в задаче 3а
  - `material-ripple` — наведение и фокус настраиваются только прозрачностью, кольца фокуса нет
  - `material3` целиком в core — вторая тема рядом с `ComponentTheme`, зависимость навязана всем приложениям
  - своя волна в core — анимацию, отмену и повторные нажатия пришлось бы писать самим
  - только нажатие — с клавиатуры не видно, где фокус
  - один цвет на тему — на светлых карточках и тёмных кнопках одной темы где-то не виден
  - цвет в модели — модель общая для Android и iOS

## Технические детали
- Структуры данных и изменения: `ComponentRipple(color: Color, pressAlpha: Float? = null, hoverAlpha: Float? = null, focusRing: ComponentFocusRing? = null)`; `focusRing` появляется в блоке 3. `null` выключает часть.
- Параметры и форматы: прозрачность — от 0 до 1; толщина линий — `Dp`. Отступ внешней линии — толщина обводки, внутренней — толщина обводки и внешней линии.
- Поток обработки: касание, мышь и клавиатура → `combinedClickable` и `withForwardedPress` → `interactionSource` → `RippleIndication`, её узел создаёт `combinedClickable`. Источник из `ComponentPress` пуст — `ComponentRoot` создаёт свой.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: нажимаемый компонент показывает нажатие и наведение
  - [x] Задача 1: Тема выбирает отклик по виду компонента
  - [x] Задача 2: Обводка рисуется отдельно от остального оформления
  - [x] Задача 3: Коробка рисует волну и подсветку
  - [x] ➕ Задача 3а: Волна рисуется на одном узле коробки
  - [x] Приёмка
- PR 2: индикатор без своих событий ведёт себя как часть компонента
  - [ ] Задача 4: Точка касания и наведение доходят до компонента через индикатор
  - [ ] Приёмка
- PR 3: с клавиатуры видно, где фокус
  - [ ] Задача 5: Кольцо фокуса
  - [ ] Задача 6: Правила проекта говорят, кто рисует отклик
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- сверка волны, подсветки и кольца на Android в витрине — вместе с #2

## PR 1: нажимаемый компонент показывает нажатие и наведение
**Объём:** выбор отклика темой, слои оформления, зависимость, спеки; ≈ 20 файлов

### Задача 1: Тема выбирает отклик по виду компонента
- Создать: `<main>/theme/ComponentRipple.kt` — настройки отклика
- Создать: `<main>/theme/FillColor.kt` — цвет заливки в теме
- Создать: `<main>/theme/DefaultRipple.kt` — отклик по умолчанию
- Изменить: `<main>/theme/ComponentTheme.kt:24` — функция `getRipple`
- Изменить: `<main>/appearance/ComponentAppearance.kt:56` — цвет заливки берётся из `theme`
- Изменить: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — порождаются командой
- Создать: `<commonTest>/theme/DefaultRippleSpec.kt`, `DefaultRippleSpecData.kt` — цвет по фону, наложению и теме

- [x] 1. Тест: цвет отклика на светлом, тёмном, полупрозрачном и пустом фоне, с наложением и без

  `<commonTest>/theme/DefaultRippleSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.theme

  import androidx.compose.ui.graphics.Color
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.core.appearance.Appearance
  import io.kotest.core.spec.style.BehaviorSpec

  class DefaultRippleSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "вид: ${case.arg2}, isDark: ${case.arg3}" },
          case(
              arg1 = "светлый фон в тёмной теме — чёрный",
              arg2 = makeFilledAppearance(hex = "#FFFFFF"),
              arg3 = true,
              arg4 = Color.Black,
          ),
          case(
              arg1 = "тёмный фон в светлой теме — белый",
              arg2 = makeFilledAppearance(hex = "#000080"),
              arg3 = false,
              arg4 = Color.White,
          ),
          case(
              arg1 = "непрозрачное наложение важнее фона",
              arg2 = makeOverlaidAppearance(hex = "#000080"),
              arg3 = false,
              arg4 = Color.White,
          ),
          case(
              arg1 = "полупрозрачное наложение смешивается с фоном",
              arg2 = makeOverlaidAppearance(hex = "#0000801A"),
              arg3 = true,
              arg4 = Color.Black,
          ),
          case(
              arg1 = "полупрозрачный фон в тёмной теме — белый",
              arg2 = makeFilledAppearance(hex = "#FFFFFF80"),
              arg3 = true,
              arg4 = Color.White,
          ),
          case(
              arg1 = "без фона в тёмной теме — белый",
              arg2 = Appearance.Plain(),
              arg3 = true,
              arg4 = Color.White,
          ),
          case(
              arg1 = "без фона в светлой теме — чёрный",
              arg2 = Appearance.Plain(),
              arg3 = false,
              arg4 = Color.Black,
          ),
      ) { name, appearance, isDark, color ->
          shouldReturnTest(makeDefaultRipple(color), options = TestOptions(name)) {
              SampleTheme(isDark = isDark).getRipple(appearance)
          }
      }
  })
  ```

  `<commonTest>/theme/DefaultRippleSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.theme

  import androidx.compose.ui.graphics.Color
  import io.github.nakulov.uidesign.core.appearance.Appearance
  import io.github.nakulov.uidesign.core.appearance.AppearanceFill
  import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
  import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
  import io.github.nakulov.uidesign.runtime.ColorValue

  fun makeDefaultRipple(color: Color): ComponentRipple {
      return ComponentRipple(color = color, pressAlpha = 0.1f, hoverAlpha = 0.08f)
  }

  fun makeFilledAppearance(hex: String): Appearance.Plain {
      return Appearance.Plain(background = makeSolidFill(hex))
  }

  /** Наложение на белом фоне. */
  fun makeOverlaidAppearance(hex: String): Appearance.Plain {
      return makeFilledAppearance(hex = "#FFFFFF").copy(overlay = makeSolidFill(hex))
  }

  private fun makeSolidFill(hex: String): AppearanceFill {
      val color = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex))
      return AppearanceFill.Solid(value = ColorRole.Custom(value = color))
  }
  ```
- [x] 2. Минимальный код: настройки отклика, отклик по умолчанию, функция темы

  `<main>/theme/ComponentRipple.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.theme

  import androidx.compose.ui.graphics.Color

  /**
   * Отклик компонента на нажатие и наведение: волна от точки касания и подсветка. Прозрачность части — от 0 до 1, `null`
   * её выключает.
   */
  public data class ComponentRipple(
      val color: Color,
      val pressAlpha: Float? = null,
      val hoverAlpha: Float? = null,
  )
  ```

  `<main>/theme/FillColor.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.theme

  import androidx.compose.ui.graphics.Color
  import io.github.nakulov.uidesign.core.appearance.AppearanceFill

  internal fun ComponentTheme.getColor(fill: AppearanceFill): Color {
      return when (fill) {
          is AppearanceFill.Solid -> getColor(fill.value)
      }
  }
  ```

  `<main>/theme/DefaultRipple.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.theme

  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.graphics.compositeOver
  import androidx.compose.ui.graphics.luminance
  import io.github.nakulov.uidesign.core.appearance.Appearance
  import io.github.nakulov.uidesign.core.appearance.AppearanceFill

  // Прозрачность слоёв состояния из Material 3.
  private const val PRESS_ALPHA = 0.1f
  private const val HOVER_ALPHA = 0.08f

  // На фоне такой яркости чёрный и белый одинаково контрастны по WCAG: ярче — заметнее чёрный, темнее — белый.
  private const val CONTRAST_LUMINANCE = 0.179f

  internal fun ComponentTheme.getDefaultRipple(appearance: Appearance.Plain): ComponentRipple {
      return ComponentRipple(
          color = if (hasDarkSurface(appearance)) Color.White else Color.Black,
          pressAlpha = PRESS_ALPHA,
          hoverAlpha = HOVER_ALPHA,
      )
  }

  // Сквозь полупрозрачный фон видно то, что под компонентом, а его цвет неизвестен: судим по теме.
  private fun ComponentTheme.hasDarkSurface(appearance: Appearance.Plain): Boolean {
      val surface = getSurfaceColor(appearance.overlay).compositeOver(getSurfaceColor(appearance.background))
      if (surface.alpha < 1f) return isDark
      return surface.luminance() < CONTRAST_LUMINANCE
  }

  private fun ComponentTheme.getSurfaceColor(fill: AppearanceFill?): Color {
      if (fill == null) return Color.Transparent
      return getColor(fill)
  }
  ```

  `<main>/theme/ComponentTheme.kt` — перед `getFontFamily`; добавить импорт `io.github.nakulov.uidesign.core.appearance.Appearance`:
  ```kotlin
      /**
       * Отклик нажимаемого компонента с видом [appearance]; `null` — без отклика. По умолчанию цвет контрастен фону
       * компонента. Чтобы поменять только часть, тема берёт стандартный отклик: `super.getRipple(appearance)`.
       */
      public fun getRipple(appearance: Appearance.Plain): ComponentRipple? = getDefaultRipple(appearance)
  ```

  `<main>/appearance/ComponentAppearance.kt` — удалить приватную `ComponentTheme.getColor(fill: AppearanceFill)` и импорт `AppearanceFill`: одноимённую функцию даёт уже существующий импорт `theme.getColor`.
- [x] 3. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`; в файлах `api/` появились `ComponentRipple` и `ComponentTheme.getRipple`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*DefaultRippleSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и файлы `api/` вместе

### Задача 2: Обводка рисуется отдельно от остального оформления
⚠️ Код задачи заменён в задаче 3а — здесь он как история.

Вид не меняется: задача освобождает место между наложением и обводкой.
- Изменить: `<main>/appearance/ComponentAppearance.kt:24` — две функции вместо одной
- Изменить: `<main>/ComponentRoot.kt:55` — вызов обеих
- Изменить: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — порождаются командой
- Изменить: `<desktopTest>/appearance/ComponentAppearanceSpec.kt:96` — прежние случаи на новых функциях

- [x] 1. Тест: прежние случаи на новых функциях — в `ComponentAppearanceSpec.kt` вместо `.withComponentAppearance(appearance, SampleTheme())`
  ```kotlin
                  .withComponentStroke(appearance, SampleTheme())
                  .withComponentSurface(appearance, SampleTheme())
  ```
- [x] 2. Минимальный код: в `ComponentAppearance.kt` вместо `withComponentAppearance`, `makeShape` и `withStroke`; импорт `AppearanceStroke` удалить, остальные функции файла не меняются
  ```kotlin
  // Слои снизу вверх: тень, фон, содержимое, наложение. Наложение обрезается по скруглению всегда, содержимое — только с
  // clip. Обводка отдельно, в withComponentStroke: между ней и наложением встаёт отклик на нажатие.
  internal fun Modifier.withComponentSurface(appearance: Appearance.Plain, theme: ComponentTheme): Modifier {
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
          .withOverlay(overlay, shape)
          .withClip(appearance.clip, shape)
  }

  internal fun Modifier.withComponentStroke(appearance: Appearance.Plain, theme: ComponentTheme): Modifier {
      val stroke = appearance.stroke ?: return this
      val width = stroke.width
          .value
      // border с нулевой толщиной рисует линию в один пиксель.
      if (width == 0) return this
      return border(
          width.dp,
          theme.getColor(stroke.color),
          makeShape(appearance.cornerRadius),
      )
  }

  // Радиус больше половины меньшей стороны Compose уменьшает сам, поэтому full даёт полукруги.
  internal fun makeShape(cornerRadius: CornerRadius?): Shape {
      val radius = cornerRadius?.value ?: 0
      return RoundedCornerShape(radius.dp)
  }
  ```

  `ComponentRoot.kt` — вместо импорта `withComponentAppearance` импорты `withComponentStroke` и `withComponentSurface`, коробка:
  ```kotlin
          val theme = localComponentTheme.current
          Box(
              modifier = Modifier.withComponentPress(press, interactionConsumer)
                  .withComponentStroke(appearance, theme)
                  .withComponentSurface(appearance, theme)
                  .withComponentPadding(component.padding),
              propagateMinConstraints = true,
          ) {
              contentAction()
          }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`; из файлов `api/` ушла `withComponentAppearance`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ComponentAppearanceSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и файлы `api/` вместе

### Задача 3: Коробка рисует волну и подсветку
⚠️ `AppearanceLayers`, `RippleLayer`, `ComponentRoot` и `AppearanceLayersSpec` заменены в задаче 3а — здесь они как история. Зависимость, `RippleIndication` и тестовые данные действуют.

- Изменить: `gradle/libs.versions.toml:22`, `uidesign-compose-core/build.gradle.kts:4` — зависимость
- Создать: `<main>/event/RippleIndication.kt` — перевод настроек темы в настройки библиотеки
- Создать: `<main>/event/RippleLayer.kt` — слой отклика, обрезанный по скруглению
- Создать: `<main>/AppearanceLayers.kt` — порядок слоёв
- Изменить: `<main>/ComponentRoot.kt:32` — источник взаимодействий, слои
- Изменить: `<main>/event/PressModifier.kt:19` — комментарий
- Изменить: `<desktopTest>/SampleScreen.kt:34` — тема экрана параметром
- Изменить: `<desktopTest>/ComponentRootSpecData.kt:61` — данные
- Создать: `<desktopTest>/AppearanceLayersSpec.kt` — волна, подсветка, слои

- [x] 1. Падающий тест: волна и подсветка по слоям, у выключенного и ненажимаемого, смена темы и выключение во время нажатия

  `<desktopTest>/SampleScreen.kt` — параметр после `interactionSource`, импорт `io.github.nakulov.uidesign.compose.core.theme.ComponentTheme`:
  ```kotlin
      theme: ComponentTheme = SampleTheme(),
  ```
  и `UiDesign(theme, renderers) {` вместо `UiDesign(SampleTheme(), renderers) {`.

  `<desktopTest>/ComponentRootSpecData.kt` — новые импорты:
  ```kotlin
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.IntOffset
  import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple
  import io.github.nakulov.uidesign.core.appearance.AppearanceStroke
  import io.github.nakulov.uidesign.foundation.borderwidth.BorderWidth
  ```
  перед `makePaddedCarrier`:
  ```kotlin
  /** С синим наложением и зелёной обводкой 4. */
  fun makeStrokedCarrier(events: Set<ContainerEvent>): Container {
      val stroke = AppearanceStroke(width = BorderWidth.L, color = makeColor(CONTENT_COLOR))
      val overlay = AppearanceFill.Solid(value = makeColor(BADGE_COLOR))
      return makeCarrier(events).copy(
          appearance = makeAppearance(CARRIER_COLOR).copy(overlay = overlay, stroke = stroke),
      )
  }
  ```
  вместо `makeAppearance`:
  ```kotlin
  fun makeAppearance(hex: String): Appearance.Plain {
      return Appearance.Plain(background = AppearanceFill.Solid(value = makeColor(hex)))
  }

  /** Непрозрачный: под волной и подсветкой не видно ничего. */
  fun makeRipple(color: Color): ComponentRipple {
      return ComponentRipple(color = color, pressAlpha = 1f, hoverAlpha = 1f)
  }

  /** Поверхность носителя, где нет ни содержимого, ни бейджа. */
  fun makeSurfacePoint(): IntOffset {
      return IntOffset(x = 70, y = 120)
  }
  ```
  перед `makeCarrierWith`:
  ```kotlin
  private fun makeColor(hex: String): ColorRole {
      return ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
  }
  ```

  `<desktopTest>/AppearanceLayersSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core

  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithTag
  import androidx.compose.ui.test.performMouseInput
  import androidx.compose.ui.test.performTouchInput
  import androidx.compose.ui.unit.IntOffset
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.ContainerEvent
  import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
  import io.github.nakulov.uidesign.compose.core.screen.getUiResult
  import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
  import io.github.nakulov.uidesign.core.component.ComponentRenderers
  import io.github.nakulov.uidesign.runtime.Payload
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.be
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.spyk

  @OptIn(ExperimentalTestApi::class)
  class AppearanceLayersSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val events = setOf(ContainerEvent.Click(payload = mockk<Payload>()))
      val pressable = makeCarrier(events)
      val yellowTheme = spyk(SampleTheme()) {
          every { getRipple(any()) } returns makeRipple(Color.Yellow)
      }
      // Темы сравниваются по значению: равную Compose за новую не посчитает.
      val cyanTheme = spyk(SampleTheme(isDark = true)) {
          every { getRipple(any()) } returns makeRipple(Color.Cyan)
      }

      withGivens(
          nameFn = { case -> "палец на носителе, точка: ${case.arg3}, носитель включён: ${case.arg4}" },
          case(
              arg1 = "волна над наложением",
              arg2 = makeStrokedCarrier(events),
              arg3 = makeSurfacePoint(),
              arg4 = true,
              arg5 = be(Color.Yellow),
          ),
          case(
              arg1 = "обводка над волной",
              arg2 = makeStrokedCarrier(events),
              arg3 = IntOffset(x = 41, y = 90),
              arg4 = true,
              arg5 = be(Color.Green),
          ),
          case(
              arg1 = "за скруглением волны нет",
              arg2 = makeRoundedCarrier().copy(events = events),
              arg3 = IntOffset(x = 137, y = 137),
              arg4 = true,
              arg5 = be(Color.White),
          ),
          case(
              arg1 = "тень волна не закрывает",
              arg2 = makeShadowCarrier().copy(events = events),
              arg3 = IntOffset(x = 90, y = 145),
              arg4 = true,
              arg5 = be(Color.Yellow).invert(),
          ),
          case(
              arg1 = "содержимое за границей носителя волна не закрывает",
              arg2 = makeShadowCarrier().copy(events = events),
              arg3 = IntOffset(x = 200, y = 80),
              arg4 = true,
              arg5 = be(Color.Green),
          ),
          case(
              arg1 = "бейдж волна не закрывает",
              arg2 = pressable,
              arg3 = IntOffset(x = 136, y = 44),
              arg4 = true,
              arg5 = be(Color.Blue),
          ),
          case(
              arg1 = "у выключенного волны нет",
              arg2 = pressable,
              arg3 = makeSurfacePoint(),
              arg4 = false,
              arg5 = be(Color.Red),
          ),
          case(
              arg1 = "у носителя без событий волны нет",
              arg2 = makeCarrier(events = null),
              arg3 = makeSurfacePoint(),
              arg4 = true,
              arg5 = be(Color.Red),
          ),
      ) { name, component, point, isCarrierEnabled, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              getUiResult({ SampleScreen(component, isCarrierEnabled, theme = yellowTheme) }) {
                  onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
                  getScreenPixel(SCREEN_TAG, point)
              }
          }
      }

      withGivens(
          nameFn = { case -> "палец на носителе, отклик темы: ${case.arg2}" },
          case(
              arg1 = "нажатие без наведения",
              arg2 = makeRipple(Color.Yellow).copy(hoverAlpha = null),
              arg3 = Color.Yellow,
          ),
          case(
              arg1 = "нажатие выключено",
              arg2 = makeRipple(Color.Yellow).copy(pressAlpha = null),
              arg3 = Color.Red,
          ),
          case(
              arg1 = "отклика нет",
              arg2 = null,
              arg3 = Color.Red,
          ),
      ) { name, ripple, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              every { yellowTheme.getRipple(any()) } returns ripple
              getUiResult({ SampleScreen(pressable, theme = yellowTheme) }) {
                  onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
                  getScreenPixel(SCREEN_TAG, makeSurfacePoint())
              }
          }
      }

      withGivens(
          nameFn = { case -> "мышь над носителем, отклик темы: ${case.arg2}" },
          case(
              arg1 = "подсветка без нажатия",
              arg2 = makeRipple(Color.Yellow).copy(pressAlpha = null),
              arg3 = Color.Yellow,
          ),
          case(
              arg1 = "подсветка выключена",
              arg2 = makeRipple(Color.Yellow).copy(hoverAlpha = null),
              arg3 = Color.Red,
          ),
      ) { name, ripple, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              every { yellowTheme.getRipple(any()) } returns ripple
              getUiResult({ SampleScreen(pressable, theme = yellowTheme) }) {
                  onNodeWithTag(SCREEN_TAG).performMouseInput { moveTo(makeCarrierPoint()) }
                  getScreenPixel(SCREEN_TAG, makeSurfacePoint())
              }
          }
      }

      shouldReturnTest(
          expected = Color.Cyan,
          options = TestOptions(name = "тема сменилась во время нажатия — волна осталась и сменила цвет"),
      ) {
          val theme = mutableStateOf(yellowTheme)
          getUiResult({ SampleScreen(pressable, theme = theme.value) }) {
              onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
              waitForIdle()
              theme.value = cyanTheme
              getScreenPixel(SCREEN_TAG, makeSurfacePoint())
          }
      }

      shouldReturnTest(expected = Color.Cyan, options = TestOptions(name = "вложенная тема — волна её цвета")) {
          getUiResult({
              UiDesign(yellowTheme, mockk<ComponentRenderers>()) { SampleScreen(pressable, theme = cyanTheme) }
          }) {
              onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
              getScreenPixel(SCREEN_TAG, makeSurfacePoint())
          }
      }

      shouldReturnTest(expected = Color.Yellow, options = TestOptions(name = "тема получает вид компонента")) {
          val redOnlyTheme = spyk(SampleTheme()) {
              every { getRipple(any()) } returns null
              every { getRipple(makeAppearance(hex = "#FF0000")) } returns makeRipple(Color.Yellow)
          }
          getUiResult({ SampleScreen(pressable, theme = redOnlyTheme) }) {
              onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
              getScreenPixel(SCREEN_TAG, makeSurfacePoint())
          }
      }

      shouldReturnTest(expected = Color.Red, options = TestOptions(name = "выключен во время нажатия — волны нет")) {
          val isEnabled = mutableStateOf(value = true)
          getUiResult({ SampleScreen(pressable, isEnabled.value, theme = yellowTheme) }) {
              onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
              waitForIdle()
              isEnabled.value = false
              getScreenPixel(SCREEN_TAG, makeSurfacePoint())
          }
      }
  })
  ```
- [x] 2. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceLayersSpec*'` — падает: «волна над наложением» — ожидался `Color(1.0, 1.0, 0.0, …)`, пришёл `Color(0.0, 0.0, 1.0, …)`: слоя отклика ещё нет
- [x] 3. Минимальный код: зависимость, перевод настроек, слои

  `gradle/libs.versions.toml` — после `compose-foundation`:
  ```toml
  compose-material3-ripple = { module = "org.jetbrains.compose.material3:material3-ripple", version.ref = "compose-multiplatform" }
  ```

  `uidesign-compose-core/build.gradle.kts` — после `plugins`:
  ```kotlin
  kotlin {
      sourceSets {
          commonMain.dependencies {
              // Только рипл, без material3: вид компонентов — из модели и темы приложения.
              implementation(libs.compose.material3.ripple)
          }
      }
  }
  ```

  `<main>/event/RippleIndication.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.event

  import androidx.compose.foundation.IndicationNodeFactory
  import androidx.compose.foundation.interaction.InteractionSource
  import androidx.compose.material3.ripple.RippleNodeConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.DragConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.FocusConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.HoverConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.PressConfiguration
  import androidx.compose.material3.ripple.createRippleModifierNode
  import androidx.compose.ui.node.DelegatableNode
  import androidx.compose.ui.unit.Dp
  import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple

  // Рипл приходит функцией: библиотека следит за состоянием, которое та читает, и меняет цвет, не обрывая волну.
  internal data class RippleIndication(
      private val rippleSupplier: () -> ComponentRipple,
  ) : IndicationNodeFactory {

      override fun create(interactionSource: InteractionSource): DelegatableNode {
          return createRippleModifierNode(interactionSource) { rippleSupplier().toConfiguration() }
      }
  }

  private fun ComponentRipple.toConfiguration(): RippleNodeConfiguration {
      return RippleNodeConfiguration(
          isBounded = true,
          radius = Dp.Unspecified,
          color = { color },
          pressConfiguration = pressAlpha?.let { alpha -> PressConfiguration.Opacity(alpha) } ?: PressConfiguration.None,
          focusConfiguration = FocusConfiguration.None,
          hoverConfiguration = hoverAlpha?.let { alpha -> HoverConfiguration.Opacity(alpha) } ?: HoverConfiguration.None,
          dragConfiguration = DragConfiguration.None,
      )
  }
  ```

  `<main>/event/RippleLayer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.event

  import androidx.compose.foundation.indication
  import androidx.compose.foundation.interaction.InteractionSource
  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.BoxScope
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.rememberUpdatedState
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.draw.clip
  import io.github.nakulov.uidesign.compose.core.appearance.makeShape
  import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple
  import io.github.nakulov.uidesign.core.appearance.Appearance

  // Отдельный слой, а не indication самого компонента: иначе обрезка по скруглению срезала бы и содержимое.
  @Composable
  internal fun BoxScope.RippleLayer(
      appearance: Appearance.Plain,
      interactionSource: InteractionSource,
      ripple: ComponentRipple,
  ) {
      val currentRipple by rememberUpdatedState(ripple)
      val indication = remember { RippleIndication(rippleSupplier = { currentRipple }) }
      Box(
          Modifier.matchParentSize()
              .clip(makeShape(appearance.cornerRadius))
              .indication(interactionSource, indication),
      )
  }
  ```

  `<main>/AppearanceLayers.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core

  import androidx.compose.foundation.interaction.InteractionSource
  import androidx.compose.foundation.layout.Box
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.uidesign.compose.core.appearance.withComponentStroke
  import io.github.nakulov.uidesign.compose.core.appearance.withComponentSurface
  import io.github.nakulov.uidesign.compose.core.event.RippleLayer
  import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
  import io.github.nakulov.uidesign.core.appearance.Appearance

  // Оформление компонента и отклик на interactionSource; без него отклика нет. Отклик — между наложением и обводкой,
  // поэтому обводка на внешней коробке, остальное оформление — на внутренней.
  @Composable
  internal fun AppearanceLayers(
      appearance: Appearance.Plain,
      interactionSource: InteractionSource?,
      modifier: Modifier,
      contentAction: @Composable () -> Unit,
  ) {
      val theme = localComponentTheme.current
      val ripple = theme.getRipple(appearance)
      Box(modifier.withComponentStroke(appearance, theme), propagateMinConstraints = true) {
          Box(Modifier.withComponentSurface(appearance, theme), propagateMinConstraints = true) { contentAction() }
          if (interactionSource != null && ripple != null) {
              RippleLayer(
                  appearance,
                  interactionSource,
                  ripple,
              )
          }
      }
  }
  ```

  `<main>/ComponentRoot.kt` — добавить импорты `androidx.compose.foundation.interaction.MutableInteractionSource` и `androidx.compose.runtime.remember`; удалить `withComponentStroke`, `withComponentSurface` и `localComponentTheme`; KDoc и функция:
  ```kotlin
  /**
   * Коробка компонента: размеры, отступы, оформление, нажатия, отклик на них и индикаторы базовой модели. Модуль
   * компонента рисует только [contentAction]. [appearance] — вид в текущем состоянии, его выбирает `getPlain`; без [press]
   * компонент не нажимается.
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
      val interactionSource = press?.interactionSource ?: remember { MutableInteractionSource() }
      val observedPress = press?.copy(interactionSource = interactionSource)
      val currentPress by rememberUpdatedState(observedPress)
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
          modifier = modifier.withTestTag(component.testId)
              .withComponentSize(component.layout),
      ) {
          AppearanceLayers(
              appearance,
              // Выключенный компонент касание ловит, но не откликается.
              interactionSource.takeIf { press.isPressable && press?.isEnabled == true },
              modifier = Modifier.withComponentPress(observedPress, interactionConsumer),
          ) {
              Box(Modifier.withComponentPadding(component.padding), propagateMinConstraints = true) { contentAction() }
          }
      }
  }
  ```

  `<main>/event/PressModifier.kt:19` — комментарий вместо «Вид нажатия задаёт appearance модели, своей ряби нет.»:
  ```kotlin
          // Отклик рисует AppearanceLayers: отсюда он лёг бы поверх обводки.
  ```
- [x] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*AppearanceLayersSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`; публичный API задача не меняет
- [x] 6. Коммит — тест и код вместе

### Задача 3а: Волна рисуется на одном узле коробки
➕ Решение пользователя, 2026-12-28, по просмотру PR #25: без лишних узлов, встроенный отклик `combinedClickable`.
- Удалить: `<main>/AppearanceLayers.kt`, `<main>/event/RippleLayer.kt`
- Создать: `<main>/event/RememberRippleIndication.kt` — один экземпляр отклика на компонент
- Изменить: `<main>/appearance/ComponentAppearance.kt` — снова одна `withComponentAppearance`, с `pressModifier`
- Изменить: `<main>/event/PressModifier.kt` — параметр `indication`
- Изменить: `<main>/ComponentRoot.kt` — один `Box`
- Изменить: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — порождаются командой
- Перенести: `<desktopTest>/AppearanceLayersSpec.kt` → `<desktopTest>/event/RippleIndicationSpec.kt`
- Изменить: `<desktopTest>/appearance/ComponentAppearanceSpec.kt` — снова `withComponentAppearance`

- [x] 1. Тест: в `RippleIndicationSpec` содержимое нажимаемого за границей обрезано, тень не обрезана; остальные случаи прежние
- [x] 2. Код — порядок в `withComponentAppearance`, полностью — в файлах ветки:
  ```kotlin
      return withStroke(
          appearance.stroke,
          shape,
          theme,
      )
          .withShadow(
              appearance.shadow,
              shape,
              theme,
          )
          .background(background ?: Color.Transparent, shape)
          .withClip(appearance.clip || pressModifier != null, shape)
          .then(pressModifier ?: Modifier)
          .withOverlay(overlay, shape)
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`; у `withComponentPress` появился параметр `indication`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и файлы `api/` вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] Нажимаемый компонент показывает нажатие и наведение — случаи `RippleIndicationSpec` зелёные
- [x] Крайние случаи: выключенный, без событий, `null` от темы, смена темы и выключение во время нажатия

## PR 2: индикатор без своих событий ведёт себя как часть компонента
**Объём:** передача касания и наведения, раскладка индикатора, спека; ≈ 5 файлов

### Задача 4: Точка касания и наведение доходят до компонента через индикатор
- Изменить: `<main>/event/ForwardedPress.kt:12` — точка в координатах компонента, наведение
- Изменить: `<main>/indicator/IndicatorLayout.kt:16` — место индикатора в носителе
- Изменить: `<main>/ComponentRoot.kt:40` — новые параметры
- Создать: `<desktopTest>/screen/PressPosition.kt` — место нажатия для сравнения
- Создать: `<desktopTest>/event/ForwardedPressSpec.kt` — касание и наведение через бейдж

- [ ] 1. Падающий тест: место нажатия через бейдж и подсветка под мышью над бейджем

  `<desktopTest>/screen/PressPosition.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.screen

  import androidx.compose.foundation.interaction.MutableInteractionSource
  import androidx.compose.foundation.interaction.PressInteraction
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.onNodeWithTag
  import androidx.compose.ui.test.performTouchInput
  import kotlinx.coroutines.flow.filterIsInstance

  /**
   * Нажимает в точку элемента с меткой [tag] и возвращает место нажатия, которое получил компонент: из него идёт волна.
   *
   * Исключение KT-TEST-6: место нажатия приходит потоком, без переменной его из `setContent` не достать.
   */
  @OptIn(ExperimentalTestApi::class)
  fun getPressPosition(
      tag: String,
      point: Offset,
      screenConsumer: @Composable (MutableInteractionSource) -> Unit,
  ): Offset {
      val source = MutableInteractionSource()
      val positions = mutableListOf<Offset>()
      return getUiResult({
          LaunchedEffect(source) {
              source.interactions
                  .filterIsInstance<PressInteraction.Press>()
                  .collect { press -> positions += press.pressPosition }
          }
          screenConsumer(source)
      }) {
          onNodeWithTag(tag).performTouchInput { click(point) }
          waitForIdle()
          positions.single()
      }
  }
  ```

  `<desktopTest>/event/ForwardedPressSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.event

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithTag
  import androidx.compose.ui.test.performMouseInput
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.ContainerEvent
  import io.github.nakulov.uidesign.compose.core.SCREEN_TAG
  import io.github.nakulov.uidesign.compose.core.SampleScreen
  import io.github.nakulov.uidesign.compose.core.makeActiveBadgeCarrier
  import io.github.nakulov.uidesign.compose.core.makeBadgePoint
  import io.github.nakulov.uidesign.compose.core.makeCarrier
  import io.github.nakulov.uidesign.compose.core.makeCarrierPoint
  import io.github.nakulov.uidesign.compose.core.makeOuterBadgePoint
  import io.github.nakulov.uidesign.compose.core.makeRipple
  import io.github.nakulov.uidesign.compose.core.makeSurfacePoint
  import io.github.nakulov.uidesign.compose.core.screen.getPressPosition
  import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
  import io.github.nakulov.uidesign.compose.core.screen.getUiResult
  import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
  import io.github.nakulov.uidesign.runtime.Payload
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.spyk

  @OptIn(ExperimentalTestApi::class)
  class ForwardedPressSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val events = setOf(ContainerEvent.Click(payload = mockk<Payload>()))
      val pressable = makeCarrier(events)
      val yellowTheme = spyk(SampleTheme()) {
          every { getRipple(any()) } returns makeRipple(Color.Yellow)
      }

      withGivens(
          nameFn = { case -> "место нажатия в носителе, палец: ${case.arg2}" },
          case(
              arg1 = "на носителе",
              arg2 = makeCarrierPoint(),
              arg3 = Offset(x = 50f, y = 50f),
          ),
          case(
              arg1 = "на бейдже",
              arg2 = makeBadgePoint(),
              arg3 = Offset(x = 96f, y = 4f),
          ),
          case(
              arg1 = "на бейдже за границей носителя",
              arg2 = makeOuterBadgePoint(),
              arg3 = Offset(x = 106f, y = -6f),
          ),
      ) { name, point, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              getPressPosition(SCREEN_TAG, point) { source -> SampleScreen(pressable, interactionSource = source) }
          }
      }

      withGivens(
          nameFn = { case -> "мышь над бейджем: ${case.arg1}" },
          case(
              arg1 = "бейдж без событий — носитель подсвечен",
              arg2 = pressable,
              arg3 = true,
              arg4 = Color.Yellow,
          ),
          case(
              arg1 = "бейдж со своими событиями — носитель не подсвечен",
              arg2 = makeActiveBadgeCarrier(events, badgeEvents = events),
              arg3 = true,
              arg4 = Color.Red,
          ),
          case(
              arg1 = "носитель выключен — не подсвечен",
              arg2 = pressable,
              arg3 = false,
              arg4 = Color.Red,
          ),
      ) { name, component, isCarrierEnabled, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              getUiResult({ SampleScreen(component, isCarrierEnabled, theme = yellowTheme) }) {
                  onNodeWithTag(SCREEN_TAG).performMouseInput { moveTo(makeBadgePoint()) }
                  getScreenPixel(SCREEN_TAG, makeSurfacePoint())
              }
          }
      }
  })
  ```
- [ ] 2. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ForwardedPressSpec*'` — падают три случая: `expected:<Offset(96.0, 4.0)> but was:<Offset(6.0, 14.0)>`, `expected:<Offset(106.0, -6.0)> but was:<Offset(16.0, 4.0)>` и «носитель подсвечен» — вместо жёлтого красный
- [ ] 3. Минимальный код: место индикатора и наведение

  `<main>/event/ForwardedPress.kt` — импорты `androidx.compose.foundation.hoverable` и `androidx.compose.foundation.interaction.MutableInteractionSource`; вместо `withForwardedPress` и комментария над ней, `emitPress` и `send` не меняются:
  ```kotlin
  // Передаёт компоненту касания и наведение мыши его части, нарисованной отдельно, например индикатора без своих событий.
  // Для чтения с экрана и клавиатуры это не вторая кнопка: их обслуживает withComponentPress. Значения приходят через
  // функции: новая лямбда при перерисовке не должна прерывать начатое нажатие. offsetSupplier — место части в компоненте:
  // волна идёт из точки в координатах компонента. hoverSource — только у включённого компонента.
  internal fun Modifier.withForwardedPress(
      pressSupplier: () -> ComponentPress<*>?,
      consumerSupplier: () -> (Interaction) -> Unit,
      offsetSupplier: () -> Offset,
      hoverSource: MutableInteractionSource?,
      isPressable: Boolean,
      hasLongPress: Boolean,
  ): Modifier {
      if (!isPressable) return this
      val longPressConsumer = { _: Offset ->
          pressSupplier().send(consumerSupplier()) { event -> event is Event.LongPress }
      }
      return withForwardedHover(hoverSource)
          .pointerInput(hasLongPress) {
              detectTapGestures(
                  onPress = { position -> emitPress(pressSupplier(), position + offsetSupplier()) },
                  // Без LongPress долгое касание — обычный Click, как у самого компонента.
                  onLongPress = longPressConsumer.takeIf { hasLongPress },
                  onTap = {
                      pressSupplier().send(consumerSupplier()) { event -> event is Event.Click }
                  },
              )
          }
  }

  private fun Modifier.withForwardedHover(source: MutableInteractionSource?): Modifier {
      if (source == null) return this
      return hoverable(source)
  }
  ```

  `<main>/indicator/IndicatorLayout.kt` — импорты `androidx.compose.ui.geometry.Offset`, `androidx.compose.ui.layout.onPlaced`, `androidx.compose.ui.layout.positionInParent`; файл после импортов:
  ```kotlin
  // Носитель с индикаторами у углов. Размер — только носителя. Модификатор из touchModifierFunction получают индикаторы
  // без своих событий; её параметр — место индикатора в носителе.
  @Composable
  internal fun IndicatorLayout(
      indicators: List<ComponentIndicator>,
      cornerRadius: CornerRadius?,
      touchModifierFunction: (offsetSupplier: () -> Offset) -> Modifier,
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
                          touchModifierFunction,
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
      touchModifierFunction: (offsetSupplier: () -> Offset) -> Modifier,
      interactionConsumer: (Interaction) -> Unit,
  ) {
      var offset by remember { mutableStateOf(Offset.Zero) }
      val content = indicator.content
      val modifier = if (content.events == null) touchModifierFunction { offset } else Modifier
      val placement = Modifier.onPlaced { coordinates -> offset = coordinates.positionInParent() }
      Box(placement.withIndicatorGap(indicator)) {
          Box(modifier) { RenderChild(content, interactionConsumer = interactionConsumer) }
      }
  }
  ```

  `<main>/ComponentRoot.kt` — после `observedPress`:
  ```kotlin
      // Выключенный компонент касание ловит, но не откликается.
      val isResponsive = press.isPressable && press?.isEnabled == true
  ```
  вместо аргумента `touchModifier`:
  ```kotlin
          touchModifierFunction = { offsetSupplier ->
              Modifier.withForwardedPress(
                  pressSupplier = { currentPress },
                  consumerSupplier = { currentConsumer },
                  offsetSupplier = offsetSupplier,
                  hoverSource = interactionSource.takeIf { isResponsive },
                  isPressable = press.isPressable,
                  hasLongPress = press.hasLongPress,
              )
          },
  ```
  и вместо строки `val ripple` с комментарием над ней:
  ```kotlin
          val ripple = if (isResponsive) theme.getRipple(appearance) else null
  ```
- [ ] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ForwardedPressSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`; публичный API задача не меняет
- [ ] 6. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] Индикатор без своих событий ведёт себя как часть компонента — случаи `ForwardedPressSpec` зелёные
- [ ] Крайние случаи: бейдж за границей носителя, бейдж со своими событиями, выключенный носитель

## PR 3: с клавиатуры видно, где фокус
**Объём:** настройки и рисование кольца, спеки, правила проекта; ≈ 12 файлов

### Задача 5: Кольцо фокуса
- Создать: `<main>/theme/ComponentFocusRing.kt` — настройки кольца
- Изменить: `<main>/theme/ComponentRipple.kt` — поле `focusRing`
- Изменить: `<main>/theme/DefaultRipple.kt` — кольцо по умолчанию
- Создать: `<main>/event/FocusConfiguration.kt` — кольцо в настройках библиотеки
- Изменить: `<main>/event/RippleIndication.kt` — вид и режим ввода для кольца
- Изменить: `<main>/event/RememberRippleIndication.kt`, `<main>/ComponentRoot.kt` — передают вид
- Изменить: `<main>/appearance/ComponentAppearance.kt` — `makeShape` становится `internal`
- Изменить: `uidesign-compose-core/api/android/uidesign-compose-core.api`, `uidesign-compose-core/api/desktop/uidesign-compose-core.api` — порождаются командой
- Изменить: `<commonTest>/theme/DefaultRippleSpec.kt`, `DefaultRippleSpecData.kt` — кольцо по умолчанию
- Изменить: `<desktopTest>/ComponentRootSpecData.kt` — отклик с одним кольцом
- Создать: `<desktopTest>/event/FocusConfigurationSpec.kt` — кольцо с клавиатуры и после мыши

- [ ] 1. Тест: кольцо после Tab, по обводке и скруглению; после мыши и у выключенного кольца нет; цвета по умолчанию

  `<commonTest>/theme/DefaultRippleSpecData.kt` — импорт `androidx.compose.ui.unit.dp`, вместо `makeDefaultRipple`:
  ```kotlin
  fun makeDefaultRipple(color: Color, oppositeColor: Color): ComponentRipple {
      return ComponentRipple(
          color = color,
          pressAlpha = 0.1f,
          hoverAlpha = 0.08f,
          focusRing = ComponentFocusRing(
              outerColor = color,
              innerColor = oppositeColor,
              outerWidth = 2.dp,
              innerWidth = 2.dp,
          ),
      )
  }
  ```

  `<commonTest>/theme/DefaultRippleSpec.kt` — первыми строками спеки:
  ```kotlin
      val blackRipple = makeDefaultRipple(color = Color.Black, oppositeColor = Color.White)
      val whiteRipple = makeDefaultRipple(color = Color.White, oppositeColor = Color.Black)
  ```
  в случаях `arg4 = Color.Black` → `arg4 = blackRipple`, `arg4 = Color.White` → `arg4 = whiteRipple`; тело:
  ```kotlin
      ) { name, appearance, isDark, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              SampleTheme(isDark = isDark).getRipple(appearance)
          }
      }
  ```

  `<desktopTest>/ComponentRootSpecData.kt` — импорты `androidx.compose.ui.unit.dp` и `io.github.nakulov.uidesign.compose.core.theme.ComponentFocusRing`, после `makeRipple`:
  ```kotlin
  /** Только кольцо: снаружи чёрная линия 4, внутри белая 4. */
  fun makeRingRipple(): ComponentRipple {
      val ring = ComponentFocusRing(
          outerColor = Color.Black,
          innerColor = Color.White,
          outerWidth = 4.dp,
          innerWidth = 4.dp,
      )
      return ComponentRipple(color = Color.Yellow, focusRing = ring)
  }
  ```

  `<desktopTest>/event/FocusConfigurationSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.event

  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.input.key.Key
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.onNodeWithTag
  import androidx.compose.ui.test.onRoot
  import androidx.compose.ui.test.performKeyInput
  import androidx.compose.ui.test.performMouseInput
  import androidx.compose.ui.test.pressKey
  import androidx.compose.ui.unit.IntOffset
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.ContainerEvent
  import io.github.nakulov.uidesign.compose.core.SCREEN_TAG
  import io.github.nakulov.uidesign.compose.core.SampleScreen
  import io.github.nakulov.uidesign.compose.core.makeCarrier
  import io.github.nakulov.uidesign.compose.core.makeCarrierPoint
  import io.github.nakulov.uidesign.compose.core.makeRingRipple
  import io.github.nakulov.uidesign.compose.core.makeRoundedCarrier
  import io.github.nakulov.uidesign.compose.core.makeStrokedCarrier
  import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
  import io.github.nakulov.uidesign.compose.core.screen.getUiResult
  import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
  import io.github.nakulov.uidesign.runtime.Payload
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.spyk

  @OptIn(ExperimentalTestApi::class)
  class FocusConfigurationSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val events = setOf(ContainerEvent.Click(payload = mockk<Payload>()))
      val pressable = makeCarrier(events)
      val ringTheme = spyk(SampleTheme()) {
          every { getRipple(any()) } returns makeRingRipple()
      }

      withGivens(
          nameFn = { case -> "фокус клавишей Tab, точка: ${case.arg3}, носитель включён: ${case.arg4}" },
          case(
              arg1 = "внешняя линия кольца",
              arg2 = pressable,
              arg3 = IntOffset(x = 41, y = 90),
              arg4 = true,
              arg5 = Color.Black,
          ),
          case(
              arg1 = "внутренняя линия кольца",
              arg2 = pressable,
              arg3 = IntOffset(x = 45, y = 90),
              arg4 = true,
              arg5 = Color.White,
          ),
          case(
              arg1 = "внутри кольца — фон носителя",
              arg2 = pressable,
              arg3 = IntOffset(x = 49, y = 90),
              arg4 = true,
              arg5 = Color.Red,
          ),
          case(
              arg1 = "обводка кольцом не закрыта",
              arg2 = makeStrokedCarrier(events),
              arg3 = IntOffset(x = 42, y = 90),
              arg4 = true,
              arg5 = Color.Green,
          ),
          case(
              arg1 = "кольцо — сразу за обводкой",
              arg2 = makeStrokedCarrier(events),
              arg3 = IntOffset(x = 46, y = 90),
              arg4 = true,
              arg5 = Color.Black,
          ),
          case(
              arg1 = "кольцо идёт по скруглению",
              arg2 = makeRoundedCarrier().copy(events = events),
              arg3 = IntOffset(x = 124, y = 124),
              arg4 = true,
              arg5 = Color.Black,
          ),
          case(
              arg1 = "у выключенного кольца нет",
              arg2 = pressable,
              arg3 = IntOffset(x = 41, y = 90),
              arg4 = false,
              arg5 = Color.Red,
          ),
      ) { name, component, point, isCarrierEnabled, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              getUiResult({ SampleScreen(component, isCarrierEnabled, theme = ringTheme) }) {
                  onRoot().performKeyInput { pressKey(Key.Tab) }
                  getScreenPixel(SCREEN_TAG, point)
              }
          }
      }

      shouldReturnTest(expected = Color.Red, options = TestOptions(name = "фокус от нажатия мышью — кольца нет")) {
          getUiResult({ SampleScreen(pressable, theme = ringTheme) }) {
              onNodeWithTag(SCREEN_TAG).performMouseInput { click(makeCarrierPoint()) }
              getScreenPixel(SCREEN_TAG, IntOffset(x = 41, y = 90))
          }
      }

      shouldReturnTest(expected = Color.Red, options = TestOptions(name = "нажатие мышью прячет кольцо")) {
          getUiResult({ SampleScreen(pressable, theme = ringTheme) }) {
              onRoot().performKeyInput { pressKey(Key.Tab) }
              onNodeWithTag(SCREEN_TAG).performMouseInput { click(makeCarrierPoint()) }
              getScreenPixel(SCREEN_TAG, IntOffset(x = 41, y = 90))
          }
      }
  })
  ```
- [ ] 2. Минимальный код: настройки кольца и его рисование

  `<main>/theme/ComponentFocusRing.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.theme

  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.Dp

  /**
   * Кольцо фокуса из двух линий: внешняя идёт сразу за обводкой компонента, внутренняя — вплотную к внешней. Видно
   * только при работе с клавиатуры.
   */
  public data class ComponentFocusRing(
      val outerColor: Color,
      val innerColor: Color,
      val outerWidth: Dp,
      val innerWidth: Dp,
  )
  ```

  `<main>/theme/ComponentRipple.kt` — KDoc и класс:
  ```kotlin
  /**
   * Отклик компонента: волна от точки касания, подсветка при наведении и кольцо фокуса. Прозрачность — от 0 до 1. Часть
   * со значением `null` выключена.
   */
  public data class ComponentRipple(
      val color: Color,
      val pressAlpha: Float? = null,
      val hoverAlpha: Float? = null,
      val focusRing: ComponentFocusRing? = null,
  )
  ```

  `<main>/theme/DefaultRipple.kt` — импорт `androidx.compose.ui.unit.dp`, вместо `getDefaultRipple`:
  ```kotlin
  internal fun ComponentTheme.getDefaultRipple(appearance: Appearance.Plain): ComponentRipple {
      val isDarkSurface = hasDarkSurface(appearance)
      val color = if (isDarkSurface) Color.White else Color.Black
      val oppositeColor = if (isDarkSurface) Color.Black else Color.White
      return ComponentRipple(
          color = color,
          pressAlpha = PRESS_ALPHA,
          hoverAlpha = HOVER_ALPHA,
          // Две линии разного цвета: какая-то из них видна на любом фоне, даже на картинке.
          focusRing = ComponentFocusRing(
              outerColor = color,
              innerColor = oppositeColor,
              outerWidth = 2.dp,
              innerWidth = 2.dp,
          ),
      )
  }
  ```

  `<main>/appearance/ComponentAppearance.kt` — `internal fun makeShape` вместо `private fun makeShape`.

  `<main>/event/FocusConfiguration.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.event

  import androidx.compose.animation.core.tween
  import androidx.compose.material3.ripple.RippleNodeConfiguration.FocusConfiguration
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.graphics.ColorProducer
  import androidx.compose.ui.input.InputMode
  import androidx.compose.ui.input.InputModeManager
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.compose.core.appearance.makeShape
  import io.github.nakulov.uidesign.compose.core.theme.ComponentFocusRing
  import io.github.nakulov.uidesign.core.appearance.Appearance

  private const val RING_MILLIS = 150

  // Кольцо идёт по скруглению компонента сразу за его обводкой.
  internal fun makeFocusConfiguration(
      ring: ComponentFocusRing?,
      appearance: Appearance.Plain,
      inputModeManager: InputModeManager,
  ): FocusConfiguration {
      if (ring == null) return FocusConfiguration.None
      val stroke = appearance.stroke
          ?.width
      val strokeWidth = stroke?.value ?: 0
      return FocusConfiguration.InsetRing(
          shape = makeShape(appearance.cornerRadius),
          outerStrokeInset = strokeWidth.dp,
          outerStrokeWidth = ring.outerWidth,
          outerStrokeColor = inputModeManager.makeKeyboardColor(ring.outerColor),
          innerStrokeInset = strokeWidth.dp + ring.outerWidth,
          innerStrokeWidth = ring.innerWidth,
          innerStrokeColor = inputModeManager.makeKeyboardColor(ring.innerColor),
          focusingAnimationSpec = tween(RING_MILLIS),
          unfocusingAnimationSpec = tween(RING_MILLIS),
      )
  }

  // Фокус компонент получает и от нажатия мышью. Прячет кольцо цвет, а не FocusConfiguration.None: вид кольца библиотека
  // выбирает в момент фокуса и смену режима ввода могла бы ещё не увидеть.
  private fun InputModeManager.makeKeyboardColor(color: Color): ColorProducer = ColorProducer {
      if (inputMode == InputMode.Keyboard) color else Color.Transparent
  }
  ```

  `<main>/event/RippleIndication.kt` — файл целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.event

  import androidx.compose.foundation.IndicationNodeFactory
  import androidx.compose.foundation.interaction.InteractionSource
  import androidx.compose.material3.ripple.RippleNodeConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.DragConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.FocusConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.HoverConfiguration
  import androidx.compose.material3.ripple.RippleNodeConfiguration.PressConfiguration
  import androidx.compose.material3.ripple.createRippleModifierNode
  import androidx.compose.ui.input.InputModeManager
  import androidx.compose.ui.node.DelegatableNode
  import androidx.compose.ui.unit.Dp
  import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple
  import io.github.nakulov.uidesign.core.appearance.Appearance

  // Рипл и вид приходят функциями: библиотека следит за состоянием, которое те читают, и меняет цвет, не обрывая волну.
  internal data class RippleIndication(
      private val rippleSupplier: () -> ComponentRipple,
      private val appearanceSupplier: () -> Appearance.Plain,
      private val inputModeManager: InputModeManager,
  ) : IndicationNodeFactory {

      override fun create(interactionSource: InteractionSource): DelegatableNode {
          return createRippleModifierNode(interactionSource) {
              val ripple = rippleSupplier()
              val focusConfiguration = makeFocusConfiguration(
                  ripple.focusRing,
                  appearanceSupplier(),
                  inputModeManager,
              )
              ripple.toConfiguration(focusConfiguration)
          }
      }
  }

  private fun ComponentRipple.toConfiguration(focusConfiguration: FocusConfiguration): RippleNodeConfiguration {
      return RippleNodeConfiguration(
          isBounded = true,
          radius = Dp.Unspecified,
          color = { color },
          pressConfiguration = pressAlpha?.let { alpha -> PressConfiguration.Opacity(alpha) } ?: PressConfiguration.None,
          focusConfiguration = focusConfiguration,
          hoverConfiguration = hoverAlpha?.let { alpha -> HoverConfiguration.Opacity(alpha) } ?: HoverConfiguration.None,
          dragConfiguration = DragConfiguration.None,
      )
  }
  ```

  `<main>/event/RememberRippleIndication.kt` — импорты `androidx.compose.ui.platform.LocalInputModeManager` и `io.github.nakulov.uidesign.core.appearance.Appearance`; файл после импортов:
  ```kotlin
  // Экземпляр не меняется вместе с темой и видом: с новым Compose пересоздал бы узел отклика и оборвал волну.
  @Composable
  internal fun rememberRippleIndication(ripple: ComponentRipple, appearance: Appearance.Plain): RippleIndication {
      val currentRipple by rememberUpdatedState(ripple)
      val currentAppearance by rememberUpdatedState(appearance)
      val inputModeManager = LocalInputModeManager.current
      return remember(inputModeManager) {
          RippleIndication(
              rippleSupplier = { currentRipple },
              appearanceSupplier = { currentAppearance },
              inputModeManager = inputModeManager,
          )
      }
  }
  ```

  `<main>/ComponentRoot.kt` — аргумент `indication`:
  ```kotlin
              indication = ripple?.let { value -> rememberRippleIndication(value, appearance) },
  ```
- [ ] 3. Запустить `./gradlew :uidesign-compose-core:updateKotlinAbi` — `BUILD SUCCESSFUL`; в файлах `api/` появились `ComponentFocusRing` и `ComponentRipple.getFocusRing`
- [ ] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*Ripple*' --tests '*FocusConfigurationSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест, код и файлы `api/` вместе

### Задача 6: Правила проекта говорят, кто рисует отклик
- Изменить: `docs/project/components.md:26` — раздел «Как собрать компонент»

Тест: не применим — текст без логики; проверки языка — тоже.
- [ ] 1. Первое предложение раздела «Как собрать компонент» — вместо «Коробку — размеры, отступы, оформление, нажатия, индикаторы — рисует `ComponentRoot` из `uidesign-compose-core`.»:
  ```markdown
  Коробку — размеры, отступы, оформление, нажатия, отклик на них, индикаторы — рисует `ComponentRoot` из `uidesign-compose-core`.
  ```
- [ ] 2. Пункт списка после примера, перед «Код, нужный одному компоненту, остаётся в его модуле.»:
  ```markdown
  - Волну, подсветку под мышью и кольцо фокуса модуль не рисует: это делает `ComponentRoot`, а вид задаёт `getRipple` темы. Содержимое нажимаемого компонента обрезается по скруглению и без `clip`.
  ```
- [ ] 3. Коммит

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] С клавиатуры видно, где фокус — случаи `FocusConfigurationSpec` зелёные
- [ ] Крайние случаи: обводка, скругление, выключенный, нажатие мышью после Tab
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- Нет.

## После завершения
- Ручная проверка на Android в витрине (#2): нажать на компонент — волна идёт от пальца, видна и на светлом, и на тёмном фоне; навести мышь — лёгкая подсветка; перейти клавишей Tab с внешней клавиатуры — двойное кольцо по скруглению; коснуться пальцем — кольца нет.
