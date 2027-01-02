# Радиус углов тени меняется вместе со spread, фокус с клавиатуры виден у кнопки

**Цель:** углы тени растут и уменьшаются вместе со `spread`, как в Figma, а `Control` и `Selectable` с `pressed.overlay` затемнены, пока на них фокус с клавиатуры.
**Архитектура:** тень увеличивает внутренняя форма `SpreadShape`, Compose получает `spread = 0` и рисует готовый контур со сдвигом −`spread`. Фокус рисует `makePressFeedback` ровным слоем под волной. Публичные сигнатуры прежние.
**Стек:** Kotlin Multiplatform (Android, десктоп), Compose Multiplatform 1.13.0, Kotest + KotestKit, MockK.

---

## Ограничения
- Не трогать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressRippleNode.kt` — фокус рисует отдельный слой, `focusedAlpha = 0f` остаётся (журнал груминга)
- Не менять: публичные сигнатуры `makeShadow` и `makeAppearance`, зависимости модуля (журнал груминга)
- Не входит: область нажатия при выключенном `clip` — #60; скругление отдельных углов и `full` — #65
- Отступление: `KT-NAME-3` — в `XExt.kt` и `XModifierExt.kt` может быть несколько функций: модели лежат в другой библиотеке — согласовано: `docs/project/deviations.md`
- Отступление: `KT-NAME-12` — спеки, которым не нужен экран, лежат в `commonTest`: так они идут и на Android JVM — согласовано: `docs/project/deviations.md`
- Отступление: `KT-TEST-7` — функции `@Composable` не входят в подсчёт покрытия, тестов на них нет — согласовано: `docs/project/deviations.md`

## Обзор
- Что реализуется: увеличенный контур тени со своими радиусами; слой фокуса у нажимаемых компонентов.
- Какую проблему решает, что даёт: у карточки с радиусом 20 и `spread = 30` радиус углов тени 20, а в Figma — 50; кнопка в фокусе по Tab выглядит как обычная, и непонятно, что нажмёт Enter.
- Как встраивается: `makeComponent` → `makeAppearance` → `makeShadow` и `makePressFeedback`; компоненты не меняются.
- Критерии цели:
  - радиус 20 при `spread` 30 — 50, при −10 — 10; прямой угол остаётся прямым; круг остаётся кругом
  - размер тени — размер компонента + 2 × `spread`, вырез по форме компонента прежний
  - произвольная `Shape` по-прежнему учитывает `spread`
  - `Control` и `Selectable` с `pressed.overlay` в фокусе затемнены его цветом по форме из `pressed`; недоступный компонент — нет
  - `./gradlew :uidesign-compose-core:check` проходит, порог покрытия 100

## Контекст
Корень путей ниже — `uidesign-compose-core/src/<source set>/kotlin/io/github/nakulov/uidesign/compose/core/`.
- Задействованные файлы:
  - `commonMain/…/elevation/ElevationModifierExt.kt:24` — `makeShadow`
  - `commonMain/…/elevation/ElevationStyleExt.kt:14` — `toShadow`, `isVisible`
  - `commonMain/…/appearance/PressFeedbackModifierExt.kt:14` — `makePressFeedback`, единственный вызов — `AppearanceModifierExt.kt:48`
  - `commonMain/…/appearance/AppearanceFillModifierExt.kt:27` — готовый `makeOverlay(fill, shape)`, им рисуется слой фокуса
- Паттерны: расширения — в `XExt.kt` и `XModifierExt.kt` (`LAYOUT-2`); внутренний тип — в пакете своей сущности (`LAYOUT-1`); спека со случаями — `withGivens` + `shouldReturnTest`, как `ElevationStyleExtSpec.kt`.
- Зависимости: новых нет.
- Код всех задач собран на временной копии: `:uidesign-compose-core:check` прошёл, тень со `spread` 30 проверена картинкой на десктопе (одинаковые углы, разные углы, треугольник).
- Фильтр `--tests` не сужает прогон Kotest: выполняются все спеки модуля, ≈ 6 секунд. Упала чужая спека — разобраться до кода.

## Структура файлов
Форма увеличенной тени:
- Создать: `commonMain/…/elevation/RoundRectExt.kt` — радиусы и размер скруглённого прямоугольника со `spread`; вход: `RoundRect.toSpread(spread: Float): RoundRect`, в px
- Создать: `commonTest/…/elevation/RoundRectExtSpec.kt`, `RoundRectExtSpecData.kt` — рост, уменьшение, ноль, круг, разные углы
- Создать: `commonMain/…/elevation/PathExt.kt` — растягивание произвольного контура; вход: `Path.toStretched(from: Size, to: Size): Path`
- Создать: `desktopTest/…/elevation/PathExtSpec.kt`, `PathExtSpecData.kt` — границы контура, исходный не меняется
- Создать: `commonMain/…/elevation/SpreadShape.kt` — форма тени по форме компонента; вход: `SpreadShape(shape: Shape, spread: Dp)`
- Создать: `commonTest/…/elevation/SpreadShapeSpec.kt` — размер и выбор контура

Отрисовка тени:
- Изменить: `commonMain/…/elevation/ElevationStyleExt.kt:14` — `toShadow` без `spread`, новая `getShadowSize`
- Изменить: `commonTest/…/elevation/ElevationStyleExtSpec.kt:36` — ожидаемый `Shadow` без `spread`, случаи размера тени
- Изменить: `commonMain/…/elevation/ElevationModifierExt.kt:24` — рисует `SpreadShape` со сдвигом

Фокус:
- Изменить: `commonMain/…/appearance/PressFeedbackModifierExt.kt:14` — слой фокуса под волной
- Изменить: `commonMain/…/appearance/AppearanceModifierExt.kt:48` — передаёт фокус доступного компонента, KDoc

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: подходы из груминга — тень увеличиваем сами (`SpreadShape`); фокус — слой по `isFocused`.
- Решения:
  - Расчёт радиусов и растягивание `Path` — отдельные функции, а не внутри `SpreadShape` — почему: логика тени проверяется и на Android JVM; `Outline.Rounded` с разными углами и `Path()` там падают (`isReturnDefaultValues = false`), `RoundRect` — нет.
  - Изменено при плане: вместо одной `SpreadShapeSpec` в `desktopTest` — `RoundRectExtSpec` и `SpreadShapeSpec` в `commonTest`, `PathExtSpec` в `desktopTest` (согласовано 2027-01-02).
  - `getShadowSize` — общая для `isVisible` и `makeShadow` — почему: размер тени считается в одном месте и покрыт тестом (`ARCH-5`).
  - Слой фокуса — в цепочке после `indication` — почему: модификатор правее рисуется раньше, значит, слой окажется под волной.
- Как вписывается в систему: меняются только внутренние функции `elevation/` и `appearance/`.
- Обратная совместимость: нужна — библиотека публичная; сигнатуры прежние, тени без `spread` выглядят как раньше.
- Запасной: нет — оба подхода проверены опытом на груминге.
- Отклонено: менять только радиус, увеличение оставить Compose — при разных углах радиус 80 вместо 50, при отрицательном `spread` тень срезана; рамка фокуса — цвета для неё нет в модели; `focusedAlpha` у `ripple` — отметка пропадает при смене `isSelected`.

## Технические детали
- Контур строится в координатах тени: начало — левый верхний угол тени, размер — компонент + 2 × `spread`. `makeShadow` сдвигает рисование на −`spread`, поэтому тень встаёт вокруг компонента.
- К радиусу прибавляется `spread`, результат не меньше 0; радиус ровно 0 не меняется. Переход 0 → 1 не сглаживаем: разошлись бы с Figma.
- Произвольный контур растягивается — приближение: ширина полосы тени по сторонам может отличаться. Наши компоненты сюда не попадают: `CornerRadius.toShape()` всегда даёт скруглённый прямоугольник.
- Произвольный контур у компонента с нулевой стороной не обрабатываем: растягивать нечего, при размере 0×0 тени просто нет (опыт на десктопе; одна нулевая сторона и Android не проверены), наших компонентов это не касается.
- Тень, сжатая до нуля, не рисуется — `isVisible`, как раньше.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: вид тени и фокуса совпадает с контрактом
  - [x] Задача 1: Радиусы скруглённой формы меняются вместе со spread
  - [x] Задача 2: Произвольный контур растягивается до размера тени
  - [x] Задача 3: Форма тени строится по форме компонента
  - [x] Задача 4: makeShadow рисует увеличенную форму
  - [ ] Задача 5: Фокус с клавиатуры виден у нажимаемых компонентов
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Вид фокуса на настоящем компоненте, десктоп и Android, — с первым компонентом

## PR 1: вид тени и фокуса совпадает с контрактом
**Объём:** `elevation/` — форма и отрисовка тени; `appearance/` — слой фокуса; ≈ 13 файлов вместе со спеками

### Задача 1: Радиусы скруглённой формы меняются вместе со spread
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/RoundRectExt.kt` — радиусы и размер со `spread`
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/RoundRectExtSpec.kt` — случаи радиусов
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/RoundRectExtSpecData.kt` — скруглённые прямоугольники для случаев

- [x] 1. Тест: рост, уменьшение, ноль, круг, прямые углы, без `spread`

  `RoundRectExtSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.geometry.CornerRadius
  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.geometry.Rect
  import androidx.compose.ui.geometry.RoundRect
  import androidx.compose.ui.geometry.Size

  fun makeCardRoundRect(size: Size, radius: Float): RoundRect {
      return RoundRect(rect = Rect(Offset.Zero, size), cornerRadius = CornerRadius(radius))
  }

  fun makeTopRoundedRoundRect(size: Size, topRadius: Float): RoundRect {
      return RoundRect(
          rect = Rect(Offset.Zero, size),
          topLeft = CornerRadius(topRadius),
          topRight = CornerRadius(topRadius),
      )
  }
  ```

  `RoundRectExtSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.geometry.Size
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class RoundRectExtSpec : BehaviorSpec({
      val cardSize = Size(width = 100f, height = 100f)
      val grownSize = Size(width = 160f, height = 160f)
      val shrunkSize = Size(width = 80f, height = 80f)

      withGivens(
          nameFn = { case -> "${case.arg1}, spread: ${case.arg4}" },
          case(
              arg1 = "радиус растёт",
              arg2 = makeCardRoundRect(size = grownSize, radius = 50f),
              arg3 = makeCardRoundRect(size = cardSize, radius = 20f),
              arg4 = 30f,
          ),
          case(
              arg1 = "радиус уменьшается",
              arg2 = makeCardRoundRect(size = shrunkSize, radius = 10f),
              arg3 = makeCardRoundRect(size = cardSize, radius = 20f),
              arg4 = -10f,
          ),
          case(
              arg1 = "радиус не меньше нуля",
              arg2 = makeCardRoundRect(size = shrunkSize, radius = 0f),
              arg3 = makeCardRoundRect(size = cardSize, radius = 5f),
              arg4 = -10f,
          ),
          case(
              arg1 = "круг остаётся кругом",
              arg2 = makeCardRoundRect(size = grownSize, radius = 80f),
              arg3 = makeCardRoundRect(size = cardSize, radius = 50f),
              arg4 = 30f,
          ),
          case(
              arg1 = "прямые углы остаются прямыми",
              arg2 = makeTopRoundedRoundRect(size = grownSize, topRadius = 50f),
              arg3 = makeTopRoundedRoundRect(size = cardSize, topRadius = 20f),
              arg4 = 30f,
          ),
          case(
              arg1 = "без spread ничего не меняется",
              arg2 = makeTopRoundedRoundRect(size = cardSize, topRadius = 20f),
              arg3 = makeTopRoundedRoundRect(size = cardSize, topRadius = 20f),
              arg4 = 0f,
          ),
      ) { name, expected, roundRect, spread ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              roundRect.toSpread(spread)
          }
      }
  })
  ```
- [x] 2. Минимальный код: `RoundRect.toSpread`

  `RoundRectExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.geometry.CornerRadius
  import androidx.compose.ui.geometry.RoundRect

  internal fun RoundRect.toSpread(spread: Float): RoundRect {
      return copy(
          right = right + spread * 2,
          bottom = bottom + spread * 2,
          topLeftCornerRadius = topLeftCornerRadius.toSpread(spread),
          topRightCornerRadius = topRightCornerRadius.toSpread(spread),
          bottomRightCornerRadius = bottomRightCornerRadius.toSpread(spread),
          bottomLeftCornerRadius = bottomLeftCornerRadius.toSpread(spread),
      )
  }

  private fun CornerRadius.toSpread(spread: Float): CornerRadius {
      // Прямой угол остаётся прямым, как в Figma.
      if (x == 0f || y == 0f) return this
      return CornerRadius(
          x = (x + spread).coerceAtLeast(minimumValue = 0f),
          y = (y + spread).coerceAtLeast(minimumValue = 0f),
      )
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*RoundRectExtSpec*' :uidesign-compose-core:testAndroidHostTest --tests '*RoundRectExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Радиусы скруглённой формы меняются вместе со spread»

### Задача 2: Произвольный контур растягивается до размера тени
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/PathExt.kt` — растягивание контура
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/PathExtSpec.kt` — границы растянутого и исходного контура
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/PathExtSpecData.kt` — треугольник

- [x] 1. Тест: контур растянут, исходный не изменился. `desktopTest` — нужен настоящий `Path`, на Android JVM его нет

  `PathExtSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.graphics.Path

  fun makeTrianglePath(): Path {
      val path = Path()
      path.moveTo(x = 50f, y = 0f)
      path.lineTo(x = 100f, y = 50f)
      path.lineTo(x = 0f, y = 50f)
      path.close()
      return path
  }
  ```

  `PathExtSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.geometry.Rect
  import androidx.compose.ui.geometry.Size
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PathExtSpec : BehaviorSpec({
      val componentSize = Size(width = 100f, height = 50f)
      val shadowSize = Size(width = 160f, height = 110f)
      val path = makeTrianglePath()

      shouldReturnTest(
          expected = Rect(Offset.Zero, shadowSize),
          options = TestOptions(name = "контур растянут до размера тени"),
      ) {
          path.toStretched(from = componentSize, to = shadowSize)
              .getBounds()
      }

      shouldReturnTest(
          expected = Rect(Offset.Zero, componentSize),
          options = TestOptions(name = "исходный контур не меняется"),
      ) {
          path.toStretched(from = componentSize, to = shadowSize)
          path.getBounds()
      }
  })
  ```
- [x] 2. Минимальный код: `Path.toStretched`

  `PathExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.geometry.Size
  import androidx.compose.ui.graphics.Matrix
  import androidx.compose.ui.graphics.Path

  internal fun Path.toStretched(from: Size, to: Size): Path {
      val matrix = Matrix()
      matrix.scale(x = to.width / from.width, y = to.height / from.height)
      // Копия: исходный контур принадлежит форме компонента, она может отдать его ещё раз.
      val stretched = Path()
      stretched.addPath(this)
      stretched.transform(matrix)
      return stretched
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*PathExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Произвольный контур растягивается до размера тени»

### Задача 3: Форма тени строится по форме компонента
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/SpreadShape.kt` — форма тени
- Создать: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/SpreadShapeSpec.kt` — размер и выбор контура

- [x] 1. Тест: прямоугольник, скруглённая форма, произвольный контур (`Path` и `toStretched` — моками: на Android JVM настоящего `Path` нет). `makeCardRoundRect` — из задачи 1

  `SpreadShapeSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.foundation.shape.RoundedCornerShape
  import androidx.compose.ui.geometry.Rect
  import androidx.compose.ui.geometry.Size
  import androidx.compose.ui.graphics.Outline
  import androidx.compose.ui.graphics.Path
  import androidx.compose.ui.graphics.RectangleShape
  import androidx.compose.ui.graphics.Shape
  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.LayoutDirection
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.mockkStatic

  class SpreadShapeSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val density = Density(density = 2f)
      val componentSize = Size(width = 200f, height = 100f)
      val shadowSize = Size(width = 320f, height = 220f)
      val shadowRect = Rect(
          left = 0f,
          top = 0f,
          right = 320f,
          bottom = 220f,
      )

      withGivens(
          nameFn = { case -> "форма: ${case.arg1}" },
          case(
              arg1 = "прямоугольник",
              arg2 = Outline.Rectangle(shadowRect),
              arg3 = RectangleShape,
          ),
          case(
              arg1 = "радиус 20",
              arg2 = Outline.Rounded(makeCardRoundRect(size = shadowSize, radius = 100f)),
              arg3 = RoundedCornerShape(20.dp),
          ),
      ) { name, expected, shape ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              SpreadShape(shape = shape, spread = 30.dp).createOutline(
                  shadowSize,
                  LayoutDirection.Ltr,
                  density,
              )
          }
      }

      given(name = "произвольный контур") {
          val path = mockk<Path>()
          val stretchedPath = mockk<Path> {
              every { getBounds() } returns shadowRect
          }
          val shape = mockk<Shape> {
              every {
                  createOutline(
                      componentSize,
                      LayoutDirection.Ltr,
                      density,
                  )
              } returns Outline.Generic(path)
          }
          mockkStatic(Path::toStretched) {
              every { path.toStretched(from = componentSize, to = shadowSize) } returns stretchedPath
              shouldReturnTest(shadowRect) {
                  val outline = SpreadShape(shape = shape, spread = 30.dp).createOutline(
                      shadowSize,
                      LayoutDirection.Ltr,
                      density,
                  )
                  outline.bounds
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: `SpreadShape`. Data-класс — Compose хранит готовую тень по форме, одинаковые формы должны быть равны

  `SpreadShape.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.ui.geometry.Size
  import androidx.compose.ui.graphics.Outline
  import androidx.compose.ui.graphics.Shape
  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.Dp
  import androidx.compose.ui.unit.LayoutDirection

  // Spread из Compose не подходит: он не меняет радиус углов. Поэтому форма сама строит контур увеличенной тени:
  // на входе — размер тени, контур берётся по размеру компонента и увеличивается на spread.
  internal data class SpreadShape(
      private val shape: Shape,
      private val spread: Dp,
  ) : Shape {

      override fun createOutline(
          size: Size,
          layoutDirection: LayoutDirection,
          density: Density,
      ): Outline {
          val spreadPx = spread.value * density.density
          val componentSize = Size(width = size.width - spreadPx * 2, height = size.height - spreadPx * 2)
          val outline = shape.createOutline(
              componentSize,
              layoutDirection,
              density,
          )
          return when (outline) {
              is Outline.Rectangle -> {
                  val rect = outline.rect
                  Outline.Rectangle(rect.copy(right = rect.right + spreadPx * 2, bottom = rect.bottom + spreadPx * 2))
              }

              is Outline.Rounded -> {
                  val roundRect = outline.roundRect
                      .toSpread(spreadPx)
                  Outline.Rounded(roundRect)
              }

              is Outline.Generic -> {
                  val path = outline.path
                      .toStretched(from = componentSize, to = size)
                  Outline.Generic(path)
              }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*SpreadShapeSpec*' :uidesign-compose-core:testAndroidHostTest --tests '*SpreadShapeSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Форма тени строится по форме компонента»

### Задача 4: makeShadow рисует увеличенную форму
- Изменить: `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationStyleExtSpec.kt:36` — `Shadow` без `spread`, случаи размера тени
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationStyleExt.kt:14` — `toShadow`, `isVisible`, новая `getShadowSize`
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationModifierExt.kt:24` — отрисовка

- [x] 1. Падающий тест: `toShadow` не передаёт `spread`. В `ElevationStyleExtSpec.kt:36` заменить `spread = (-4).dp,` на:
  ```kotlin
                  spread = 0.dp,
  ```
- [x] 2. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ElevationStyleExtSpec*' -i` — падает случай «тень, blur: 0.25»: ожидается `Shadow(radius=0.0.dp, spread=0.0.dp, …)`, получен `spread=-4.0.dp`
- [x] 3. Минимальный код и случаи размера тени

  В `ElevationStyleExtSpec.kt` — новый набор перед набором «видимость…»:
  ```kotlin
      withGivens(
          nameFn = { case -> "размер тени, spread: ${case.arg2}" },
          case(arg1 = Size(width = 320f, height = 160f), arg2 = 30f),
          case(arg1 = Size(width = 160f, height = 0f), arg2 = -10f),
          case(arg1 = wideSize, arg2 = 0f),
      ) { expected, spread ->
          shouldReturnTest(expected) {
              style.copy(spread = spread)
                  .getShadowSize(wideSize, density)
          }
      }
  ```

  В `ElevationStyleExt.kt` — `toShadow` и `isVisible` заменить, `getShadowSize` добавить перед `getShadowRadius`; импорты прежние:
  ```kotlin
  // Spread не передаётся: его рисует SpreadShape, иначе тень увеличилась бы дважды.
  internal fun ElevationStyle.toShadow(color: Color, density: Density): Shadow {
      return Shadow(
          radius = getShadowRadius(density),
          color = color,
          offset = DpOffset(x = offsetX.dp, y = offsetY.dp),
      )
  }

  internal fun ElevationStyle.isVisible(
      color: Color,
      size: Size,
      density: Density,
  ): Boolean {
      // Отрицательный spread может быть больше компонента: Compose на тени без размера падает.
      val shadowSize = getShadowSize(size, density)
      return color.alpha > 0f && shadowSize.width > 0f && shadowSize.height > 0f
  }

  internal fun ElevationStyle.getShadowSize(size: Size, density: Density): Size {
      val growth = spread * density.density * 2
      return Size(width = size.width + growth, height = size.height + growth)
  }
  ```

  `ElevationModifierExt.kt` — целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.elevation

  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.draw.drawWithCache
  import androidx.compose.ui.geometry.Size
  import androidx.compose.ui.graphics.ClipOp
  import androidx.compose.ui.graphics.Path
  import androidx.compose.ui.graphics.Shape
  import androidx.compose.ui.graphics.addOutline
  import androidx.compose.ui.graphics.drawscope.DrawScope
  import androidx.compose.ui.graphics.drawscope.clipPath
  import androidx.compose.ui.graphics.drawscope.translate
  import androidx.compose.ui.graphics.painter.Painter
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.compose.core.color.toColor
  import io.github.nakulov.uidesign.foundation.elevation.Elevation

  /**
   * Рисует тень [elevation] под компонентом, только снаружи его формы: сквозь прозрачный фон тень не видна.
   *
   * Вызывается до фона и до `clip`: тень выходит за границы компонента, `clip` её обрежет.
   *
   * [shape] — форма компонента, та же, что у его фона: иначе углы тени и фона не совпадут. Радиус углов тени меняется
   * вместе со `spread`, прямые углы остаются прямыми.
   */
  @Composable
  public fun Modifier.makeShadow(elevation: Elevation, shape: Shape): Modifier {
      val style = elevation.value
      val color = style.color.toColor()
      // Painter рисует только со своим получателем: draw — расширение DrawScope внутри Painter.
      val drawConsumer: Painter.(DrawScope, Size) -> Unit = { scope, shadowSize -> scope.draw(shadowSize) }
      return drawWithCache {
          val isVisible = style.isVisible(
              color,
              size,
              density = this,
          )
          val spread = style.spread.dp
          val shadowSize = style.getShadowSize(size, density = this)
          val painter = obtainShadowContext().createDropShadowPainter(
              shape = SpreadShape(shape = shape, spread = spread),
              shadow = style.toShadow(color, density = this),
          )
          val outline = shape.createOutline(
              size,
              layoutDirection,
              density = this,
          )
          val path = Path()
          path.addOutline(outline)
          onDrawBehind {
              if (isVisible) {
                  clipPath(path, clipOp = ClipOp.Difference) {
                      translate(left = -spread.toPx(), top = -spread.toPx()) {
                          painter.drawConsumer(this, shadowSize)
                      }
                  }
              }
          }
      }
  }
  ```
- [x] 4. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ElevationStyleExtSpec*' :uidesign-compose-core:testAndroidHostTest --tests '*ElevationStyleExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Радиус углов тени меняется вместе со spread»

### Задача 5: Фокус с клавиатуры виден у нажимаемых компонентов
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/PressFeedbackModifierExt.kt:14` — слой фокуса
- Изменить: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceModifierExt.kt:48` — фокус доступного компонента, KDoc

- [ ] 1. Тест: не применим — меняются только функции `@Composable`, тесты на них не пишем (`docs/project/deviations.md`); цвет и форму из `pressed` уже проверяет `AppearanceExtSpec`
- [ ] 2. Минимальный код: слой под волной

  `PressFeedbackModifierExt.kt` — функцию заменить, импорты прежние:
  ```kotlin
  @Composable
  internal fun Modifier.makePressFeedback(
      feedback: PressFeedback,
      interactionSource: InteractionSource,
      isFocused: Boolean,
  ): Modifier {
      return when (feedback) {
          is PressFeedback.None -> this

          is PressFeedback.Default -> indication(interactionSource, LocalIndication.current)

          is PressFeedback.Ripple -> {
              val shape = feedback.cornerRadius
                  ?.toShape() ?: RectangleShape
              val rippled = when (val fill = feedback.fill) {
                  is AppearanceFill.Solid -> {
                      val color = fill.value
                          .toColor()
                      indication(interactionSource, PressRipple(color = color, shape = shape))
                  }
              }
              // Фокус рисует слой, а не ripple: узел волны пересоздаётся при смене isSelected, и отметка пропала бы.
              // Слой добавлен после волны — значит, рисуется под ней.
              if (isFocused) {
                  rippled.makeOverlay(feedback.fill, shape)
              } else {
                  rippled
              }
          }
      }
  }
  ```

  `AppearanceModifierExt.kt:48` — вызов `plainModifier.makePressFeedback(appearance.toPressFeedback(isSelected), source)` заменить:
  ```kotlin
          plainModifier.makePressFeedback(
              appearance.toPressFeedback(isSelected),
              source,
              isFocused = isEnabled && isFocused,
          )
  ```

  `AppearanceModifierExt.kt:26` — в KDoc `makeAppearance` после строки «прямоугольник. По скруглению `LocalIndication` обрезается, только если включён `isClip`.» добавить:
  ```kotlin
   *
   * Фокус с клавиатуры у `Control` и `Selectable` — ровное затемнение цвета `pressed.overlay`, пока фокус не уйдёт.
   * У `Plain` и там, где `pressed.overlay` не задан, его рисует `LocalIndication`, у `Focusable` — вид `focused`.
  ```
- [ ] 3. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит: «Фокус с клавиатуры виден у нажимаемых компонентов»

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `makeShadow` и `makePressFeedback` соответствуют коду задач 4 и 5
- [ ] Крайние случаи обработаны: радиус не меньше 0, прямой угол прямой, тень без размера не рисуется, у недоступного компонента слоя фокуса нет
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам

## Открыто
Нет

## После завершения
- Ручная проверка — с первым компонентом, десктоп и Android с клавиатурой: дойти до кнопки по Tab → кнопка затемнена цветом `pressed.overlay` по своей форме; нажать Enter → волна поверх затемнения; уйти по Tab → затемнения нет; выбрать чип с клавиатуры → отметка остаётся.
- Ручная проверка — с первым компонентом, Android: тень `custom` с радиусом 20, `blur` 8 и `spread` 30 → углы тени скруглены на 50, под компонентом тени нет.
