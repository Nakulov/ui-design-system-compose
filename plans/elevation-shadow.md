# Тень компонента применяется одним вызовом makeShadow

**Цель:** компонент получает тень из модели `Elevation` одним вызовом `Modifier.makeShadow(elevation, shape)`.
**Архитектура:** новый пакет `elevation/` в `uidesign-compose-core`. Расчёты — обычные `internal` функции с тестом, отрисовка — внутри `@Composable`. Тень рисует `DropShadowPainter` из Compose, с вырезом по форме компонента.
**Стек:** Kotlin Multiplatform (Android, десктоп), Compose Multiplatform 1.13.0, `uidesign-models` 0.3.0, Kotest и KotestKit.

---

## Ограничения
- Не трогать: `uidesign-compose-core/build.gradle.kts` — порог покрытия 100 не снижается (`KT-TEST-7`), новых зависимостей нет
- Не трогать: готовые расширения `uidesign-compose-core` (`color/`, `corners/`, `appearance/` и другие) — задача их только вызывает
- Отступление: `KT-TEST-7` — функции `@Composable` не входят в подсчёт покрытия, Compose не тестируем — согласовано: `docs/project/deviations.md`

## Обзор
- Что реализуется: `Modifier.makeShadow(elevation, shape)` и расчёты к нему — перевод `ElevationStyle` в `Shadow` и проверка, видна ли тень.
- Какую проблему решает, что даёт: компонент не может показать тень из контракта; готовый `Modifier.dropShadow` размывает её на 20–30% сильнее, чем в Figma, и рисует её под прозрачным фоном.
- Как встраивается: компонент вызывает `makeShadow` до фона, рядом с `makeStroke`. Позже вызов войдёт в общее расширение `makeAppearance` (`ARCH-4`), это другая задача.
- Критерии цели:
  - `./gradlew :uidesign-compose-core:check` проходит, порог покрытия 100 не снижен
  - размытие пересчитано по формуле `radius = √3 / 2 × (blur − 1)` в px экрана и округлено до целого px
  - тень рисуется только снаружи формы компонента
  - при прозрачном цвете (`zero`) и при `spread`, который «съел» тень, ничего не рисуется и ничего не падает

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/color/ColorRoleExt.kt` — `@Composable ColorRole.toColor(): Color`, цвет для текущей темы; вызываем его
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/appearance/AppearanceStrokeModifierExt.kt` — `makeStroke(stroke, shape)`, образец API
  - модели `Elevation` и `ElevationStyle` (`offsetX`, `offsetY`, `blur`, `spread`, `color`) — из `uidesign-models`
- Паттерны: `ARCH-1` (одна функция `makeX`), `ARCH-3` (расширение знает только свою модель), `ARCH-5` (расчёт вынесен из `@Composable`), `LAYOUT-1`, `LAYOUT-2`, `LAYOUT-3`.
- Зависимости: все уже подключены. `Shadow`, `DropShadowPainter`, `drawWithCache` — из `compose-ui`.

## Структура файлов
Карта пакетов `uidesign-compose-core`:
- `elevation` — применение модели `Elevation` к компоненту
- Источник структуры: `docs/project/layout.md` (`LAYOUT-1`, `LAYOUT-2`)

Отвечает за расчёт тени:
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationStyleExt.kt` — расчёты параметров тени; входы: `ElevationStyle.toShadow(color: Color, density: Density): Shadow`, `ElevationStyle.isVisible(color: Color, size: Size, density: Density): Boolean`
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationStyleExtSpec.kt` — тестируются `toShadow` и `isVisible`

Отвечает за отрисовку тени:
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationModifierExt.kt` — отрисовка тени снаружи формы; вход: `Modifier.makeShadow(elevation: Elevation, shape: Shape): Modifier`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — своя отрисовка через `DropShadowPainter` с вырезом по форме.
- Решения:
  - радиус по формуле, а не `blur` как есть — контракт требует пересчёта: макет `σ = blur / 2`, Compose `σ = radius / √3 + 0,5` (исходники Compose 1.13.0 и Android)
  - радиус округляется до целого px — при дробном тень сдвигалась почти на 1 px (замер на десктопе)
  - тень вырезается под компонентом всегда — так в плагине Figma (`showShadowBehindNode: false`) и в CSS; о фоне расширение не знает (`ARCH-3`)
  - условие «тень видна» — в `isVisible`, а не в `makeShadow`: внутри `@Composable` его не проверит тест
  - плотность экрана — из `drawWithCache`: он сам `Density` (изменено при плане: на груминге — `LocalDensity`)
  - `Painter.draw` вызывается через лямбду с получателем внутри `makeShadow`: `with` запрещён (`KT-FMT-7`), а отдельная функция вне `@Composable` не покрыта тестом и роняет порог 100 (опыт на копии)
- Как вписывается в систему: рядом с `makeStroke`, порядок вызова — тень, фон, обводка.
- Обратная совместимость: не нужна — API новый, готовый код не меняется.
- Запасной: нет — `Modifier.dropShadow` расходится с макетом при прозрачном фоне.
- Отклонено:
  - `Modifier.shadow` — нет смещения, `blur` и `spread`
  - `Modifier.dropShadow` — тень видна сквозь прозрачный фон
  - множитель `0,866` без `− 1` — тень всегда размыта на 0,5 px сильнее, по скорости выигрыша нет
  - исправлять углы тени при ненулевом `spread` — случай только в `custom`; исправить можно позже без смены публичного API

## Технические детали
- Структуры данных и изменения: новых типов нет.
- Параметры и форматы: `offsetX`, `offsetY`, `blur`, `spread` — в dp; расчёт радиуса — в px экрана, результат — снова в dp.
- Поток обработки: `Elevation` → `ElevationStyle` → цвет темы → `isVisible` и `toShadow` → `DropShadowPainter` → отрисовка вне формы компонента.
- Крайние случаи: `blur` меньше 1 px — радиус 0, у тени чёткий край; отрицательный `blur` отсекает `require` в модели; незаданную тень (`null`) обрабатывает вызывающий код.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: компонент получает тень вызовом `makeShadow`
  - [ ] Задача 1: Расчёт параметров тени
  - [ ] Задача 2: Отрисовка тени снаружи компонента
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- посмотреть тень на Android и десктопе с первым компонентом

## PR 1: компонент получает тень вызовом `makeShadow`
**Объём:** пакет `elevation/` — два файла кода и спека; ≈ 3 файла

### Задача 1: Расчёт параметров тени
- Создать: `uidesign-compose-core/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationStyleExtSpec.kt` — тестируются `toShadow` и `isVisible`
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationStyleExt.kt` — расчёты параметров тени

- [ ] 1. Тест: радиус уровня `M` на экране 2x; `custom` с `blur` меньше 1 px, своими смещениями и `spread`; видимость при разном `spread`, узкой ширине, узкой высоте и прозрачном цвете

```kotlin
package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.kotest.core.spec.style.BehaviorSpec

class ElevationStyleExtSpec : BehaviorSpec({
    val density = Density(density = 2f)
    val style = Elevation.M.value
    val wideSize = Size(width = 200f, height = 40f)
    val tallSize = Size(width = 40f, height = 200f)

    withGivens(
        nameFn = { case -> "тень, blur: ${case.arg2.blur}" },
        case(
            arg1 = Shadow(
                radius = 6.5.dp,
                color = Color.Red,
                spread = 0.dp,
                offset = DpOffset(x = 0.dp, y = 2.dp),
            ),
            arg2 = style,
        ),
        case(
            arg1 = Shadow(
                radius = 0.dp,
                color = Color.Red,
                spread = (-4).dp,
                offset = DpOffset(x = 3.dp, y = 5.dp),
            ),
            arg2 = style.copy(
                offsetX = 3f,
                offsetY = 5f,
                blur = 0.25f,
                spread = -4f,
            ),
        ),
    ) { expected, elevationStyle ->
        shouldReturnTest(expected) {
            elevationStyle.toShadow(color = Color.Red, density = density)
        }
    }

    withGivens(
        nameFn = { case -> "видимость, цвет: ${case.arg2}, размер: ${case.arg3}, spread: ${case.arg4}" },
        case(arg1 = true, arg2 = Color.Red, arg3 = tallSize, arg4 = 0f),
        case(arg1 = true, arg2 = Color.Red, arg3 = tallSize, arg4 = -9f),
        case(arg1 = false, arg2 = Color.Red, arg3 = tallSize, arg4 = -10f),
        case(arg1 = false, arg2 = Color.Red, arg3 = wideSize, arg4 = -10f),
        case(arg1 = false, arg2 = Color.Transparent, arg3 = tallSize, arg4 = 0f),
    ) { expected, color, size, spread ->
        shouldReturnTest(expected) {
            style.copy(spread = spread).isVisible(
                color = color,
                size = size,
                density = density,
            )
        }
    }
})
```

- [ ] 2. Минимальный код: `toShadow`, `isVisible` и пересчёт радиуса

```kotlin
package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.foundation.elevation.definitions.ElevationStyle
import kotlin.math.round
import kotlin.math.sqrt

internal fun ElevationStyle.toShadow(color: Color, density: Density): Shadow {
    return Shadow(
        radius = getShadowRadius(density),
        color = color,
        spread = spread.dp,
        offset = DpOffset(x = offsetX.dp, y = offsetY.dp),
    )
}

internal fun ElevationStyle.isVisible(
    color: Color,
    size: Size,
    density: Density,
): Boolean {
    // Отрицательный spread может быть больше компонента: Compose на тени без размера падает.
    val growth = spread * density.density * 2
    return color.alpha > 0f && size.width + growth > 0f && size.height + growth > 0f
}

private fun ElevationStyle.getShadowRadius(density: Density): Dp {
    // Сила размытия в px: в Figma — blur / 2, в Compose — radius / √3 + 0,5. Отсюда radius = √3 / 2 × (blur − 1).
    val blurPx = blur * density.density
    val radiusPx = (blurPx - 1).coerceAtLeast(minimumValue = 0f) * sqrt(x = 3f) / 2
    // При дробном радиусе Compose сдвигает тень почти на 1 px.
    return (round(radiusPx) / density.density).dp
}
```

- [ ] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*ElevationStyleExtSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе: `task commit --message-file <файл>`, первая строка — «Параметры тени рассчитываются из ElevationStyle»

### Задача 2: Отрисовка тени снаружи компонента
- Создать: `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/elevation/ElevationModifierExt.kt` — отрисовка тени снаружи формы

- [ ] 1. Тест: не применим — функция `@Composable`, Compose не тестируем (`KT-TEST-7`, `docs/project/deviations.md`); условия и расчёт проверены в задаче 1
- [ ] 2. Минимальный код: `makeShadow`

```kotlin
package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.Painter
import io.github.nakulov.uidesign.compose.core.color.toColor
import io.github.nakulov.uidesign.foundation.elevation.Elevation

/**
 * Рисует тень [elevation] под компонентом, только снаружи его формы: сквозь прозрачный фон тень не видна.
 *
 * Вызывается до фона и до `clip`: тень выходит за границы компонента, `clip` её обрежет.
 *
 * [shape] — форма компонента, та же, что у его фона: иначе углы тени и фона не совпадут.
 */
@Composable
public fun Modifier.makeShadow(elevation: Elevation, shape: Shape): Modifier {
    val style = elevation.value
    val color = style.color.toColor()
    // Painter рисует только со своим получателем: draw — расширение DrawScope внутри Painter.
    val drawConsumer: Painter.(DrawScope) -> Unit = { scope -> scope.draw(scope.size) }
    return drawWithCache {
        val isVisible = style.isVisible(
            color = color,
            size = size,
            density = this,
        )
        val painter = obtainShadowContext().createDropShadowPainter(
            shape = shape,
            shadow = style.toShadow(color, density = this),
        )
        val outline = shape.createOutline(
            size = size,
            layoutDirection = layoutDirection,
            density = this,
        )
        val path = Path()
        path.addOutline(outline)
        onDrawBehind {
            if (isVisible) {
                clipPath(path, clipOp = ClipOp.Difference) {
                    painter.drawConsumer(this)
                }
            }
        }
    }
}
```

- [ ] 3. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит: `task commit --message-file <файл>`, первая строка — «Тень рисуется снаружи компонента вызовом makeShadow»

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `Modifier.makeShadow(elevation, shape)` доступен компонентам
- [ ] Крайние случаи обработаны: прозрачный цвет, `spread` больше компонента, `blur` меньше 1 px — случаи `ElevationStyleExtSpec`
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- Совпадает ли размытие с самой Figma: формула опирается на данные Bjango — пользователь, если пришлёт PNG тени `xl` — не блокирует работу

## После завершения
- Ручная проверка с первым компонентом, на Android и десктопе:
  1. Компонент с тенью `m` и непрозрачным фоном — на границе фона и тени нет заметной светлой каймы.
  2. Тот же компонент без фона — внутри чисто, тень только снаружи.
  3. Тёмная тема — тень плотнее, чем в светлой.
