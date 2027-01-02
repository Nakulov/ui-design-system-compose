# Контейнер из модели Container рисуется и располагает детей одним вызовом ContainerView

**Цель:** компонент `ContainerView` рисует модель `Container` и располагает её детей так, как описано в контракте.
**Архитектура:** размер одного ребёнка по его `layout` считает `uidesign-compose-core` (`ARCH-1`). Новый модуль `uidesign-compose-container` делит место между детьми своей раскладкой на `Layout` из Compose и ставит закреплённых. Детей рисует `ComponentRenderers`, который приходит параметром.
**Стек:** Kotlin Multiplatform (десктоп, Android), Compose Multiplatform 1.13.0, `uidesign-models` и `uidesign-renderers` 0.3.0, Kotest с KotestKit, MockK.

---

## Ограничения
- Не трогать: `uidesign-compose-sample/` — на сэмпл другие планы (журнал груминга); временный код ручной проверки в PR не входит
- Не трогать: поведение `makeLayout` и `makeComponent` — ими уже пользуются готовые части
- Не входит: реализация `ComponentRenderers` — задача #59
- Тесты — только unit, без UI-тестов экрана (журнал груминга, секция 4)
- Отступление: `KT-NAME-3` — расширения модели `X` лежат в `XExt.kt`, в файле может быть несколько функций — согласовано: `docs/project/deviations.md`
- Отступление: `KT-NAME-6` — функция `ContainerView` названа с заглавной буквы, как принято в Compose — согласовано: `docs/project/deviations.md`
- Отступление: `KT-NAME-12` — спеки, которым не нужен экран, лежат в `commonTest` и запускаются ещё и на Android JVM — согласовано: `docs/project/deviations.md`
- Отступление: `KT-TEST-7` — функции `@Composable` не входят в подсчёт покрытия — согласовано: `docs/project/deviations.md`

## Обзор
- Что реализуется: публичная функция `ContainerView(component, renderers, modifier, interactionConsumer)`, пять раскладок `arrangement` и закрепление `pinned`
- Какую проблему решает, что даёт: карточка товара из модели рисуется одним вызовом, а не собирается вручную из `Column` и `Box`; размеры детей совпадают с моделью там, где стандартные раскладки Compose расходятся с ней
- Как встраивается: общую часть применяет готовый `makeComponent`, контейнер добавляет только раскладку и события
- Критерии цели:
  - колонка `hug` с детьми 80 и `fill` получает ширину 80, в том числе когда ребёнок 80 растянут по высоте
  - два `fill` в строке 300, у первого `max = 64`, — 64 и 236
  - `min` у `fill` соблюдается по обеим осям и в наложении: колонка `hug` с детьми 80 и `fill` с `min = 100` — 100
  - при `baseline` ребёнок без текста стоит нижним краем на линии, вложенный контейнер — по своему первому тексту
  - работают все пять `arrangement`: `horizontal`, `vertical`, `horizontalWrap`, `verticalWrap`, `overlay`
  - `pinned` работает при любой раскладке, от края и от содержимого
  - нажатие на контейнер приходит как `ContainerInteraction`, нажатие на ребёнка со своим `click` — только событием ребёнка
  - `./gradlew :uidesign-compose-core:check` и `./gradlew :uidesign-compose-container:check` проходят, порог покрытия обоих модулей — 100
  - карточка товара проверена глазами на десктопе и Android

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentModifierExt.kt:27` — `makeComponent` для нажимаемого компонента
  - `…/core/layout/LayoutModifierExt.kt:19` — `makeLayout`; `Fixed` — `requiredWidth`, поэтому такому ребёнку место не ограничивают; `min` — `widthIn`, он не может превысить место, которое дал родитель
  - `…/core/layout/LayoutDimensionExt.kt:10` — `toMinDp`, `toMaxDp`, `toBoundedDp`, сейчас `internal`
  - `…/core/layout/LayoutExt.kt:9` — готовые `Layout.fillWidth`, `fillHeight`, `fill`, `hug`
  - `…/core/padding/PaddingExt.kt:7` — `toPaddingValues`
  - `uidesign-compose-core/src/desktopTest/…/event/EventModifierExtSpecData.kt:50` — образец `ImageComposeScene` в тесте
- Паттерны: функции к модели `X` — в `XExt.kt` (`LAYOUT-2`); перевод в пиксели получает `density: Density` параметром (`…/core/elevation/ElevationStyleExt.kt:14`); `layout` ребёнка передаётся готовым `Modifier.layoutId` из Compose, своего модификатора нет
- Зависимости: `uidesign-renderers` 0.3.0 — новая строка каталога, версия общая с `uidesign-models`; репозиторий и фильтр `uidesign-.*` в `settings.gradle.kts` уже подходят
- Весь код плана собран в отдельной копии проекта: `check` проходит на итоговом коде обоих модулей и на составе PR 2, 3 и 4 отдельно. Android на устройстве и состояние после каждой отдельной задачи не проверялись

## Структура файлов
Карта пакетов `uidesign-compose-container`:
- `io.github.nakulov.uidesign.compose.container` — компонент `ContainerView`
- `….container.arrangement` — сборка раскладки: выбор по модели `arrangement` и `ContainerMeasurePolicy`
- `….container.arrangement.measuring` — измерение ребёнка, общее для всех раскладок
- `….container.arrangement.linear` — раскладка строками: строка, колонка, перенос
- `….container.arrangement.overlay` — наложение
- `….container.arrangement.alignment` — выравнивание: положение вдоль оси и по базовой линии
- `….container.arrangement.distribution` — распределение детей и строк вдоль оси
- `….container.position` — место закреплённого ребёнка
- `….container.event` — события контейнера
- Источник структуры: `docs/project/layout.md` (`LAYOUT-4`), внутри `arrangement` — `COM-PKG-1`. Зависимости без циклов (`COM-PKG-3`): `linear` и `overlay` не знают корень `arrangement`, `alignment` и `distribution` не знают `linear`
- Раскладка `arrangement` по пакетам изменена после PR 4 (правки PR #67). Код и пути в шагах выполненных задач 4–10 — до переноса; действующие пути — в этом разделе

Сокращения путей:
- `core` = `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core`
- `coreTest` = `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core`
- `container` = `uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container`
- `containerTest` = `uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container`
- `containerDesktopTest` = `uidesign-compose-container/src/desktopTest/kotlin/io/github/nakulov/uidesign/compose/container`

PR 1, размер ребёнка по его `layout`:
- Создать: `core/size/DpExt.kt` — округление до пикселя; вход: `Dp.toRoundedPx(density): Int`
- Изменить: `core/size/SizeExt.kt:7` — размер в пикселях; вход: `Size.toPx(density): Int`
- Изменить: `coreTest/size/SizeExtSpec.kt:10` — случай пикселей
- Изменить: `core/spacing/SpacingExt.kt:7` — отступ в пикселях; вход: `Spacing.toPx(density): Int`
- Изменить: `coreTest/spacing/SpacingExtSpec.kt:10` — случай пикселей
- Изменить: `core/layout/LayoutDimensionExt.kt:10` — размер по одной оси для родителя; вход: `isFill(): Boolean`, `toPxBounds(density): IntRange`, `toFixedPx(density): Int?`
- Создать: `coreTest/layout/LayoutDimensionExtSpec.kt` — случаи размера по оси

PR 2, модель `arrangement` в числах:
- Изменить: `settings.gradle.kts:97` — подключение модуля
- Создать: `uidesign-compose-container/build.gradle.kts` — сборка модуля
- Создать: `container/arrangement/alignment/AxisAlignment.kt` — положение вдоль оси
- Создать: `containerTest/arrangement/alignment/AxisAlignmentSpec.kt` — начало, центр, конец
- Создать: `container/arrangement/distribution/AxisDistribution.kt` — распределение вдоль оси
- Создать: `containerTest/arrangement/distribution/AxisDistributionSpec.kt`, `AxisDistributionSpecData.kt` — места детей
- Создать: `container/arrangement/linear/CreateFillSizes.kt` — деление места между `fill`
- Создать: `containerTest/arrangement/linear/CreateFillSizesSpec.kt`, `CreateFillSizesSpecData.kt` — `min`, `max`, остаток
- Создать: `container/arrangement/linear/LinearArrangement.kt` — раскладка строками, одинаковая для обеих осей
- Создать: `container/arrangement/alignment/ContainerHorizontalAlignmentExt.kt`, `ContainerVerticalAlignmentExt.kt`, `ContainerRowAlignmentExt.kt` — перевод выравнивания
- Создать: `container/arrangement/distribution/ContainerHorizontalDistributionExt.kt`, `ContainerVerticalDistributionExt.kt`, `ContainerLineDistributionExt.kt` — перевод распределения
- Создать: `container/arrangement/ContainerArrangementExt.kt` — перевод `arrangement`; вход: `toLinearArrangement(density): LinearArrangement`, `getContentWidth(widths, density): Int`
- Создать: `containerTest/arrangement/ContainerArrangementExtSpec.kt`, `ContainerArrangementExtSpecData.kt` — перевод моделей, ширина по детям

PR 3, место ребёнка на числах:
- Создать: `container/arrangement/linear/CreateLineRanges.kt` — разбиение на строки
- Создать: `containerTest/arrangement/linear/CreateLineRangesSpec.kt`, `CreateLineRangesSpecData.kt` — перенос
- Создать: `container/arrangement/measuring/GetStretchedSize.kt` — размер `fill` по остальным детям
- Создать: `containerTest/arrangement/measuring/GetStretchedSizeSpec.kt`, `GetStretchedSizeSpecData.kt` — `min`, границы контейнера
- Создать: `container/arrangement/alignment/BaselineAlignment.kt` — общая базовая линия
- Создать: `containerTest/arrangement/alignment/BaselineAlignmentSpec.kt`, `BaselineAlignmentSpecData.kt` — линия на числах
- Создать: `container/position/AxisPin.kt` — закрепление по одной оси
- Создать: `container/position/LayoutPinHorizontalExt.kt`, `LayoutPinVerticalExt.kt` — перевод закрепления
- Создать: `container/position/PinnedArea.kt` — область закрепления; вход: `getConstraints(layout, pinned): Constraints`, `getOffset(pinned, size): IntOffset`
- Создать: `containerTest/position/PinnedAreaSpec.kt`, `PinnedAreaSpecData.kt` — стороны, центр, растяжение

PR 4, раскладка детей:
- Создать: `container/arrangement/measuring/ContainerChild.kt` — измеряемый ребёнок
- Создать: `container/arrangement/linear/LinearChild.kt` — ребёнок относительно оси раскладки
- Создать: `container/arrangement/linear/LinearLine.kt` — одна строка детей
- Создать: `container/arrangement/measuring/ContainerMeasurer.kt` — общий вид раскладки; вход: `produceSize(children, constraints): IntSize`
- Создать: `container/arrangement/linear/LinearMeasurer.kt` — раскладка строками
- Создать: `container/arrangement/overlay/OverlayMeasurer.kt` — наложение
- Изменить: `container/arrangement/ContainerArrangementExt.kt:12` — выбор раскладки; вход: `createMeasurer(density): ContainerMeasurer`
- Создать: `container/position/CreateEdgeArea.kt` — область закрепления от края
- Создать: `container/arrangement/ContainerMeasurePolicy.kt` — раскладка целиком
- Создать: `containerTest/arrangement/measuring/ContainerChildSpecData.kt` — подменные дети, общие для спек раскладок
- Создать: `containerTest/arrangement/MeasuredContainer.kt` — места подменных детей после `ContainerMeasurePolicy`
- Создать: `containerTest/arrangement/linear/LinearMeasurerSpec.kt`, `LinearMeasurerSpecData.kt` — строки, колонки, перенос, `baseline`
- Создать: `containerTest/arrangement/overlay/OverlayMeasurerSpec.kt`, `OverlayMeasurerSpecData.kt` — наложение
- Создать: `containerTest/arrangement/ContainerMeasurePolicySpec.kt`, `ContainerMeasurePolicySpecData.kt` — `pinned`, ребёнок без `modifier`, детей нет
- Создать: `containerDesktopTest/arrangement/SceneChild.kt`, `SceneChildSpecData.kt` — ребёнок сцены
- Создать: `containerDesktopTest/arrangement/ContainerScene.kt` — места детей на сцене Compose
- Создать: `containerDesktopTest/arrangement/linear/LinearMeasurerSceneSpec.kt`, `LinearMeasurerSceneSpecData.kt` — ленивый список, прокрутка
- Создать: `containerDesktopTest/arrangement/ContainerMeasurePolicySceneSpec.kt`, `ContainerMeasurePolicySceneSpecData.kt` — письмо справа налево, вложенный контейнер

PR 5, компонент:
- Создать: `container/event/ContainerEventExt.kt` — событие контейнера в `ContainerInteraction`; вход: `toInteraction(): ContainerInteraction`
- Создать: `container/event/CreateContainerEventConsumer.kt` — получатель событий контейнера
- Создать: `containerTest/event/CreateContainerEventConsumerSpec.kt` — `Click`, `LongPress`
- Изменить: `gradle/libs.versions.toml:24` — библиотека `uidesign-renderers`
- Изменить: `uidesign-compose-container/build.gradle.kts:8` — зависимость от `uidesign-renderers`
- Создать: `container/ContainerView.kt` — компонент; вход: `ContainerView(component, renderers, modifier, interactionConsumer)`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — `renderers` параметром, своя раскладка на `Layout`
- Решения:
  - размер ребёнка по его `layout` (`fill`, `min`, `max`, `fixed`) считает `core` — `ARCH-1`; изменено при плане, согласовано 2027-01-02
  - место закреплённого считает модуль контейнера, пакет `position/`: расчёту нужны размер и отступы родителя, а расширение из `core` знает только свою модель (`ARCH-3`). Другим компонентам этот расчёт не нужен: `pinned` бывает только у детей контейнера. `ARCH-1` не нарушен: он о применении модели к `Modifier`, а место закреплённого знает только родитель; согласовано 2027-01-02
  - контейнер заранее спрашивает ширину ребёнка, когда один ребёнок `fill` по ширине, другой `fill` по высоте с шириной `hug`, а размер контейнера не задан. Таким детям для измерения нужен размер друг друга, а второй раз измерить ребёнка Compose не даёт. Остальные случаи идут без вопроса. В груминге: «intrinsic-размеры не используем»; изменено при плане, согласовано 2027-01-02
  - на вопрос о ширине контейнер отвечает коротко: сумма ширин детей с промежутками или самая большая. Ответ Compose по умолчанию раскладывает всех детей заново, и работа удваивается с каждым уровнем вложенности (опыт, 4 уровня: 4 обращения к самому глубокому ребёнку вместо 14)
  - `min` сильнее места: контейнер `hug` растёт до `min`, а если его размер задан и меньше, ребёнок выходит за край, как `fixed`. Так же ведёт себя `min` вдоль оси; согласовано 2027-01-02
  - базовую линию вложенного контейнера Compose берёт по самому верхнему тексту среди всех его детей, закреплённых тоже. Контейнер с закреплёнными задаёт линию сам — по остальным детям: метка в углу карточки её не сбивает
  - граница: ленивый список и `BoxWithConstraints` о ширине не отвечают, Compose завершается ошибкой. Им задают ширину; написано в KDoc `ContainerView` и закреплено тестом
  - граница: при переносе ребёнок `hug` × `fill` поперёк берёт размер самого большого ребёнка из всех строк, а не из своей. Строки известны только после его измерения
  - порядок измерения уточнён при плане. В груминге: «без `fill` → `fill` вдоль → `fill` поперёк». В нём разделитель `fixed` × `fill` рядом с `fill` вдоль строки не учитывался бы при делении места, и строка вышла бы за край. Теперь известный размер вдоль оси (`fixed`, `min`, спрошенная ширина) резервируется заранее
  - ребёнок `fill` поперёк при `baseline` стоит у верха строки: он занимает её целиком, выравнивать нечего
  - при переносе `fill` занимает в строке место `min`, но не меньше пикселя; остаток строки делится после разбиения
  - своё распределение вместо `Arrangement` из Compose: `Arrangement.spacedBy` не даёт ребёнку выйти за край и накладывает детей друг на друга, когда места не хватает
  - событие превращает в `ContainerInteraction` отдельная функция: код внутри `@Composable` не входит в покрытие (`ARCH-5`)
  - раскладки проверяются в `commonTest` через настоящий `ContainerMeasurePolicy` на подменных `Measurable` (MockK): ребёнок отвечает размером только на ожидаемое место, другое место и второе измерение роняют тест. На сцене Compose в `desktopTest` — только то, что зависит от самого Compose: ленивый список, прокрутка, вложенный контейнер, письмо справа налево. `MeasuredContainer` и `ContainerScene` — вспомогательный код тестов с комментарием «Исключение KT-TEST-6»; изменено после PR 4, согласовано 2027-01-02
- Как вписывается в систему: первый компонент библиотеки; следующие повторяют его устройство — `makeComponent`, `renderers`, `interactionConsumer`
- Обратная совместимость: нужна — публичные функции `core` только добавляются
- Запасной: нет — подход проверен в копии проекта
- Отклонено: `CompositionLocal` для `renderers` — забытый падает на экране; лямбда рисования ребёнка — при изменении `Render` правится каждый вызов (`ARCH-6`); `Row`, `Column`, `FlowRow`, `FlowColumn`, `Box` и смешанный вариант — `fill` в `hug` растягивает контейнер до места родителя; `ConstraintLayout` — устарел, `max` и `baseline` без текста неверны; `FlexBox` — падает на `BoxWithConstraints`, не учитывает `max`; раскладка совсем без вопроса о ширине — колонка `hug` с фото во всю высоту и кнопкой во всю ширину выходит 300 вместо 80; расчёт `pinned` в `core` — расширение знало бы о родителе (`ARCH-3`)

## Технические детали
- Структуры данных и изменения: `LinearArrangement` — `orientation`, `isWrap`, `isBaseline`, `alignment`, `distribution`, `lineDistribution`. `AxisDistribution` — `Packed(gap, position)` или `SpaceBetween`. `AxisPin` — `Start`, `Center`, `End`, `Stretch`
- Параметры и форматы: размеры — в пикселях; нет границы — `Constraints.Infinity`; `x` отсчитывается от начальной стороны, при письме справа налево его отражает `placeRelative`. Область закрепления: ноль — начало содержимого, у области от края начало отрицательное
- Поток обработки, строка и колонка:
  1. дети без `fill`, по порядку, каждому — остаток места
  2. дети `hug` × `fill` поперёк — по размеру детей из шага 1 и наибольшему `min`. Рядом есть `fill` вдоль оси, а размер контейнера поперёк не задан: в строке спрашивается ширина таких детей, и они ждут шага 5; в колонке — ширина соседей `fill` вдоль оси
  3. разбиение на строки (без переноса — одна)
  4. деление остатка между `fill` вдоль оси
  5. размер строки поперёк; дети, которые его ждали
  6. размер контейнера и места детей
  7. `pinned` — на размер контейнера не влияют
- Наложение: сначала дети без `fill`, затем `fill` по ширине, `fill` по высоте, последними — `fill` по обеим осям. Есть и те и другие, а ширина контейнера не задана — ширина детей `fill` по высоте спрашивается заранее

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: размер ребёнка считается по его `layout`
  - [x] Задача 1: размер и отступ переводятся в пиксели
  - [x] Задача 2: размер по оси отвечает, сколько места нужно ребёнку
  - [x] Приёмка
- PR 2: модель `arrangement` переводится в числа
  - [x] Задача 3: модуль и распределение вдоль оси
  - [x] Задача 4: деление места между `fill`
  - [x] Задача 5: модели `arrangement` переводятся в `LinearArrangement`
  - [x] Приёмка
- PR 3: место ребёнка считается по размерам его соседей и контейнера
  - [x] Задача 6: разбиение на строки
  - [x] Задача 7: размер `fill` по остальным детям
  - [x] Задача 8: общая базовая линия
  - [x] Задача 9: место закреплённого ребёнка
  - [x] Приёмка
- PR 4: дети располагаются по модели `arrangement`
  - [x] Задача 10: раскладка детей
  - [x] Приёмка
- PR 5: `ContainerView` рисует контейнер из модели
  - [ ] Задача 11: событие контейнера становится `ContainerInteraction`
  - [ ] Задача 12: `ContainerView`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов): нет

## PR 1: размер ребёнка считается по его `layout`
**Объём:** `uidesign-compose-core` — расчёты для родителя; ≈ 7 файлов

### Задача 1: размер и отступ переводятся в пиксели
- Создать: `core/size/DpExt.kt` — округление до пикселя
- Изменить: `core/size/SizeExt.kt:7` — `Size.toPx`
- Изменить: `coreTest/size/SizeExtSpec.kt:10` — случай пикселей
- Изменить: `core/spacing/SpacingExt.kt:7` — `Spacing.toPx`
- Изменить: `coreTest/spacing/SpacingExtSpec.kt:10` — случай пикселей

- [x] 1. Тест: размер и отступ при плотности 2.
  Файл `coreTest/size/SizeExtSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.size

  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.kotest.core.spec.style.BehaviorSpec

  class SizeExtSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "размер: ${case.arg2}" },
          case(arg1 = 32.dp, arg2 = Size.M),
          case(arg1 = 100.dp, arg2 = Size.Custom(value = 100)),
      ) { expected, size ->
          shouldReturnTest(expected) {
              size.toDp()
          }
      }

      shouldReturnTest(expected = 64, options = TestOptions(name = "размер в пикселях")) {
          Size.M.toPx(Density(density = 2f))
      }
  })
  ```
  Файл `coreTest/spacing/SpacingExtSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.spacing

  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import io.kotest.core.spec.style.BehaviorSpec

  class SpacingExtSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "отступ: ${case.arg2}" },
          case(arg1 = 12.dp, arg2 = Spacing.M),
          case(arg1 = 100.dp, arg2 = Spacing.Custom(value = 100)),
      ) { expected, spacing ->
          shouldReturnTest(expected) {
              spacing.toDp()
          }
      }

      shouldReturnTest(expected = 24, options = TestOptions(name = "отступ в пикселях")) {
          Spacing.M.toPx(Density(density = 2f))
      }
  })
  ```
- [x] 2. Минимальный код: округление и две функции.
  Файл `core/size/DpExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.size

  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.Dp
  import kotlin.math.roundToInt

  // roundToPx из Compose доступен только внутри Density. Округление то же: до ближайшего пикселя.
  internal fun Dp.toRoundedPx(density: Density): Int {
      return (value * density.density).roundToInt()
  }
  ```
  Файл `core/size/SizeExt.kt` целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.size

  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.Dp
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.foundation.size.Size

  public fun Size.toDp(): Dp {
      return value.dp
  }

  public fun Size.toPx(density: Density): Int {
      return toDp().toRoundedPx(density)
  }
  ```
  Файл `core/spacing/SpacingExt.kt` целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.spacing

  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.Dp
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.compose.core.size.toRoundedPx
  import io.github.nakulov.uidesign.foundation.spacing.Spacing

  public fun Spacing.toDp(): Dp {
      return value.dp
  }

  public fun Spacing.toPx(density: Density): Int {
      return toDp().toRoundedPx(density)
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*SizeExtSpec*' --tests '*SpacingExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 2: размер по оси отвечает, сколько места нужно ребёнку
- Изменить: `core/layout/LayoutDimensionExt.kt:10` — `isFill`, `toPxBounds`, `toFixedPx`
- Создать: `coreTest/layout/LayoutDimensionExtSpec.kt` — случаи размера по оси

- [x] 1. Тест: `fill`, границы, заданный размер. Файл `coreTest/layout/LayoutDimensionExtSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.layout

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.Density
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.kotest.core.spec.style.BehaviorSpec

  class LayoutDimensionExtSpec : BehaviorSpec({
      val density = Density(density = 2f)

      withGivens(
          nameFn = { case -> "занимает место родителя: ${case.arg1}" },
          case(arg1 = LayoutSizing.Fill, arg2 = true),
          case(arg1 = LayoutSizing.Hug, arg2 = false),
          case(arg1 = LayoutSizing.Fixed(value = Size.S), arg2 = false),
      ) { sizing, expected ->
          shouldReturnTest(expected) {
              LayoutDimension(sizing = sizing).isFill()
          }
      }

      withGivens(
          nameFn = { case -> "границы: ${case.arg1}" },
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill), arg2 = 0..Constraints.Infinity),
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill, min = Size.S), arg2 = 48..Constraints.Infinity),
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Xl3), arg2 = 0..128),
      ) { dimension, expected ->
          shouldReturnTest(expected) {
              dimension.toPxBounds(density)
          }
      }

      withGivens(
          nameFn = { case -> "заданный размер: ${case.arg1}" },
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Hug), arg2 = null),
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill), arg2 = null),
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.S)), arg2 = 48),
          case(arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xl3), max = Size.S), arg2 = 48),
      ) { dimension, expected ->
          shouldReturnTest(expected) {
              dimension.toFixedPx(density)
          }
      }
  })
  ```
- [x] 2. Минимальный код: три функции. Файл `core/layout/LayoutDimensionExt.kt` целиком:
  ```kotlin
  package io.github.nakulov.uidesign.compose.core.layout

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.Dp
  import androidx.compose.ui.unit.coerceIn
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.compose.core.size.toDp
  import io.github.nakulov.uidesign.compose.core.size.toPx
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.foundation.size.Size

  /** Занимает ли компонент по этой оси всё место, которое ему даёт родитель. */
  public fun LayoutDimension.isFill(): Boolean {
      return sizing == LayoutSizing.Fill
  }

  /** Границы размера `min` и `max` в пикселях; `max` не задан — `Constraints.Infinity`. */
  public fun LayoutDimension.toPxBounds(density: Density): IntRange {
      val minPx = min?.toPx(density) ?: 0
      val maxPx = max?.toPx(density) ?: Constraints.Infinity
      return minPx..maxPx
  }

  /**
   * Размер `Fixed` в пикселях с учётом `min` и `max`; `null` — размер не задан.
   *
   * Ребёнку с таким размером родитель место не ограничивает: иначе `makeLayout` сообщит родителю сжатый размер, а
   * содержимое выйдет за край поровну в обе стороны.
   */
  public fun LayoutDimension.toFixedPx(density: Density): Int? {
      val fixed = sizing as? LayoutSizing.Fixed ?: return null
      val size = fixed.value
      return size.toPx(density)
          .coerceIn(toPxBounds(density))
  }

  internal fun LayoutDimension.toMinDp(): Dp {
      return min?.toDp() ?: 0.dp
  }

  internal fun LayoutDimension.toMaxDp(): Dp {
      return max?.toDp() ?: Dp.Infinity
  }

  // Fixed должен соблюдать min и max, а requiredWidth и requiredHeight ставят размер как есть: Fixed(200) при max = 64
  // остался бы 200.
  internal fun LayoutDimension.toBoundedDp(size: Size): Dp {
      return size.toDp()
          .coerceIn(toMinDp(), toMaxDp())
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-core:desktopTest --tests '*LayoutDimensionExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-core:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] Размер ребёнка считается по его `layout` — проверено спеками
- [x] Крайние случаи обработаны: границы не заданы, `Fixed` больше `max`

## PR 2: модель `arrangement` переводится в числа
**Объём:** модуль `uidesign-compose-container` с расчётами; ≈ 20 файлов

### Задача 3: модуль и распределение вдоль оси
- Изменить: `settings.gradle.kts:97` — подключение модуля
- Создать: `uidesign-compose-container/build.gradle.kts` — сборка модуля
- Создать: `container/arrangement/alignment/AxisAlignment.kt` — положение вдоль оси
- Создать: `containerTest/arrangement/alignment/AxisAlignmentSpec.kt` — начало, центр, конец
- Создать: `container/arrangement/distribution/AxisDistribution.kt` — места детей вдоль оси
- Создать: `containerTest/arrangement/distribution/AxisDistributionSpec.kt`, `AxisDistributionSpecData.kt` — места детей

- [x] 1. Тест: модуль, положение, `packed` и `spaceBetween`.
  В `settings.gradle.kts` после `include(":uidesign-compose-core")` добавить:
  ```kotlin
  include(":uidesign-compose-container")
  ```
  Файл `uidesign-compose-container/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.uidesign.compose.library)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.uidesignComposeCore)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
  Файл `containerTest/arrangement/alignment/AxisAlignmentSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class AxisAlignmentSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "ребёнок ${case.arg2}, место 100: ${case.arg1}" },
          case(
              arg1 = AxisAlignment.Start,
              arg2 = 30,
              arg3 = 0,
          ),
          case(
              arg1 = AxisAlignment.Center,
              arg2 = 30,
              arg3 = 35,
          ),
          case(
              arg1 = AxisAlignment.End,
              arg2 = 30,
              arg3 = 70,
          ),
          case(
              arg1 = AxisAlignment.Center,
              arg2 = 120,
              arg3 = -10,
          ),
          case(
              arg1 = AxisAlignment.End,
              arg2 = 120,
              arg3 = -20,
          ),
      ) { alignment, size, expected ->
          shouldReturnTest(expected) {
              alignment.getOffset(space = 100, size)
          }
      }
  })
  ```
  Файл `containerTest/arrangement/distribution/AxisDistributionSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.distribution

  private const val SMALL_CHILD = 20
  private const val LARGE_CHILD = 30
  private const val EQUAL_CHILD = 10
  private const val START_OFFSET = 0
  private const val SECOND_EQUAL_OFFSET = 33
  private const val THIRD_EQUAL_OFFSET = 66
  private const val LAST_EQUAL_OFFSET = 100

  fun makeOffsets(first: Int, second: Int): List<Int> {
      return listOf(first, second)
  }

  fun makeSingleChildOffsets(): List<Int> {
      return listOf(START_OFFSET)
  }

  fun makeEqualChildOffsets(): List<Int> {
      return listOf(
          START_OFFSET,
          SECOND_EQUAL_OFFSET,
          THIRD_EQUAL_OFFSET,
          LAST_EQUAL_OFFSET,
      )
  }

  fun makeChildSizes(): List<Int> {
      return listOf(SMALL_CHILD, LARGE_CHILD)
  }

  fun makeSingleChildSizes(): List<Int> {
      return listOf(SMALL_CHILD)
  }

  fun makeEqualChildSizes(): List<Int> {
      return listOf(
          EQUAL_CHILD,
          EQUAL_CHILD,
          EQUAL_CHILD,
          EQUAL_CHILD,
      )
  }
  ```
  Файл `containerTest/arrangement/distribution/AxisDistributionSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.distribution

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.kotest.core.spec.style.BehaviorSpec

  class AxisDistributionSpec : BehaviorSpec({
      val packedStart = AxisDistribution.Packed(gap = 10, position = AxisAlignment.Start)
      val packedCenter = AxisDistribution.Packed(gap = 10, position = AxisAlignment.Center)
      val packedEnd = AxisDistribution.Packed(gap = 10, position = AxisAlignment.End)

      withGivens(
          nameFn = { case -> "наименьший промежуток: ${case.arg1}" },
          case(arg1 = packedStart, arg2 = 10),
          case(arg1 = AxisDistribution.SpaceBetween, arg2 = 0),
      ) { distribution, expected ->
          shouldReturnTest(expected) {
              distribution.gap
          }
      }

      withGivens(
          nameFn = { case -> "место ${case.arg2}, дети ${case.arg3}: ${case.arg1}" },
          case(
              arg1 = packedStart,
              arg2 = 100,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = 0, second = 30),
          ),
          case(
              arg1 = packedCenter,
              arg2 = 100,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = 20, second = 50),
          ),
          case(
              arg1 = packedEnd,
              arg2 = 100,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = 40, second = 70),
          ),
          case(
              arg1 = AxisDistribution.SpaceBetween,
              arg2 = 100,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = 0, second = 70),
          ),
          case(
              arg1 = packedStart,
              arg2 = 40,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = 0, second = 30),
          ),
          case(
              arg1 = packedCenter,
              arg2 = 40,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = -10, second = 20),
          ),
          case(
              arg1 = packedEnd,
              arg2 = 40,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = -20, second = 10),
          ),
          case(
              arg1 = AxisDistribution.SpaceBetween,
              arg2 = 40,
              arg3 = makeChildSizes(),
              arg4 = makeOffsets(first = 0, second = 20),
          ),
          case(
              arg1 = AxisDistribution.SpaceBetween,
              arg2 = 110,
              arg3 = makeSingleChildSizes(),
              arg4 = makeSingleChildOffsets(),
          ),
          case(
              arg1 = AxisDistribution.SpaceBetween,
              arg2 = 110,
              arg3 = makeEqualChildSizes(),
              arg4 = makeEqualChildOffsets(),
          ),
          case(
              arg1 = AxisDistribution.SpaceBetween,
              arg2 = 110,
              arg3 = emptyList(),
              arg4 = emptyList(),
          ),
      ) { distribution, space, sizes, expected ->
          shouldReturnTest(expected) {
              distribution.getOffsets(space, sizes)
          }
      }
  })
  ```
- [x] 2. Минимальный код: положение и распределение.
  Файл `container/arrangement/alignment/AxisAlignment.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  internal enum class AxisAlignment {
      Start,
      Center,
      End,
      ;

      fun getOffset(space: Int, size: Int): Int {
          return when (this) {
              Start -> 0
              Center -> (space - size) / 2
              End -> space - size
          }
      }
  }
  ```
  Файл `container/arrangement/distribution/AxisDistribution.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.distribution

  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment

  internal sealed interface AxisDistribution {

      val gap: Int

      fun getOffsets(space: Int, sizes: List<Int>): List<Int>

      data class Packed(
          override val gap: Int,
          val position: AxisAlignment,
      ) : AxisDistribution {

          override fun getOffsets(space: Int, sizes: List<Int>): List<Int> {
              val occupied = sizes.sum() + gap * (sizes.size - 1)
              val start = position.getOffset(space, size = occupied)
              return List(sizes.size) { index ->
                  val previous = sizes.take(index)
                  start + previous.sum() + gap * index
              }
          }
      }

      data object SpaceBetween : AxisDistribution {

          override val gap: Int = 0

          override fun getOffsets(space: Int, sizes: List<Int>): List<Int> {
              val free = (space - sizes.sum()).coerceAtLeast(minimumValue = 0)
              val gapCount = (sizes.size - 1).coerceAtLeast(minimumValue = 1)
              return List(sizes.size) { index ->
                  val previous = sizes.take(index)
                  // Делится накопленное место, а не один промежуток: иначе остаток от деления сдвинул бы последний от
                  // края.
                  previous.sum() + free * index / gapCount
              }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*AxisAlignmentSpec*' --tests '*AxisDistributionSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 4: деление места между `fill`
- Создать: `container/arrangement/CreateFillSizes.kt` — размеры `fill`
- Создать: `containerTest/arrangement/CreateFillSizesSpec.kt`, `CreateFillSizesSpecData.kt` — `min`, `max`, остаток

- [x] 1. Тест: поровну, `min`, `max`, остаток, места нет.
  Файл `containerTest/arrangement/CreateFillSizesSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.Constraints

  fun makeFreeBounds(): IntRange {
      return 0..Constraints.Infinity
  }

  fun makeMinBounds(min: Int): IntRange {
      return min..Constraints.Infinity
  }

  fun makeMaxBounds(max: Int): IntRange {
      return 0..max
  }

  fun makeThreeFreeBounds(): List<IntRange> {
      return listOf(
          makeFreeBounds(),
          makeFreeBounds(),
          makeFreeBounds(),
      )
  }

  fun makeTwoFillSizes(first: Int, second: Int): List<Int> {
      return listOf(first, second)
  }

  fun makeThreeFillSizes(
      first: Int,
      second: Int,
      third: Int,
  ): List<Int> {
      return listOf(
          first,
          second,
          third,
      )
  }
  ```
  Файл `containerTest/arrangement/CreateFillSizesSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class CreateFillSizesSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "${case.arg1}, место ${case.arg2}" },
          case(
              arg1 = "поровну",
              arg2 = 300,
              arg3 = listOf(makeFreeBounds(), makeFreeBounds()),
              arg4 = makeTwoFillSizes(first = 150, second = 150),
          ),
          case(
              arg1 = "max первого — остальное второму",
              arg2 = 300,
              arg3 = listOf(makeMaxBounds(max = 64), makeFreeBounds()),
              arg4 = makeTwoFillSizes(first = 64, second = 236),
          ),
          case(
              arg1 = "min первого — остальное второму",
              arg2 = 300,
              arg3 = listOf(makeMinBounds(min = 200), makeFreeBounds()),
              arg4 = makeTwoFillSizes(first = 200, second = 100),
          ),
          case(
              arg1 = "max у обоих — место остаётся",
              arg2 = 300,
              arg3 = listOf(makeMaxBounds(max = 64), makeMaxBounds(max = 64)),
              arg4 = makeTwoFillSizes(first = 64, second = 64),
          ),
          case(
              arg1 = "min не помещаются",
              arg2 = 300,
              arg3 = listOf(makeMinBounds(min = 200), makeMinBounds(min = 200)),
              arg4 = makeTwoFillSizes(first = 200, second = 200),
          ),
          case(
              arg1 = "остаток от деления — первым",
              arg2 = 101,
              arg3 = makeThreeFreeBounds(),
              arg4 = makeThreeFillSizes(
                  first = 34,
                  second = 34,
                  third = 33,
              ),
          ),
          case(
              arg1 = "места нет",
              arg2 = -20,
              arg3 = listOf(makeFreeBounds(), makeFreeBounds()),
              arg4 = makeTwoFillSizes(first = 0, second = 0),
          ),
      ) { _, space, bounds, expected ->
          shouldReturnTest(expected) {
              createFillSizes(space, bounds)
          }
      }
  })
  ```
- [x] 2. Минимальный код: наибольшая общая доля и остаток по пикселю. Файл `container/arrangement/CreateFillSizes.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  // Место, которое ребёнок fill не взял из-за max, получают остальные.
  internal fun createFillSizes(space: Int, bounds: List<IntRange>): List<Int> {
      val share = findFillShare(space, bounds)
      val sizes = bounds.map { range -> share.coerceIn(range) }
      val remainder = (space - sizes.sum()).coerceAtLeast(minimumValue = 0)
      // Остаток от деления — по пикселю первым из тех, кто ещё может вырасти: иначе у края останется щель.
      val growing = bounds.indices
          .filter { index -> share in bounds[index] && share < bounds[index].last }
          .take(remainder)
      return sizes.mapIndexed { index, size -> if (index in growing) size + 1 else size }
  }

  // Наибольшая доля, при которой дети помещаются. С ростом доли сумма размеров не убывает, поэтому подходит деление
  // пополам.
  private fun findFillShare(space: Int, bounds: List<IntRange>): Int {
      var low = 0
      var high = space.coerceAtLeast(minimumValue = 0)
      while (low < high) {
          val middle = high - (high - low) / 2
          val occupied = bounds.sumOf { range -> middle.coerceIn(range) }
          if (occupied <= space) {
              low = middle
          } else {
              high = middle - 1
          }
      }
      return low
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*CreateFillSizesSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 5: модели `arrangement` переводятся в `LinearArrangement`
- Создать: `container/arrangement/LinearArrangement.kt` — раскладка строками
- Создать: `container/arrangement/alignment/ContainerHorizontalAlignmentExt.kt`, `ContainerVerticalAlignmentExt.kt`, `ContainerRowAlignmentExt.kt` — выравнивание
- Создать: `container/arrangement/distribution/ContainerHorizontalDistributionExt.kt`, `ContainerVerticalDistributionExt.kt`, `ContainerLineDistributionExt.kt` — распределение
- Создать: `container/arrangement/ContainerArrangementExt.kt` — четыре раскладки, ширина по детям
- Создать: `containerTest/arrangement/ContainerArrangementExtSpec.kt`, `ContainerArrangementExtSpecData.kt` — перевод моделей, ширина по детям

- [x] 1. Тест: четыре раскладки, все значения выравнивания, ширина по детям.
  Файл `containerTest/arrangement/ContainerArrangementExtSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
  import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
  import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
  import io.github.nakulov.uidesign.foundation.spacing.Spacing

  private const val NARROW_CHILD = 20
  private const val WIDE_CHILD = 30

  fun makeChildWidths(): List<Int> {
      return listOf(NARROW_CHILD, WIDE_CHILD)
  }

  fun makePackedRow(): ContainerArrangement {
      return ContainerArrangement.Horizontal(alignment = ContainerRowAlignment.Top, distribution = makePackedHorizontal())
  }

  fun makePackedWrapRow(): ContainerArrangement {
      return ContainerArrangement.HorizontalWrap(
          alignment = ContainerRowAlignment.Top,
          distribution = makePackedHorizontal(),
          lineDistribution = ContainerLineDistribution.SpaceBetween,
      )
  }

  fun makePackedColumn(): ContainerArrangement {
      return ContainerArrangement.Vertical(
          alignment = ContainerHorizontalAlignment.Start,
          distribution = makePackedVertical(),
      )
  }

  fun makePackedWrapColumn(): ContainerArrangement {
      return ContainerArrangement.VerticalWrap(
          alignment = ContainerHorizontalAlignment.Start,
          distribution = makePackedVertical(),
          lineDistribution = ContainerLineDistribution.SpaceBetween,
      )
  }

  fun makeCenterOverlay(): ContainerArrangement {
      return ContainerArrangement.Overlay(
          horizontal = ContainerHorizontalAlignment.Center,
          vertical = ContainerVerticalAlignment.Center,
      )
  }

  private fun makePackedHorizontal(): ContainerHorizontalDistribution {
      return ContainerHorizontalDistribution.Packed(gap = Spacing.S, position = ContainerHorizontalAlignment.Start)
  }

  private fun makePackedVertical(): ContainerVerticalDistribution {
      return ContainerVerticalDistribution.Packed(gap = Spacing.S, position = ContainerVerticalAlignment.Top)
  }
  ```
  Файл `containerTest/arrangement/ContainerArrangementExtSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Density
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
  import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
  import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import io.kotest.core.spec.style.BehaviorSpec

  class ContainerArrangementExtSpec : BehaviorSpec({
      val density = Density(density = 2f)

      withGivens(
          nameFn = { case -> "horizontal, выравнивание: ${case.arg1}" },
          case(
              arg1 = ContainerRowAlignment.Top,
              arg2 = AxisAlignment.Start,
              arg3 = false,
          ),
          case(
              arg1 = ContainerRowAlignment.Center,
              arg2 = AxisAlignment.Center,
              arg3 = false,
          ),
          case(
              arg1 = ContainerRowAlignment.Bottom,
              arg2 = AxisAlignment.End,
              arg3 = false,
          ),
          case(
              arg1 = ContainerRowAlignment.Baseline,
              arg2 = AxisAlignment.Start,
              arg3 = true,
          ),
      ) { rowAlignment, alignment, isBaseline ->
          shouldReturnTest(
              expected = LinearArrangement(
                  orientation = Orientation.Horizontal,
                  isWrap = false,
                  isBaseline = isBaseline,
                  alignment = alignment,
                  distribution = AxisDistribution.SpaceBetween,
                  lineDistribution = AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start),
              ),
          ) {
              ContainerArrangement.Horizontal(
                  alignment = rowAlignment,
                  distribution = ContainerHorizontalDistribution.SpaceBetween,
              ).toLinearArrangement(density)
          }
      }

      withGivens(
          nameFn = { case -> "vertical, положение группы: ${case.arg1}" },
          case(arg1 = ContainerVerticalAlignment.Top, arg2 = AxisAlignment.Start),
          case(arg1 = ContainerVerticalAlignment.Center, arg2 = AxisAlignment.Center),
          case(arg1 = ContainerVerticalAlignment.Bottom, arg2 = AxisAlignment.End),
      ) { verticalPosition, position ->
          shouldReturnTest(
              expected = LinearArrangement(
                  orientation = Orientation.Vertical,
                  isWrap = false,
                  isBaseline = false,
                  alignment = AxisAlignment.Center,
                  distribution = AxisDistribution.Packed(gap = 16, position = position),
                  lineDistribution = AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start),
              ),
          ) {
              ContainerArrangement.Vertical(
                  alignment = ContainerHorizontalAlignment.Center,
                  distribution = ContainerVerticalDistribution.Packed(gap = Spacing.S, position = verticalPosition),
              ).toLinearArrangement(density)
          }
      }

      shouldReturnTest(
          expected = LinearArrangement(
              orientation = Orientation.Horizontal,
              isWrap = true,
              isBaseline = false,
              alignment = AxisAlignment.End,
              distribution = AxisDistribution.Packed(gap = 16, position = AxisAlignment.Start),
              lineDistribution = AxisDistribution.Packed(gap = 8, position = AxisAlignment.End),
          ),
          options = TestOptions(name = "horizontalWrap: положение строк — из alignment"),
      ) {
          ContainerArrangement.HorizontalWrap(
              alignment = ContainerRowAlignment.Bottom,
              distribution = ContainerHorizontalDistribution.Packed(
                  gap = Spacing.S,
                  position = ContainerHorizontalAlignment.Start,
              ),
              lineDistribution = ContainerLineDistribution.Packed(gap = Spacing.Xs),
          ).toLinearArrangement(density)
      }

      shouldReturnTest(
          expected = LinearArrangement(
              orientation = Orientation.Vertical,
              isWrap = true,
              isBaseline = false,
              alignment = AxisAlignment.End,
              distribution = AxisDistribution.SpaceBetween,
              lineDistribution = AxisDistribution.SpaceBetween,
          ),
          options = TestOptions(name = "verticalWrap: spaceBetween в колонках и между ними"),
      ) {
          ContainerArrangement.VerticalWrap(
              alignment = ContainerHorizontalAlignment.End,
              distribution = ContainerVerticalDistribution.SpaceBetween,
              lineDistribution = ContainerLineDistribution.SpaceBetween,
          ).toLinearArrangement(density)
      }

      withGivens(
          nameFn = { case -> "ширина по детям ${case.arg2}: ${case.arg1}" },
          case(
              arg1 = makePackedRow(),
              arg2 = makeChildWidths(),
              arg3 = 66,
          ),
          case(
              arg1 = makePackedRow(),
              arg2 = emptyList(),
              arg3 = 0,
          ),
          case(
              arg1 = makePackedWrapRow(),
              arg2 = makeChildWidths(),
              arg3 = 66,
          ),
          case(
              arg1 = makePackedColumn(),
              arg2 = makeChildWidths(),
              arg3 = 30,
          ),
          case(
              arg1 = makePackedColumn(),
              arg2 = emptyList(),
              arg3 = 0,
          ),
          case(
              arg1 = makePackedWrapColumn(),
              arg2 = makeChildWidths(),
              arg3 = 30,
          ),
          case(
              arg1 = makeCenterOverlay(),
              arg2 = makeChildWidths(),
              arg3 = 30,
          ),
      ) { arrangement, widths, expected ->
          shouldReturnTest(expected) {
              arrangement.getContentWidth(widths, density)
          }
      }
  })
  ```
- [x] 2. Минимальный код: перевод моделей.
  Файл `container/arrangement/LinearArrangement.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.gestures.Orientation
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution

  internal data class LinearArrangement(
      val orientation: Orientation,
      val isWrap: Boolean,
      val isBaseline: Boolean,
      val alignment: AxisAlignment,
      val distribution: AxisDistribution,
      val lineDistribution: AxisDistribution,
  )
  ```
  Файл `container/arrangement/alignment/ContainerHorizontalAlignmentExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment

  internal fun ContainerHorizontalAlignment.toAxisAlignment(): AxisAlignment {
      return when (this) {
          ContainerHorizontalAlignment.Start -> AxisAlignment.Start
          ContainerHorizontalAlignment.Center -> AxisAlignment.Center
          ContainerHorizontalAlignment.End -> AxisAlignment.End
      }
  }
  ```
  Файл `container/arrangement/alignment/ContainerVerticalAlignmentExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment

  internal fun ContainerVerticalAlignment.toAxisAlignment(): AxisAlignment {
      return when (this) {
          ContainerVerticalAlignment.Top -> AxisAlignment.Start
          ContainerVerticalAlignment.Center -> AxisAlignment.Center
          ContainerVerticalAlignment.Bottom -> AxisAlignment.End
      }
  }
  ```
  Файл `container/arrangement/alignment/ContainerRowAlignmentExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment

  internal fun ContainerRowAlignment.toAxisAlignment(): AxisAlignment {
      return when (this) {
          // При baseline дети стоят по линии текста, а строки прижаты к верху.
          ContainerRowAlignment.Top, ContainerRowAlignment.Baseline -> AxisAlignment.Start

          ContainerRowAlignment.Center -> AxisAlignment.Center

          ContainerRowAlignment.Bottom -> AxisAlignment.End
      }
  }
  ```
  Файл `container/arrangement/distribution/ContainerHorizontalDistributionExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.distribution

  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.toAxisAlignment
  import io.github.nakulov.uidesign.compose.core.spacing.toPx

  internal fun ContainerHorizontalDistribution.toAxisDistribution(density: Density): AxisDistribution {
      return when (this) {
          ContainerHorizontalDistribution.SpaceBetween -> AxisDistribution.SpaceBetween

          is ContainerHorizontalDistribution.Packed -> AxisDistribution.Packed(
              gap = gap.toPx(density),
              position = position.toAxisAlignment(),
          )
      }
  }
  ```
  Файл `container/arrangement/distribution/ContainerVerticalDistributionExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.distribution

  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.toAxisAlignment
  import io.github.nakulov.uidesign.compose.core.spacing.toPx

  internal fun ContainerVerticalDistribution.toAxisDistribution(density: Density): AxisDistribution {
      return when (this) {
          ContainerVerticalDistribution.SpaceBetween -> AxisDistribution.SpaceBetween

          is ContainerVerticalDistribution.Packed -> AxisDistribution.Packed(
              gap = gap.toPx(density),
              position = position.toAxisAlignment(),
          )
      }
  }
  ```
  Файл `container/arrangement/distribution/ContainerLineDistributionExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.distribution

  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.core.spacing.toPx

  // Положение группы строк задаёт alignment контейнера: своего у распределения строк нет.
  internal fun ContainerLineDistribution.toAxisDistribution(
      alignment: AxisAlignment,
      density: Density,
  ): AxisDistribution {
      return when (this) {
          ContainerLineDistribution.SpaceBetween -> AxisDistribution.SpaceBetween
          is ContainerLineDistribution.Packed -> AxisDistribution.Packed(gap = gap.toPx(density), position = alignment)
      }
  }
  ```
  Файл `container/arrangement/ContainerArrangementExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.toAxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.toAxisDistribution

  internal fun ContainerArrangement.Horizontal.toLinearArrangement(density: Density): LinearArrangement {
      return createSingleLineArrangement(
          orientation = Orientation.Horizontal,
          isBaseline = alignment == ContainerRowAlignment.Baseline,
          alignment = alignment.toAxisAlignment(),
          distribution = distribution.toAxisDistribution(density),
      )
  }

  internal fun ContainerArrangement.Vertical.toLinearArrangement(density: Density): LinearArrangement {
      return createSingleLineArrangement(
          orientation = Orientation.Vertical,
          isBaseline = false,
          alignment = alignment.toAxisAlignment(),
          distribution = distribution.toAxisDistribution(density),
      )
  }

  internal fun ContainerArrangement.HorizontalWrap.toLinearArrangement(density: Density): LinearArrangement {
      return LinearArrangement(
          orientation = Orientation.Horizontal,
          isWrap = true,
          isBaseline = alignment == ContainerRowAlignment.Baseline,
          alignment = alignment.toAxisAlignment(),
          distribution = distribution.toAxisDistribution(density),
          lineDistribution = lineDistribution.toAxisDistribution(alignment.toAxisAlignment(), density),
      )
  }

  internal fun ContainerArrangement.VerticalWrap.toLinearArrangement(density: Density): LinearArrangement {
      return LinearArrangement(
          orientation = Orientation.Vertical,
          isWrap = true,
          isBaseline = false,
          alignment = alignment.toAxisAlignment(),
          distribution = distribution.toAxisDistribution(density),
          lineDistribution = lineDistribution.toAxisDistribution(alignment.toAxisAlignment(), density),
      )
  }

  // Ширина по ширинам детей, без раскладки. Полная раскладка на каждом уровне вложенности спрашивала бы и измеряла
  // ребёнка заново, и работа удваивалась бы с каждым уровнем.
  internal fun ContainerArrangement.getContentWidth(widths: List<Int>, density: Density): Int {
      return when (this) {
          is ContainerArrangement.Horizontal -> getRowWidth(widths, distribution.toAxisDistribution(density))

          is ContainerArrangement.HorizontalWrap -> getRowWidth(widths, distribution.toAxisDistribution(density))

          is ContainerArrangement.Vertical,
          is ContainerArrangement.VerticalWrap,
          is ContainerArrangement.Overlay,
          -> widths.maxOrNull() ?: 0
      }
  }

  private fun getRowWidth(widths: List<Int>, distribution: AxisDistribution): Int {
      val gapCount = (widths.size - 1).coerceAtLeast(minimumValue = 0)
      return widths.sum() + distribution.gap * gapCount
  }

  // Строка одна и занимает контейнер поперёк целиком, поэтому распределять строки не нужно.
  private fun createSingleLineArrangement(
      orientation: Orientation,
      isBaseline: Boolean,
      alignment: AxisAlignment,
      distribution: AxisDistribution,
  ): LinearArrangement {
      return LinearArrangement(
          orientation = orientation,
          isWrap = false,
          isBaseline = isBaseline,
          alignment = alignment,
          distribution = distribution,
          lineDistribution = AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start),
      )
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*ContainerArrangementExtSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] Модель `arrangement` переводится в числа — проверено спеками
- [x] Крайние случаи обработаны: места не хватает, один ребёнок и ни одного в `spaceBetween`, `min` не помещаются, остаток от деления

## PR 3: место ребёнка считается по размерам его соседей и контейнера
**Объём:** модуль `uidesign-compose-container` — расчёты строки и закрепления на числах; ≈ 15 файлов

### Задача 6: разбиение на строки
- Создать: `container/arrangement/CreateLineRanges.kt` — строки по порядку детей
- Создать: `containerTest/arrangement/CreateLineRangesSpec.kt`, `CreateLineRangesSpecData.kt` — перенос

- [x] 1. Тест: ровно помещается, не хватает пикселя, ребёнок шире строки, место бесконечно, детей нет.
  Файл `containerTest/arrangement/CreateLineRangesSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  private const val SMALL_CHILD = 30
  private const val MEDIUM_CHILD = 40
  private const val LARGE_CHILD = 50
  private const val OVERSIZED_CHILD = 120

  fun makeWrappedSizes(): List<Int> {
      return listOf(
          MEDIUM_CHILD,
          LARGE_CHILD,
          SMALL_CHILD,
      )
  }

  fun makeOversizedSizes(): List<Int> {
      return listOf(
          MEDIUM_CHILD,
          OVERSIZED_CHILD,
          SMALL_CHILD,
      )
  }

  fun makeSeparateRanges(): List<IntRange> {
      return listOf(
          0..0,
          1..1,
          2..2,
      )
  }
  ```
  Файл `containerTest/arrangement/CreateLineRangesSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.Constraints
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class CreateLineRangesSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "место ${case.arg1}, промежуток 10, дети ${case.arg2}" },
          case(
              arg1 = 100,
              arg2 = makeWrappedSizes(),
              arg3 = listOf(0..1, 2..2),
          ),
          case(
              arg1 = 99,
              arg2 = makeWrappedSizes(),
              arg3 = listOf(0..0, 1..2),
          ),
          case(
              arg1 = 100,
              arg2 = makeOversizedSizes(),
              arg3 = makeSeparateRanges(),
          ),
          case(
              arg1 = Constraints.Infinity,
              arg2 = makeWrappedSizes(),
              arg3 = listOf(0..2),
          ),
          case(
              arg1 = 100,
              arg2 = emptyList(),
              arg3 = emptyList(),
          ),
      ) { space, sizes, expected ->
          shouldReturnTest(expected) {
              createLineRanges(
                  space,
                  gap = 10,
                  sizes,
              )
          }
      }
  })
  ```
- [x] 2. Минимальный код: строки по порядку детей. Файл `container/arrangement/CreateLineRanges.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  // Ребёнок длиннее строки занимает её один.
  internal fun createLineRanges(
      space: Int,
      gap: Int,
      sizes: List<Int>,
  ): List<IntRange> {
      val ranges = mutableListOf<IntRange>()
      var first = 0
      var occupied = 0
      sizes.forEachIndexed { index, size ->
          val extended = occupied + gap + size
          if (index == first) {
              occupied = size
          } else if (extended <= space) {
              occupied = extended
          } else {
              ranges += first..<index
              first = index
              occupied = size
          }
      }
      if (sizes.isNotEmpty()) ranges += first..sizes.lastIndex
      return ranges
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*CreateLineRangesSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 7: размер `fill` по остальным детям
- Создать: `container/arrangement/GetStretchedSize.kt` — размер `fill`
- Создать: `containerTest/arrangement/GetStretchedSizeSpec.kt`, `GetStretchedSizeSpecData.kt` — `min`, границы контейнера

- [x] 1. Тест: по самому большому, `min`, в границах контейнера, остальных нет.
  Файл `containerTest/arrangement/GetStretchedSizeSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  private const val SMALL_CHILD = 20

  fun makeMeasuredSizes(large: Int): List<Int> {
      return listOf(SMALL_CHILD, large)
  }
  ```
  Файл `containerTest/arrangement/GetStretchedSizeSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class GetStretchedSizeSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "fill в месте 40..300, min ${case.arg3}: ${case.arg1}" },
          case(
              arg1 = "по самому большому из остальных",
              arg2 = makeMeasuredSizes(large = 80),
              arg3 = 0,
              arg4 = 80,
          ),
          case(
              arg1 = "остальные меньше min",
              arg2 = makeMeasuredSizes(large = 80),
              arg3 = 100,
              arg4 = 100,
          ),
          case(
              arg1 = "остальные меньше контейнера",
              arg2 = makeMeasuredSizes(large = 30),
              arg3 = 0,
              arg4 = 40,
          ),
          case(
              arg1 = "остальные больше места",
              arg2 = makeMeasuredSizes(large = 500),
              arg3 = 0,
              arg4 = 300,
          ),
          case(
              arg1 = "остальных нет",
              arg2 = emptyList(),
              arg3 = 100,
              arg4 = 300,
          ),
      ) { _, sizes, min, expected ->
          shouldReturnTest(expected) {
              getStretchedSize(
                  sizes,
                  min,
                  range = 40..300,
              )
          }
      }
  })
  ```
- [x] 2. Минимальный код: самый большой в границах. Файл `container/arrangement/GetStretchedSize.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  // Размер ребёнка fill — по самому большому из остальных, но не меньше min. Опереться не на кого — всё доступное место.
  internal fun getStretchedSize(
      sizes: List<Int>,
      min: Int,
      range: IntRange,
  ): Int {
      return sizes.maxOrNull()
          ?.coerceAtLeast(min)
          ?.coerceIn(range) ?: range.last
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*GetStretchedSizeSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 8: общая базовая линия
- Создать: `container/arrangement/alignment/BaselineAlignment.kt` — высота строки и место ребёнка по линии
- Создать: `containerTest/arrangement/alignment/BaselineAlignmentSpec.kt`, `BaselineAlignmentSpecData.kt` — линия на числах

- [x] 1. Тест: текст с заголовком, текст с картинкой, детей нет.
  Файл `containerTest/arrangement/alignment/BaselineAlignmentSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  private const val TEXT_SIZE = 20
  private const val TEXT_BASELINE = 15
  private const val TITLE_SIZE = 40
  private const val TITLE_BASELINE = 18

  internal fun makeTitleAlignment(): BaselineAlignment {
      return BaselineAlignment(sizes = listOf(TEXT_SIZE, TITLE_SIZE), baselines = listOf(TEXT_BASELINE, TITLE_BASELINE))
  }

  // Ребёнок без текста стоит на линии нижним краем, поэтому его линия равна высоте.
  internal fun makeImageAlignment(): BaselineAlignment {
      return BaselineAlignment(sizes = listOf(TEXT_SIZE, TITLE_SIZE), baselines = listOf(TEXT_BASELINE, TITLE_SIZE))
  }

  internal fun makeEmptyAlignment(): BaselineAlignment {
      return BaselineAlignment(sizes = emptyList(), baselines = emptyList())
  }
  ```
  Файл `containerTest/arrangement/alignment/BaselineAlignmentSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.style.BehaviorSpec

  class BaselineAlignmentSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "высота строки: ${case.arg1}" },
          case(
              arg1 = "подпись и заголовок",
              arg2 = makeTitleAlignment(),
              arg3 = 40,
          ),
          case(
              arg1 = "подпись под линией картинки",
              arg2 = makeImageAlignment(),
              arg3 = 45,
          ),
          case(
              arg1 = "детей нет",
              arg2 = makeEmptyAlignment(),
              arg3 = 0,
          ),
      ) { _, alignment, expected ->
          shouldReturnTest(expected) {
              alignment.getSize()
          }
      }

      withGivens(
          nameFn = { case -> "отступ подписи с линией 15: ${case.arg1}" },
          case(
              arg1 = "рядом заголовок с линией 18",
              arg2 = makeTitleAlignment(),
              arg3 = 3,
          ),
          case(
              arg1 = "рядом картинка высотой 40",
              arg2 = makeImageAlignment(),
              arg3 = 25,
          ),
      ) { _, alignment, expected ->
          shouldReturnTest(expected) {
              alignment.getOffset(baseline = 15)
          }
      }
  })
  ```
- [x] 2. Минимальный код: линия по самой высокой части над ней. Файл `container/arrangement/alignment/BaselineAlignment.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.alignment

  internal class BaselineAlignment(
      private val sizes: List<Int>,
      private val baselines: List<Int>,
  ) {

      // Самая высокая часть над базовой линией: на этом расстоянии от начала строки проходит общая линия.
      private val ascent: Int = baselines.maxOrNull() ?: 0

      fun getSize(): Int {
          return sizes.indices
              .maxOfOrNull { index -> ascent + sizes[index] - baselines[index] } ?: 0
      }

      fun getOffset(baseline: Int): Int {
          return ascent - baseline
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*BaselineAlignmentSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 9: место закреплённого ребёнка
- Создать: `container/position/AxisPin.kt` — закрепление по одной оси
- Создать: `container/position/LayoutPinHorizontalExt.kt`, `LayoutPinVerticalExt.kt` — перевод закрепления
- Создать: `container/position/PinnedArea.kt` — размер и место в области
- Создать: `containerTest/position/PinnedAreaSpec.kt`, `PinnedAreaSpecData.kt` — стороны, центр, растяжение

- [x] 1. Тест: стороны, центр, растяжение, `min` и ребёнок больше области, область от края.
  Файл `containerTest/position/PinnedAreaSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.github.nakulov.uidesign.foundation.spacing.Spacing

  // Содержимое 100 × 50, при плотности 2 отступ 4 — 8 пикселей.
  internal fun makeContentArea(): PinnedArea {
      return PinnedArea(
          horizontal = 0..100,
          vertical = 0..50,
          density = Density(density = 2f),
      )
  }

  // То же содержимое с отступами контейнера 10 по горизонтали и 6 по вертикали.
  internal fun makeEdgeArea(): PinnedArea {
      return PinnedArea(
          horizontal = -10..110,
          vertical = -6..56,
          density = Density(density = 2f),
      )
  }

  fun makeStartPin(): LayoutPosition.Pinned {
      return LayoutPosition.Pinned(
          horizontal = LayoutPinHorizontal.Start(offset = Spacing.Xs),
          vertical = LayoutPinVertical.Top(offset = Spacing.Xs2),
      )
  }

  fun makeCenterPin(): LayoutPosition.Pinned {
      return LayoutPosition.Pinned(
          horizontal = LayoutPinHorizontal.Center(offset = Spacing.Xs),
          vertical = LayoutPinVertical.Center(offset = Spacing.Xs2),
      )
  }

  fun makeEndPin(): LayoutPosition.Pinned {
      return LayoutPosition.Pinned(
          horizontal = LayoutPinHorizontal.End(offset = Spacing.Xs),
          vertical = LayoutPinVertical.Bottom(offset = Spacing.Xs2),
      )
  }

  fun makeStretchPin(): LayoutPosition.Pinned {
      return LayoutPosition.Pinned(
          horizontal = LayoutPinHorizontal.Stretch(start = Spacing.Xs, end = Spacing.S),
          vertical = LayoutPinVertical.Stretch(top = Spacing.Xs2, bottom = Spacing.S),
      )
  }

  fun makeWideStretchPin(): LayoutPosition.Pinned {
      return LayoutPosition.Pinned(
          horizontal = LayoutPinHorizontal.Stretch(start = Spacing.Xl3, end = Spacing.Xl3),
          vertical = LayoutPinVertical.Stretch(top = Spacing.Xl3, bottom = Spacing.Xl3),
      )
  }

  fun makeMinLayout(): Layout {
      return Layout(
          width = LayoutDimension(sizing = LayoutSizing.Hug, min = Size.Xl3),
          height = LayoutDimension(sizing = LayoutSizing.Hug),
      )
  }

  fun makeMaxLayout(): Layout {
      return Layout(
          width = LayoutDimension(sizing = LayoutSizing.Hug, max = Size.S),
          height = LayoutDimension(sizing = LayoutSizing.Hug),
      )
  }
  ```
  Файл `containerTest/position/PinnedAreaSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.compose.core.layout.makeSquare
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.kotest.core.spec.style.BehaviorSpec

  class PinnedAreaSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "размер в области 100 × 50: ${case.arg1}" },
          case(
              arg1 = "по содержимому — не больше области",
              arg2 = Layout.hug,
              arg3 = makeEndPin(),
              arg4 = Constraints(maxWidth = 100, maxHeight = 50),
          ),
          case(
              arg1 = "по содержимому, min больше области",
              arg2 = makeMinLayout(),
              arg3 = makeEndPin(),
              arg4 = Constraints(maxWidth = 128, maxHeight = 50),
          ),
          case(
              arg1 = "растянут между сторонами",
              arg2 = Layout.hug,
              arg3 = makeStretchPin(),
              arg4 = Constraints.fixed(width = 76, height = 30),
          ),
          case(
              arg1 = "растянут, смещения больше области",
              arg2 = Layout.hug,
              arg3 = makeWideStretchPin(),
              arg4 = Constraints.fixed(width = 0, height = 0),
          ),
          case(
              arg1 = "растянут, max меньше места",
              arg2 = makeMaxLayout(),
              arg3 = makeStretchPin(),
              arg4 = Constraints.fixed(width = 48, height = 30),
          ),
          case(
              arg1 = "заданный размер не ограничен",
              arg2 = Layout.makeSquare(Size.Xl3),
              arg3 = makeStretchPin(),
              arg4 = Constraints(),
          ),
      ) { _, layout, pinned, expected ->
          shouldReturnTest(expected) {
              makeContentArea().getConstraints(layout, pinned)
          }
      }

      withGivens(
          nameFn = { case -> "место ${case.arg1}, размер ${case.arg4}" },
          case(
              arg1 = "у начала содержимого",
              arg2 = makeContentArea(),
              arg3 = makeStartPin(),
              arg4 = IntSize(width = 20, height = 10),
              arg5 = IntOffset(x = 8, y = 4),
          ),
          case(
              arg1 = "по центру содержимого",
              arg2 = makeContentArea(),
              arg3 = makeCenterPin(),
              arg4 = IntSize(width = 20, height = 10),
              arg5 = IntOffset(x = 48, y = 24),
          ),
          case(
              arg1 = "у конца содержимого",
              arg2 = makeContentArea(),
              arg3 = makeEndPin(),
              arg4 = IntSize(width = 20, height = 10),
              arg5 = IntOffset(x = 72, y = 36),
          ),
          case(
              arg1 = "между сторонами содержимого",
              arg2 = makeContentArea(),
              arg3 = makeStretchPin(),
              arg4 = IntSize(width = 76, height = 30),
              arg5 = IntOffset(x = 8, y = 4),
          ),
          case(
              arg1 = "у конца содержимого, выходит с незакреплённой стороны",
              arg2 = makeContentArea(),
              arg3 = makeEndPin(),
              arg4 = IntSize(width = 120, height = 10),
              arg5 = IntOffset(x = -28, y = 36),
          ),
          case(
              arg1 = "у начального края контейнера",
              arg2 = makeEdgeArea(),
              arg3 = makeStartPin(),
              arg4 = IntSize(width = 20, height = 10),
              arg5 = IntOffset(x = -2, y = -2),
          ),
          case(
              arg1 = "у конечного края контейнера",
              arg2 = makeEdgeArea(),
              arg3 = makeEndPin(),
              arg4 = IntSize(width = 20, height = 10),
              arg5 = IntOffset(x = 82, y = 42),
          ),
      ) { _, area, pinned, size, expected ->
          shouldReturnTest(expected) {
              area.getOffset(pinned, size)
          }
      }
  })
  ```
- [x] 2. Минимальный код: закрепление по оси и область.
  Файл `container/position/AxisPin.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  internal sealed interface AxisPin {

      fun getOffset(area: IntRange, size: Int): Int

      data class Start(
          val offset: Int,
      ) : AxisPin {

          override fun getOffset(area: IntRange, size: Int): Int {
              return area.first + offset
          }
      }

      data class Center(
          val offset: Int,
      ) : AxisPin {

          override fun getOffset(area: IntRange, size: Int): Int {
              return area.first + (area.last - area.first - size) / 2 + offset
          }
      }

      data class End(
          val offset: Int,
      ) : AxisPin {

          override fun getOffset(area: IntRange, size: Int): Int {
              return area.last - size - offset
          }
      }

      data class Stretch(
          val start: Int,
          val end: Int,
      ) : AxisPin {

          override fun getOffset(area: IntRange, size: Int): Int {
              return area.first + start
          }

          fun getSize(area: IntRange): Int {
              return (area.last - area.first - start - end).coerceAtLeast(minimumValue = 0)
          }
      }
  }
  ```
  Файл `container/position/LayoutPinHorizontalExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.compose.core.spacing.toPx
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal

  internal fun LayoutPinHorizontal.toAxisPin(density: Density): AxisPin {
      return when (this) {
          is LayoutPinHorizontal.Start -> AxisPin.Start(offset = offset.toPx(density))
          is LayoutPinHorizontal.Center -> AxisPin.Center(offset = offset.toPx(density))
          is LayoutPinHorizontal.End -> AxisPin.End(offset = offset.toPx(density))
          is LayoutPinHorizontal.Stretch -> AxisPin.Stretch(start = start.toPx(density), end = end.toPx(density))
      }
  }
  ```
  Файл `container/position/LayoutPinVerticalExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.compose.core.spacing.toPx
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical

  internal fun LayoutPinVertical.toAxisPin(density: Density): AxisPin {
      return when (this) {
          is LayoutPinVertical.Top -> AxisPin.Start(offset = offset.toPx(density))
          is LayoutPinVertical.Center -> AxisPin.Center(offset = offset.toPx(density))
          is LayoutPinVertical.Bottom -> AxisPin.End(offset = offset.toPx(density))
          is LayoutPinVertical.Stretch -> AxisPin.Stretch(start = top.toPx(density), end = bottom.toPx(density))
      }
  }
  ```
  Файл `container/position/PinnedArea.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
  import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition

  // Ноль — начало содержимого контейнера, поэтому у области от края начало отрицательное. Горизонталь отсчитывается от
  // начальной стороны: при письме справа налево — от правой.
  internal class PinnedArea(
      private val horizontal: IntRange,
      private val vertical: IntRange,
      private val density: Density,
  ) {

      fun getConstraints(layout: Layout, pinned: LayoutPosition.Pinned): Constraints {
          val horizontalPin = pinned.horizontal
              .toAxisPin(density)
          val verticalPin = pinned.vertical
              .toAxisPin(density)
          val width = getSizeRange(
              layout.width,
              horizontalPin,
              horizontal,
          )
          val height = getSizeRange(
              layout.height,
              verticalPin,
              vertical,
          )
          return Constraints(
              minWidth = width.first,
              maxWidth = width.last,
              minHeight = height.first,
              maxHeight = height.last,
          )
      }

      fun getOffset(pinned: LayoutPosition.Pinned, size: IntSize): IntOffset {
          return IntOffset(
              x = pinned.horizontal
                  .toAxisPin(density)
                  .getOffset(horizontal, size.width),
              y = pinned.vertical
                  .toAxisPin(density)
                  .getOffset(vertical, size.height),
          )
      }

      private fun getSizeRange(
          dimension: LayoutDimension,
          pin: AxisPin,
          area: IntRange,
      ): IntRange {
          // Fixed местом не ограничен: иначе он сжался бы до размера контейнера.
          if (dimension.toFixedPx(density) != null) return 0..Constraints.Infinity
          val bounds = dimension.toPxBounds(density)
          // min больше области — ребёнок выходит за её край, как и в потоке.
          if (pin !is AxisPin.Stretch) return 0..maxOf(area.last - area.first, bounds.first)
          val size = pin.getSize(area)
              .coerceIn(bounds)
          return size..size
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*PinnedAreaSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] Место ребёнка считается по размерам соседей и контейнера — проверено спеками
- [x] Крайние случаи обработаны: ребёнок длиннее строки, `min` больше соседей и области, смещения больше области, детей нет

## PR 4: дети располагаются по модели `arrangement`
**Объём:** модуль `uidesign-compose-container` — измерение детей, пять раскладок, `pinned`; ≈ 16 файлов

### Задача 10: раскладка детей
- Создать: `container/arrangement/measuring/ContainerChild.kt` — измеряемый ребёнок
- Создать: `container/arrangement/linear/LinearChild.kt` — ребёнок относительно оси раскладки
- Создать: `container/arrangement/linear/LinearLine.kt` — одна строка детей
- Создать: `container/arrangement/measuring/ContainerMeasurer.kt` — общий вид раскладки
- Создать: `container/arrangement/linear/LinearMeasurer.kt` — раскладка строками
- Создать: `container/arrangement/overlay/OverlayMeasurer.kt` — наложение
- Изменить: `container/arrangement/ContainerArrangementExt.kt:12` — `createMeasurer`
- Создать: `container/position/CreateEdgeArea.kt` — область закрепления от края
- Создать: `container/arrangement/ContainerMeasurePolicy.kt` — раскладка целиком, ответ о ширине
- Создать: `containerTest/arrangement/measuring/ContainerChildSpecData.kt`, `containerTest/arrangement/MeasuredContainer.kt` — подменные дети и их места
- Создать: `containerTest/arrangement/linear/LinearMeasurerSpec.kt`, `LinearMeasurerSpecData.kt` — строки, колонки, перенос, `baseline`
- Создать: `containerTest/arrangement/overlay/OverlayMeasurerSpec.kt`, `OverlayMeasurerSpecData.kt` — наложение
- Создать: `containerTest/arrangement/ContainerMeasurePolicySpec.kt`, `ContainerMeasurePolicySpecData.kt` — `pinned`, ребёнок без `modifier`, детей нет
- Создать: `containerDesktopTest/arrangement/SceneChild.kt`, `SceneChildSpecData.kt`, `ContainerScene.kt` — сцена
- Создать: `containerDesktopTest/arrangement/linear/LinearMeasurerSceneSpec.kt`, `LinearMeasurerSceneSpecData.kt` — ленивый список, прокрутка
- Создать: `containerDesktopTest/arrangement/ContainerMeasurePolicySceneSpec.kt`, `ContainerMeasurePolicySceneSpecData.kt` — письмо справа налево, вложенный контейнер

Список — после правок PR #67: код в шагах ниже — до переноса по пакетам и до подменных детей.

Задача не делится: тесты раскладок вызывают настоящий `ContainerMeasurePolicy`, а он собирается только со всеми пятью раскладками.

- [x] 1. Тест: раскладки на сцене 300 × 300.
  Файл `containerDesktopTest/arrangement/SceneChild.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.uidesign.core.layout.Layout

  class SceneChild(
      val layout: Layout,
      val contentConsumer: @Composable (Modifier) -> Unit,
  )
  ```
  Файл `containerDesktopTest/arrangement/ContainerScene.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.layout.Box
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.ui.ImageComposeScene
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.layout.LayoutCoordinates
  import androidx.compose.ui.layout.layoutId
  import androidx.compose.ui.layout.onGloballyPositioned
  import androidx.compose.ui.layout.positionInRoot
  import androidx.compose.ui.platform.LocalLayoutDirection
  import androidx.compose.ui.unit.IntRect
  import androidx.compose.ui.unit.LayoutDirection
  import androidx.compose.ui.unit.round
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.compose.core.layout.makeLayout
  import io.github.nakulov.uidesign.compose.core.padding.makePadding
  import io.github.nakulov.uidesign.compose.core.padding.toPaddingValues
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.padding.Padding
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import androidx.compose.ui.layout.Layout as ComposeLayout

  private const val SCENE_SIZE = 300

  // Исключение KT-TEST-6: Compose отдаёт места детей только обратным вызовом после раскладки. Функция собирает их в
  // список, который сравнивается с ожидаемым целиком.
  class ContainerScene(
      private val arrangement: ContainerArrangement,
      private val layout: Layout = Layout.hug,
      private val padding: Padding = Padding.All(value = Spacing.Zero),
      private val layoutDirection: LayoutDirection = LayoutDirection.Ltr,
      private val parentModifier: Modifier = Modifier,
  ) {

      // Место контейнера, затем места детей по порядку — в сцене 300 × 300, один dp — один пиксель.
      fun getBounds(children: List<SceneChild>): List<IntRect> {
          val bounds = MutableList(children.size + 1) { IntRect.Zero }
          val scene = ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
              CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                  Box(parentModifier) {
                      Container(children) { index, place -> bounds[index] = getBounds(place) }
                  }
              }
          }
          scene.render()
          scene.close()
          return bounds
      }

      @Composable
      private fun Container(children: List<SceneChild>, placeConsumer: (Int, LayoutCoordinates) -> Unit) {
          val modifier = Modifier.onGloballyPositioned { place -> placeConsumer(/* p1 = */ 0, place) }
              .makeLayout(layout)
              .makePadding(padding)
          ComposeLayout(
              content = {
                  children.forEachIndexed { index, child ->
                      val childModifier = Modifier.layoutId(child.layout)
                          .onGloballyPositioned { place -> placeConsumer(index + 1, place) }
                          .makeLayout(child.layout)
                      child.contentConsumer(childModifier)
                  }
              },
              modifier,
              ContainerMeasurePolicy(arrangement, padding.toPaddingValues()),
          )
      }

      private fun getBounds(place: LayoutCoordinates): IntRect {
          val position = place.positionInRoot()
          return IntRect(position.round(), place.size)
      }
  }
  ```
  Файл `containerDesktopTest/arrangement/LinearMeasurerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.size
  import androidx.compose.foundation.lazy.LazyColumn
  import androidx.compose.foundation.lazy.LazyRow
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.layout.FirstBaseline
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntRect
  import androidx.compose.ui.unit.IntSize
  import androidx.compose.ui.unit.constrainHeight
  import androidx.compose.ui.unit.constrainWidth
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
  import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
  import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
  import io.github.nakulov.uidesign.compose.core.layout.fillHeight
  import io.github.nakulov.uidesign.compose.core.layout.fillWidth
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import androidx.compose.ui.layout.Layout as ComposeLayout

  fun makeFixed(size: Int): LayoutDimension {
      return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
  }

  fun makeHug(): LayoutDimension {
      return LayoutDimension(sizing = LayoutSizing.Hug)
  }

  fun makeFill(): LayoutDimension {
      return LayoutDimension(sizing = LayoutSizing.Fill)
  }

  fun makeMaxFill(max: Int): LayoutDimension {
      return LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Custom(value = max))
  }

  fun makeMinFill(min: Int): LayoutDimension {
      return LayoutDimension(sizing = LayoutSizing.Fill, min = Size.Custom(value = min))
  }

  fun makeBlock(size: IntSize, layout: Layout): SceneChild {
      return SceneChild(layout) { modifier ->
          ComposeLayout(modifier) { _, constraints ->
              layout(constraints.constrainWidth(size.width), constraints.constrainHeight(size.height)) {
                  // Внутри блока располагать нечего.
              }
          }
      }
  }

  fun makeHugBlock(size: IntSize): SceneChild {
      return makeBlock(size, Layout.hug)
  }

  fun makeDivider(): SceneChild {
      return makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 1), height = makeFill()))
  }

  fun makeText(size: IntSize, baseline: Int): SceneChild {
      return SceneChild(Layout.hug) { modifier ->
          ComposeLayout(modifier) { _, _ ->
              layout(
                  size.width,
                  size.height,
                  mapOf(FirstBaseline to baseline),
              ) {
                  // Внутри текста располагать нечего.
              }
          }
      }
  }

  fun makeLazyColumn(itemCount: Int): SceneChild {
      return SceneChild(Layout.hug) { modifier ->
          LazyColumn(modifier) {
              items(itemCount) {
                  Box(Modifier.size(width = 50.dp, height = 10.dp))
              }
          }
      }
  }

  fun makeLazyRow(layout: Layout): SceneChild {
      return SceneChild(layout) { modifier ->
          LazyRow(modifier) {
              items(count = 2) {
                  Box(Modifier.size(width = 50.dp, height = 10.dp))
              }
          }
      }
  }

  fun makeStretchedColumn(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 80, height = 20)),
          makeBlock(IntSize.Zero, Layout(width = makeFill(), height = makeFixed(size = 1))),
      )
  }

  fun makeStretchedColumnBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 21)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 20)),
          IntRect(IntOffset(x = 0, y = 20), IntSize(width = 80, height = 1)),
      )
  }

  // Ребёнок 80, fill с min 100 и ещё один fill.
  fun makeMinColumn(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 80, height = 20)),
          makeBlock(IntSize(width = 0, height = 10), Layout(width = makeMinFill(min = 100), height = makeHug())),
          makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
      )
  }

  fun makeMinColumnBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 20)),
          IntRect(IntOffset(x = 0, y = 20), IntSize(width = 100, height = 10)),
          IntRect(IntOffset(x = 0, y = 30), IntSize(width = 100, height = 10)),
      )
  }

  fun makeNarrowMinColumnBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 90, height = 40)),
          IntRect(IntOffset(x = 10, y = 0), IntSize(width = 80, height = 20)),
          IntRect(IntOffset(x = -10, y = 20), IntSize(width = 100, height = 10)),
          IntRect(IntOffset(x = 0, y = 30), IntSize(width = 90, height = 10)),
      )
  }

  // Текст высотой 40 и разделитель fill с min 60.
  fun makeMinDividerRow(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 50, height = 40)),
          makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 1), height = makeMinFill(min = 60))),
      )
  }

  fun makeMinDividerRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 51, height = 60)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 40)),
          IntRect(IntOffset(x = 50, y = 0), IntSize(width = 1, height = 60)),
      )
  }

  fun makeMaxRow(): List<SceneChild> {
      return listOf(
          makeBlock(IntSize(width = 0, height = 10), Layout(width = makeMaxFill(max = 64), height = makeHug())),
          makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
      )
  }

  fun makeMaxRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 10)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 64, height = 10)),
          IntRect(IntOffset(x = 64, y = 0), IntSize(width = 236, height = 10)),
      )
  }

  fun makeDividerRow(): List<SceneChild> {
      return listOf(makeBlock(IntSize(width = 50, height = 40), Layout.fillWidth), makeDivider())
  }

  fun makeDividerRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 299, height = 40)),
          IntRect(IntOffset(x = 299, y = 0), IntSize(width = 1, height = 40)),
      )
  }

  fun makeLazyListColumn(): List<SceneChild> {
      return listOf(makeLazyColumn(itemCount = 2), makeHugBlock(IntSize(width = 30, height = 20)))
  }

  fun makeLazyListColumnBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 20)),
          IntRect(IntOffset(x = 0, y = 20), IntSize(width = 30, height = 20)),
      )
  }

  fun makeShrunkRow(): List<SceneChild> {
      return listOf(makeHugBlock(IntSize(width = 250, height = 10)), makeHugBlock(IntSize(width = 100, height = 10)))
  }

  fun makeShrunkRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 10)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 250, height = 10)),
          IntRect(IntOffset(x = 250, y = 0), IntSize(width = 50, height = 10)),
      )
  }

  // Место единственного ребёнка, который занял контейнер целиком.
  fun makeFullBounds(size: IntSize): List<IntRect> {
      return listOf(IntRect(IntOffset.Zero, size), IntRect(IntOffset.Zero, size))
  }

  // Текст во всю ширину и кнопка во всю высоту.
  fun makeButtonRow(): List<SceneChild> {
      return listOf(
          makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth),
          makeBlock(IntSize(width = 60, height = 20), Layout.fillHeight),
      )
  }

  fun makeLazyButtonRow(layout: Layout): List<SceneChild> {
      return listOf(makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth), makeLazyRow(layout))
  }

  fun makeButtonRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 240, height = 40)),
          IntRect(IntOffset(x = 240, y = 0), IntSize(width = 60, height = 40)),
      )
  }

  fun makeIconButtonRow(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 24, height = 24)),
          makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth),
          makeBlock(IntSize(width = 60, height = 20), Layout.fillHeight),
      )
  }

  fun makeIconButtonRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 24, height = 24)),
          IntRect(IntOffset(x = 24, y = 0), IntSize(width = 216, height = 40)),
          IntRect(IntOffset(x = 240, y = 0), IntSize(width = 60, height = 40)),
      )
  }

  fun makeTwoButtonRow(): List<SceneChild> {
      return listOf(
          makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth),
          makeBlock(IntSize(width = 200, height = 20), Layout.fillHeight),
          makeBlock(IntSize(width = 200, height = 20), Layout.fillHeight),
      )
  }

  fun makeTwoButtonRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 0, height = 40)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 40)),
          IntRect(IntOffset(x = 200, y = 0), IntSize(width = 100, height = 40)),
      )
  }

  // Фото во всю высоту и кнопка во всю ширину.
  fun makePhotoColumn(): List<SceneChild> {
      return listOf(
          makeBlock(IntSize(width = 80, height = 50), Layout.fillHeight),
          makeBlock(IntSize(width = 60, height = 20), Layout.fillWidth),
      )
  }

  fun makePhotoColumnBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 300)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 280)),
          IntRect(IntOffset(x = 0, y = 280), IntSize(width = 80, height = 20)),
      )
  }

  fun makeBaselineChildren(): List<SceneChild> {
      return listOf(
          makeText(IntSize(width = 30, height = 20), baseline = 15),
          makeHugBlock(IntSize(width = 10, height = 10)),
          makeDivider(),
      )
  }

  fun makeBaselineBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 41, height = 20)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 30, height = 20)),
          IntRect(IntOffset(x = 30, y = 5), IntSize(width = 10, height = 10)),
          IntRect(IntOffset(x = 40, y = 0), IntSize(width = 1, height = 20)),
      )
  }

  fun makeBaselineFillChildren(): List<SceneChild> {
      return listOf(
          makeText(IntSize(width = 30, height = 20), baseline = 15),
          makeHugBlock(IntSize(width = 10, height = 40)),
          makeBlock(IntSize(width = 20, height = 10), Layout.fillHeight),
      )
  }

  fun makeBaselineFillBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 60, height = 45)),
          IntRect(IntOffset(x = 0, y = 25), IntSize(width = 30, height = 20)),
          IntRect(IntOffset(x = 30, y = 0), IntSize(width = 10, height = 40)),
          IntRect(IntOffset(x = 40, y = 0), IntSize(width = 20, height = 45)),
      )
  }

  fun makeWrapChildren(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 200, height = 20)),
          makeHugBlock(IntSize(width = 80, height = 10)),
          makeHugBlock(IntSize(width = 150, height = 10)),
      )
  }

  fun makeWrapBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 288, height = 34)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 20)),
          IntRect(IntOffset(x = 208, y = 0), IntSize(width = 80, height = 10)),
          IntRect(IntOffset(x = 0, y = 24), IntSize(width = 150, height = 10)),
      )
  }

  fun makeWrapFillChildren(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 200, height = 10)),
          makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
          makeHugBlock(IntSize(width = 300, height = 10)),
          makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
      )
  }

  fun makeWrapFillBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 30)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 10)),
          IntRect(IntOffset(x = 208, y = 0), IntSize(width = 92, height = 10)),
          IntRect(IntOffset(x = 0, y = 10), IntSize(width = 300, height = 10)),
          IntRect(IntOffset(x = 0, y = 20), IntSize(width = 300, height = 10)),
      )
  }

  fun makeWrapCrossFillChildren(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 40, height = 20)),
          makeBlock(IntSize(width = 40, height = 10), Layout.fillHeight),
      )
  }

  fun makeWrapCrossFillBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 88, height = 20)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 40, height = 20)),
          IntRect(IntOffset(x = 48, y = 0), IntSize(width = 40, height = 20)),
      )
  }

  // Каждый ребёнок занимает свою строку, высоту обоим задаёт только контейнер.
  fun makeFillLines(firstHeight: LayoutDimension): List<SceneChild> {
      return listOf(
          makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 200), height = firstHeight)),
          makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 200), height = makeFill())),
      )
  }

  fun makeFillLineBounds(first: Int, second: Int): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 100)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = first)),
          IntRect(IntOffset(x = 0, y = first), IntSize(width = 200, height = second)),
      )
  }

  fun makeWrapColumnChildren(): List<SceneChild> {
      return listOf(
          makeHugBlock(IntSize(width = 10, height = 30)),
          makeHugBlock(IntSize(width = 20, height = 50)),
          makeHugBlock(IntSize(width = 30, height = 60)),
      )
  }

  fun makeWrapColumnBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 54, height = 100)),
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 10, height = 30)),
          IntRect(IntOffset(x = 0, y = 50), IntSize(width = 20, height = 50)),
          IntRect(IntOffset(x = 24, y = 0), IntSize(width = 30, height = 60)),
      )
  }

  fun makeRow(alignment: ContainerRowAlignment): ContainerArrangement {
      return ContainerArrangement.Horizontal(alignment = alignment, distribution = makeStartDistribution(Spacing.Zero))
  }

  fun makeColumn(alignment: ContainerHorizontalAlignment): ContainerArrangement {
      return ContainerArrangement.Vertical(
          alignment = alignment,
          distribution = ContainerVerticalDistribution.Packed(
              gap = Spacing.Zero,
              position = ContainerVerticalAlignment.Top,
          ),
      )
  }

  fun makeWrapRow(lineDistribution: ContainerLineDistribution): ContainerArrangement {
      return ContainerArrangement.HorizontalWrap(
          alignment = ContainerRowAlignment.Top,
          distribution = makeStartDistribution(Spacing.S),
          lineDistribution = lineDistribution,
      )
  }

  fun makeWrapColumn(): ContainerArrangement {
      return ContainerArrangement.VerticalWrap(
          alignment = ContainerHorizontalAlignment.Start,
          distribution = ContainerVerticalDistribution.SpaceBetween,
          lineDistribution = ContainerLineDistribution.Packed(gap = Spacing.Xs),
      )
  }

  private fun makeStartDistribution(gap: Spacing): ContainerHorizontalDistribution {
      return ContainerHorizontalDistribution.Packed(gap = gap, position = ContainerHorizontalAlignment.Start)
  }
  ```
  Файл `containerDesktopTest/arrangement/LinearMeasurerSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.ScrollState
  import androidx.compose.foundation.verticalScroll
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntRect
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
  import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
  import io.github.nakulov.uidesign.compose.core.layout.fillHeight
  import io.github.nakulov.uidesign.compose.core.layout.fillWidth
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import io.kotest.core.spec.style.BehaviorSpec

  class LinearMeasurerSpec : BehaviorSpec({
      val row = makeRow(ContainerRowAlignment.Top)
      val column = makeColumn(ContainerHorizontalAlignment.Start)
      val fillRow = ContainerScene(row, Layout.fillWidth)
      val baselineRow = ContainerScene(makeRow(ContainerRowAlignment.Baseline))
      val wrapRow = makeWrapRow(ContainerLineDistribution.Packed(gap = Spacing.Zero))
      val fixedHeight = Layout(width = makeHug(), height = makeFixed(size = 100))
      val scroll = Modifier.verticalScroll(ScrollState(initial = 0))

      withGivens(
          nameFn = { case -> case.arg1 },
          case(
              arg1 = "колонка hug: fill — по ширине остальных",
              arg2 = ContainerScene(column),
              arg3 = makeStretchedColumn(),
              arg4 = makeStretchedColumnBounds(),
          ),
          case(
              arg1 = "колонка hug: min у fill больше остальных — по min",
              arg2 = ContainerScene(column),
              arg3 = makeMinColumn(),
              arg4 = makeMinColumnBounds(),
          ),
          case(
              arg1 = "колонка 90: min 100 у fill не помещается — выходит за край по выравниванию",
              arg2 = ContainerScene(
                  makeColumn(ContainerHorizontalAlignment.End),
                  Layout(width = makeFixed(size = 90), height = makeHug()),
              ),
              arg3 = makeMinColumn(),
              arg4 = makeNarrowMinColumnBounds(),
          ),
          case(
              arg1 = "строка hug: min у разделителя больше остальных — по min",
              arg2 = ContainerScene(row),
              arg3 = makeMinDividerRow(),
              arg4 = makeMinDividerRowBounds(),
          ),
          case(
              arg1 = "строка: max первого fill — остальное второму",
              arg2 = fillRow,
              arg3 = makeMaxRow(),
              arg4 = makeMaxRowBounds(),
          ),
          case(
              arg1 = "строка: разделитель fill рядом с fill вдоль строки",
              arg2 = fillRow,
              arg3 = makeDividerRow(),
              arg4 = makeDividerRowBounds(),
          ),
          case(
              arg1 = "колонка hug: ленивый список",
              arg2 = ContainerScene(column),
              arg3 = makeLazyListColumn(),
              arg4 = makeLazyListColumnBounds(),
          ),
          case(
              arg1 = "колонка hug: только fill — всё доступное место",
              arg2 = ContainerScene(column),
              arg3 = listOf(makeBlock(IntSize(width = 20, height = 10), Layout.fillWidth)),
              arg4 = makeFullBounds(IntSize(width = 300, height = 10)),
          ),
          case(
              arg1 = "строка: hug сжимается до остатка",
              arg2 = ContainerScene(row),
              arg3 = makeShrunkRow(),
              arg4 = makeShrunkRowBounds(),
          ),
          case(
              arg1 = "колонка 64: fixed не сжимается и выходит за край по выравниванию",
              arg2 = ContainerScene(
                  makeColumn(ContainerHorizontalAlignment.End),
                  Layout(width = makeFixed(size = 64), height = makeHug()),
              ),
              arg3 = listOf(
                  makeBlock(IntSize(width = 0, height = 10), Layout(width = makeFixed(size = 200), height = makeHug())),
              ),
              arg4 = listOf(
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 64, height = 10)),
                  IntRect(IntOffset(x = -136, y = 0), IntSize(width = 200, height = 10)),
              ),
          ),
          case(
              arg1 = "текст fill и кнопка hug: кнопка — во всю высоту текста",
              arg2 = fillRow,
              arg3 = makeButtonRow(),
              arg4 = makeButtonRowBounds(),
          ),
          case(
              arg1 = "текст fill и кнопка hug: иконка ниже текста высоту кнопки не меняет",
              arg2 = fillRow,
              arg3 = makeIconButtonRow(),
              arg4 = makeIconButtonRowBounds(),
          ),
          case(
              arg1 = "текст fill и две кнопки hug: не хватает места — вторая сжимается",
              arg2 = fillRow,
              arg3 = makeTwoButtonRow(),
              arg4 = makeTwoButtonRowBounds(),
          ),
          case(
              arg1 = "фото во всю высоту и кнопка fill: колонка hug — по ширине фото",
              arg2 = ContainerScene(column),
              arg3 = makePhotoColumn(),
              arg4 = makePhotoColumnBounds(),
          ),
          case(
              arg1 = "текст fill и ленивый список с заданной шириной",
              arg2 = fillRow,
              arg3 = makeLazyButtonRow(Layout(width = makeFixed(size = 60), height = makeFill())),
              arg4 = makeButtonRowBounds(),
          ),
          case(
              arg1 = "baseline: ребёнок без текста нижним краем на линии",
              arg2 = baselineRow,
              arg3 = makeBaselineChildren(),
              arg4 = makeBaselineBounds(),
          ),
          case(
              arg1 = "baseline: fill поперёк — по высоте строки вместе с частью под линией",
              arg2 = baselineRow,
              arg3 = makeBaselineFillChildren(),
              arg4 = makeBaselineFillBounds(),
          ),
          case(
              arg1 = "внутри прокрутки: fill вдоль оси — по содержимому",
              arg2 = ContainerScene(column, parentModifier = scroll),
              arg3 = listOf(makeBlock(IntSize(width = 20, height = 15), Layout.fillHeight)),
              arg4 = makeFullBounds(IntSize(width = 20, height = 15)),
          ),
          case(
              arg1 = "внутри прокрутки: fill поперёк оси — по содержимому",
              arg2 = ContainerScene(row, parentModifier = scroll),
              arg3 = listOf(
                  makeBlock(IntSize(width = 20, height = 15), Layout(width = makeFixed(size = 20), height = makeFill())),
              ),
              arg4 = makeFullBounds(IntSize(width = 20, height = 15)),
          ),
          case(
              arg1 = "перенос: строки с промежутком",
              arg2 = ContainerScene(makeWrapRow(ContainerLineDistribution.Packed(gap = Spacing.Xs))),
              arg3 = makeWrapChildren(),
              arg4 = makeWrapBounds(),
          ),
          case(
              arg1 = "перенос: fill берёт остаток строки, без остатка — новую строку",
              arg2 = ContainerScene(wrapRow),
              arg3 = makeWrapFillChildren(),
              arg4 = makeWrapFillBounds(),
          ),
          case(
              arg1 = "перенос: fill поперёк — по высоте остальных",
              arg2 = ContainerScene(wrapRow),
              arg3 = makeWrapCrossFillChildren(),
              arg4 = makeWrapCrossFillBounds(),
          ),
          case(
              arg1 = "перенос: строки без своей высоты делят место поровну",
              arg2 = ContainerScene(makeWrapRow(ContainerLineDistribution.SpaceBetween), fixedHeight),
              arg3 = makeFillLines(makeFill()),
              arg4 = makeFillLineBounds(first = 50, second = 50),
          ),
          case(
              arg1 = "перенос: строка без своей высоты не меньше min",
              arg2 = ContainerScene(makeWrapRow(ContainerLineDistribution.SpaceBetween), fixedHeight),
              arg3 = makeFillLines(makeMinFill(min = 80)),
              arg4 = makeFillLineBounds(first = 80, second = 20),
          ),
          case(
              arg1 = "перенос: колонки, дети в колонке у краёв",
              arg2 = ContainerScene(makeWrapColumn(), fixedHeight),
              arg3 = makeWrapColumnChildren(),
              arg4 = makeWrapColumnBounds(),
          ),
      ) { _, scene, children, expected ->
          shouldReturnTest(expected) {
              scene.getBounds(children)
          }
      }

      // Ленивый список не отвечает, какой он ширины, — граница описана в KDoc ContainerView.
      shouldThrowExactlyTest<IllegalStateException>(
          options = TestOptions(name = "ленивый список hug во всю высоту рядом с fill вдоль строки"),
      ) {
          fillRow.getBounds(makeLazyButtonRow(Layout.fillHeight))
      }
  })
  ```
  Файл `containerDesktopTest/arrangement/OverlayMeasurerSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntRect
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.compose.core.layout.fill
  import io.github.nakulov.uidesign.compose.core.layout.fillHeight
  import io.github.nakulov.uidesign.compose.core.layout.fillWidth
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.kotest.core.spec.style.BehaviorSpec

  class OverlayMeasurerSpec : BehaviorSpec({
      val scene = ContainerScene(
          ContainerArrangement.Overlay(
              horizontal = ContainerHorizontalAlignment.Center,
              vertical = ContainerVerticalAlignment.Bottom,
          ),
      )

      withGivens(
          nameFn = { case -> "наложение: ${case.arg1}" },
          case(
              arg1 = "fill — по размеру остальных",
              arg2 = listOf(
                  makeHugBlock(IntSize(width = 100, height = 60)),
                  makeBlock(IntSize(width = 50, height = 20), Layout.fillWidth),
                  makeBlock(IntSize(width = 40, height = 20), Layout.fillHeight),
                  makeBlock(IntSize.Zero, Layout.fill),
              ),
              arg3 = listOf(
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                  IntRect(IntOffset(x = 0, y = 40), IntSize(width = 100, height = 20)),
                  IntRect(IntOffset(x = 30, y = 0), IntSize(width = 40, height = 60)),
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
              ),
          ),
          case(
              arg1 = "min у fill больше остальных — по min",
              arg2 = listOf(
                  makeHugBlock(IntSize(width = 80, height = 40)),
                  makeBlock(IntSize.Zero, Layout(width = makeMinFill(min = 100), height = makeMinFill(min = 60))),
                  makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
              ),
              arg3 = listOf(
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                  IntRect(IntOffset(x = 10, y = 20), IntSize(width = 80, height = 40)),
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                  IntRect(IntOffset(x = 0, y = 50), IntSize(width = 100, height = 10)),
              ),
          ),
          case(
              arg1 = "fill по ширине и fill по высоте — по размеру друг друга",
              arg2 = listOf(
                  makeBlock(IntSize(width = 50, height = 30), Layout.fillWidth),
                  makeBlock(IntSize(width = 80, height = 20), Layout.fillHeight),
              ),
              arg3 = listOf(
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
              ),
          ),
          case(
              arg1 = "только fill — всё доступное место",
              arg2 = listOf(makeBlock(IntSize.Zero, Layout.fill)),
              arg3 = makeFullBounds(IntSize(width = 300, height = 300)),
          ),
          case(
              arg1 = "детей нет",
              arg2 = emptyList(),
              arg3 = listOf(IntRect.Zero),
          ),
      ) { _, children, expected ->
          shouldReturnTest(expected) {
              scene.getBounds(children)
          }
      }
  })
  ```
  Файл `containerDesktopTest/arrangement/ContainerMeasurePolicySpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.size
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.layout.layoutId
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntRect
  import androidx.compose.ui.unit.IntSize
  import androidx.compose.ui.unit.LayoutDirection
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.compose.core.layout.fill
  import io.github.nakulov.uidesign.compose.core.layout.fillHeight
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.compose.core.padding.toPaddingValues
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
  import io.github.nakulov.uidesign.core.padding.Padding
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import androidx.compose.ui.layout.Layout as ComposeLayout

  // Контейнер с отступами 12 со всех сторон.
  fun makePaddedScene(arrangement: ContainerArrangement): ContainerScene {
      return makeDirectedScene(arrangement, LayoutDirection.Ltr)
  }

  fun makeRightToLeftScene(arrangement: ContainerArrangement): ContainerScene {
      return makeDirectedScene(arrangement, LayoutDirection.Rtl)
  }

  fun makePinnedBlock(
      width: LayoutDimension,
      horizontal: LayoutPinHorizontal,
      relativeTo: LayoutPinReference,
  ): SceneChild {
      val layout = Layout(
          width = width,
          height = makeFixed(size = 24),
          position = LayoutPosition.Pinned(
              horizontal = horizontal,
              vertical = LayoutPinVertical.Top(offset = Spacing.S),
              relativeTo = relativeTo,
          ),
      )
      return makeBlock(IntSize(width = 24, height = 24), layout)
  }

  fun makeCloseBlock(): SceneChild {
      return makePinnedBlock(
          width = makeFixed(size = 24),
          horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
          relativeTo = LayoutPinReference.Edge,
      )
  }

  // Колонка 100 × 50 с закреплённым ребёнком.
  fun makePinnedColumn(pinned: SceneChild): List<SceneChild> {
      return listOf(makeHugBlock(IntSize(width = 100, height = 50)), pinned)
  }

  fun makePinnedColumnBounds(pinned: IntRect): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 124, height = 74)),
          IntRect(IntOffset(x = 12, y = 12), IntSize(width = 100, height = 50)),
          pinned,
      )
  }

  fun makeChildWithoutModifier(): SceneChild {
      return SceneChild(Layout.fill) {
          Box(Modifier.size(width = 20.dp, height = 10.dp))
      }
  }

  // Вложенная строка шириной 58: дети 20 и 30, промежуток 8. Закреплённый ребёнок шириной 24 на ширину не влияет.
  fun makeNestedRow(): SceneChild {
      val closeBlock = makeCloseBlock()
      val childModifier = Modifier.layoutId(Layout.hug)
      return SceneChild(Layout.fillHeight) { modifier ->
          ComposeLayout(
              content = {
                  Box(childModifier.size(width = 20.dp, height = 10.dp))
                  Box(childModifier.size(width = 30.dp, height = 10.dp))
                  closeBlock.contentConsumer(Modifier.layoutId(closeBlock.layout))
              },
              modifier,
              ContainerMeasurePolicy(makePackedRow(), makeMediumPadding().toPaddingValues()),
          )
      }
  }

  fun makeBaselineScene(): ContainerScene {
      return ContainerScene(makeRow(ContainerRowAlignment.Baseline))
  }

  // Текст и карточка: картинка, промежуток 8, такой же текст. В углу карточки — метка с текстом.
  fun makeCardRow(): List<SceneChild> {
      val title = makeTitle()
      val card = makeBadgeCard {
          title.contentConsumer(Modifier.layoutId(title.layout))
      }
      return listOf(title, card)
  }

  // Текст и карточка, в которой, кроме метки, текста нет.
  fun makeImageCardRow(): List<SceneChild> {
      val card = makeBadgeCard {
          // Под картинкой ничего нет.
      }
      return listOf(makeTitle(), card)
  }

  fun makeImageCardRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 35)),
          IntRect(IntOffset(x = 0, y = 15), IntSize(width = 40, height = 20)),
          IntRect(IntOffset(x = 40, y = 0), IntSize(width = 40, height = 30)),
      )
  }

  fun makeCardRowBounds(): List<IntRect> {
      return listOf(
          IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 58)),
          IntRect(IntOffset(x = 0, y = 38), IntSize(width = 40, height = 20)),
          IntRect(IntOffset(x = 40, y = 0), IntSize(width = 40, height = 58)),
      )
  }

  private fun makeTitle(): SceneChild {
      return makeText(IntSize(width = 40, height = 20), baseline = 15)
  }

  private fun makeBadgeCard(contentConsumer: @Composable () -> Unit): SceneChild {
      val badge = makeText(IntSize(width = 10, height = 8), baseline = 5)
      val closeBlock = makeCloseBlock()
      val imageModifier = Modifier.layoutId(Layout.hug)
      return SceneChild(Layout.hug) { modifier ->
          ComposeLayout(
              content = {
                  Box(imageModifier.size(width = 40.dp, height = 30.dp))
                  contentConsumer()
                  badge.contentConsumer(Modifier.layoutId(closeBlock.layout))
              },
              modifier,
              ContainerMeasurePolicy(makePackedColumn(), makeMediumPadding().toPaddingValues()),
          )
      }
  }

  private fun makeDirectedScene(arrangement: ContainerArrangement, layoutDirection: LayoutDirection): ContainerScene {
      return ContainerScene(
          arrangement,
          padding = makeMediumPadding(),
          layoutDirection = layoutDirection,
      )
  }

  private fun makeMediumPadding(): Padding {
      return Padding.All(value = Spacing.M)
  }
  ```
  Файл `containerDesktopTest/arrangement/ContainerMeasurePolicySpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntRect
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.core.layout.fillWidth
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import io.kotest.core.spec.style.BehaviorSpec

  class ContainerMeasurePolicySpec : BehaviorSpec({
      val columnScene = makePaddedScene(makePackedColumn())

      withGivens(
          nameFn = { case -> case.arg1 },
          case(
              arg1 = "закреплён от края, поверх отступов",
              arg2 = columnScene,
              arg3 = makePinnedColumn(makeCloseBlock()),
              arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = 92, y = 8), IntSize(width = 24, height = 24))),
          ),
          case(
              arg1 = "закреплён от содержимого",
              arg2 = columnScene,
              arg3 = makePinnedColumn(
                  makePinnedBlock(
                      width = makeFixed(size = 24),
                      horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
                      relativeTo = LayoutPinReference.Content,
                  ),
              ),
              arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = 80, y = 20), IntSize(width = 24, height = 24))),
          ),
          case(
              arg1 = "закреплён и растянут между краями",
              arg2 = columnScene,
              arg3 = makePinnedColumn(
                  makePinnedBlock(
                      width = makeHug(),
                      horizontal = LayoutPinHorizontal.Stretch(start = Spacing.S, end = Spacing.M),
                      relativeTo = LayoutPinReference.Edge,
                  ),
              ),
              arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = 8, y = 8), IntSize(width = 104, height = 24))),
          ),
          case(
              arg1 = "закреплён, fixed больше контейнера не сжимается",
              arg2 = columnScene,
              arg3 = makePinnedColumn(
                  makePinnedBlock(
                      width = makeFixed(size = 200),
                      horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
                      relativeTo = LayoutPinReference.Edge,
                  ),
              ),
              arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = -84, y = 8), IntSize(width = 200, height = 24))),
          ),
          case(
              arg1 = "письмо справа налево — строка начинается справа, закреплённый у конца — слева",
              arg2 = makeRightToLeftScene(makePackedRow()),
              arg3 = listOf(
                  makeHugBlock(IntSize(width = 40, height = 50)),
                  makeHugBlock(IntSize(width = 60, height = 50)),
                  makeCloseBlock(),
              ),
              arg4 = listOf(
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 132, height = 74)),
                  IntRect(IntOffset(x = 80, y = 12), IntSize(width = 40, height = 50)),
                  IntRect(IntOffset(x = 12, y = 12), IntSize(width = 60, height = 50)),
                  IntRect(IntOffset(x = 8, y = 8), IntSize(width = 24, height = 24)),
              ),
          ),
          case(
              arg1 = "вложенная строка во всю высоту рядом с текстом во всю ширину",
              arg2 = makePaddedScene(makePackedRow()),
              arg3 = listOf(makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth), makeNestedRow()),
              arg4 = listOf(
                  IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 64)),
                  IntRect(IntOffset(x = 12, y = 12), IntSize(width = 210, height = 40)),
                  IntRect(IntOffset(x = 230, y = 12), IntSize(width = 58, height = 40)),
              ),
          ),
          case(
              arg1 = "baseline: вложенный контейнер — по своему первому тексту, закреплённая метка не в счёт",
              arg2 = makeBaselineScene(),
              arg3 = makeCardRow(),
              arg4 = makeCardRowBounds(),
          ),
          case(
              arg1 = "baseline: во вложенном контейнере текст только в закреплённой метке — нижним краем на линии",
              arg2 = makeBaselineScene(),
              arg3 = makeImageCardRow(),
              arg4 = makeImageCardRowBounds(),
          ),
          case(
              arg1 = "ребёнок не применил modifier — в потоке по содержимому",
              arg2 = columnScene,
              arg3 = listOf(makeChildWithoutModifier()),
              arg4 = listOf(IntRect(IntOffset.Zero, IntSize(width = 44, height = 34)), IntRect.Zero),
          ),
          case(
              arg1 = "детей нет — размер равен отступам",
              arg2 = columnScene,
              arg3 = emptyList(),
              arg4 = listOf(IntRect(IntOffset.Zero, IntSize(width = 24, height = 24))),
          ),
      ) { _, scene, children, expected ->
          shouldReturnTest(expected) {
              scene.getBounds(children)
          }
      }
  })
  ```
- [x] 2. Минимальный код: измерение и места детей.
  Файл `container/arrangement/ContainerChild.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.layout.AlignmentLine
  import androidx.compose.ui.layout.FirstBaseline
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.Placeable
  import androidx.compose.ui.layout.layoutId
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.IntOffset
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
  import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition

  internal class ContainerChild(
      private val measurable: Measurable,
      val density: Density,
  ) {

      // Компонент не применил modifier, который получил от контейнера, — стоит в потоке по содержимому.
      val layout: Layout = measurable.layoutId as? Layout ?: Layout.hug

      val isPinned: Boolean
          get() = layout.position is LayoutPosition.Pinned

      val minWidth: Int
          get() = getMinSize(layout.width)

      val minHeight: Int
          get() = getMinSize(layout.height)

      val width: Int
          get() = placeable.width

      val height: Int
          get() = placeable.height

      // Ребёнок без текста встаёт на линию нижним краем.
      val baseline: Int
          get() = findTextBaseline() ?: placeable.height

      var offset: IntOffset = IntOffset.Zero

      val placeable: Placeable
          get() = measured

      private lateinit var measured: Placeable

      // Базовая линия ребёнка от верха контейнера; null — текста нет.
      fun findTextLine(): Int? {
          val textBaseline = findTextBaseline() ?: return null
          return offset.y + textBaseline
      }

      // Второй раз измерить ребёнка Compose не даёт, а спросить ширину до измерения можно. Ленивые списки и
      // BoxWithConstraints без заданной ширины на такой вопрос отвечают ошибкой.
      fun getContentWidth(): Int {
          return measurable.maxIntrinsicWidth(Constraints.Infinity)
      }

      fun measure(constraints: Constraints) {
          measured = measurable.measure(constraints)
      }

      fun measure(maxWidth: Int, maxHeight: Int) {
          val constraints = Constraints(
              maxWidth = getMaxSize(layout.width, maxWidth),
              maxHeight = getMaxSize(layout.height, maxHeight),
          )
          measure(constraints)
      }

      private fun findTextBaseline(): Int? {
          return placeable[FirstBaseline].takeIf { line -> line != AlignmentLine.Unspecified }
      }

      private fun getMaxSize(dimension: LayoutDimension, space: Int): Int {
          return if (dimension.toFixedPx(density) == null) {
              // Места меньше min — ребёнок выходит за край: сжать его значило бы нарушить модель.
              maxOf(space, getMinSize(dimension))
          } else {
              Constraints.Infinity
          }
      }

      private fun getMinSize(dimension: LayoutDimension): Int {
          val bounds = dimension.toPxBounds(density)
          return bounds.first
      }
  }
  ```
  Файл `container/arrangement/LinearChild.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import io.github.nakulov.uidesign.compose.core.layout.isFill
  import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
  import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension

  internal class LinearChild(
      private val child: ContainerChild,
      private val orientation: Orientation,
  ) {

      val isMainFill: Boolean
          get() = main.isFill()

      val isCrossFill: Boolean
          get() = cross.isFill()

      // Размер вдоль оси известен без измерения, поэтому ребёнок может дождаться точного размера строки поперёк.
      val isWaitingForCross: Boolean
          get() = isCrossFill && (isMainFill || knownMain != null)

      val mainBounds: IntRange
          get() = main.toPxBounds(child.density)

      val reservedMain: Int
          get() = knownMain ?: mainBounds.first

      val minCross: Int
          get() = if (isHorizontal) child.minHeight else child.minWidth

      val mainSize: Int
          get() = if (isHorizontal) child.width else child.height

      val crossSize: Int
          get() = if (isHorizontal) child.height else child.width

      val baseline: Int
          get() = child.baseline

      var maxMain: Int = Constraints.Infinity

      private val isHorizontal: Boolean
          get() = orientation == Orientation.Horizontal

      private val layout: Layout
          get() = child.layout

      private val main: LayoutDimension
          get() = if (isHorizontal) layout.width else layout.height

      private val cross: LayoutDimension
          get() = if (isHorizontal) layout.height else layout.width

      private var knownMain: Int? = main.toFixedPx(child.density)

      fun getContentWidth(): Int {
          return child.getContentWidth()
      }

      fun reserveMain(size: Int) {
          knownMain = size
          maxMain = size
      }

      fun measure(maxCross: Int) {
          if (isHorizontal) {
              child.measure(maxWidth = maxMain, maxHeight = maxCross)
          } else {
              child.measure(maxWidth = maxCross, maxHeight = maxMain)
          }
      }

      fun moveTo(mainOffset: Int, crossOffset: Int) {
          child.offset = if (isHorizontal) IntOffset(mainOffset, crossOffset) else IntOffset(crossOffset, mainOffset)
      }
  }
  ```
  Файл `container/arrangement/LinearLine.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.Constraints
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.BaselineAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution

  internal class LinearLine(
      private val children: List<LinearChild>,
      private val arrangement: LinearArrangement,
  ) {

      val mainSize: Int
          get() = children.sumOf { child -> child.mainSize } + gaps

      val minCross: Int
          get() = children.maxOfOrNull { child -> child.minCross } ?: 0

      // В строке только дети, которые сами ждут её размер поперёк.
      val isCrossUnknown: Boolean
          get() = children.all { child -> child.isWaitingForCross }

      var crossSize: Int = 0
          private set

      private val distribution: AxisDistribution = arrangement.distribution
      private val alignment: AxisAlignment = arrangement.alignment
      private val gaps: Int = distribution.gap * (children.size - 1)

      fun measureMainFill(maxMain: Int, maxCross: Int) {
          val (filling, others) = children.partition { child -> child.isMainFill }
          if (maxMain != Constraints.Infinity) {
              val occupied = others.sumOf { child ->
                  if (child.isWaitingForCross) child.reservedMain else child.mainSize
              }
              createFillSizes(maxMain - gaps - occupied, filling.map { child -> child.mainBounds })
                  .forEachIndexed { index, size -> filling[index].maxMain = size }
          }
          filling.filterNot { child -> child.isCrossFill }
              .forEach { child -> child.measure(maxCross) }
      }

      // Размер по измеренным детям. min тех, кто ещё ждёт, тоже учитывается: иначе они вышли бы за край строки.
      fun getContentCross(): Int {
          val measured = children.filterNot { child -> child.isWaitingForCross }
          return maxOf(getCrossSize(measured), minCross)
      }

      fun measureWaiting(maxCross: Int, crossRange: IntRange) {
          children.filter { child -> child.isWaitingForCross }
              .forEach { child -> child.measure(maxCross) }
          val size = if (isCrossUnknown) getCrossSize(children) else maxCross
          crossSize = size.coerceIn(crossRange)
      }

      fun place(mainSpace: Int, crossOffset: Int) {
          val offsets = distribution.getOffsets(mainSpace, children.map { child -> child.mainSize })
          children.forEachIndexed { index, child ->
              child.moveTo(mainOffset = offsets[index], crossOffset = crossOffset + getCrossOffset(child))
          }
      }

      private fun getCrossSize(measured: List<LinearChild>): Int {
          val size = measured.maxOfOrNull { child -> child.crossSize } ?: 0
          return if (arrangement.isBaseline) maxOf(size, createBaselineAlignment().getSize()) else size
      }

      private fun getCrossOffset(child: LinearChild): Int {
          // fill занимает строку целиком, выравнивать по линии нечего.
          return if (arrangement.isBaseline && !child.isCrossFill) {
              createBaselineAlignment().getOffset(child.baseline)
          } else {
              alignment.getOffset(crossSize, child.crossSize)
          }
      }

      private fun createBaselineAlignment(): BaselineAlignment {
          val aligned = children.filterNot { child -> child.isCrossFill }
          return BaselineAlignment(
              sizes = aligned.map { child -> child.crossSize },
              baselines = aligned.map { child -> child.baseline },
          )
      }
  }
  ```
  Файл `container/arrangement/ContainerMeasurer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize

  internal interface ContainerMeasurer {

      fun produceSize(children: List<ContainerChild>, constraints: Constraints): IntSize
  }
  ```
  Файл `container/arrangement/LinearMeasurer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution

  internal class LinearMeasurer(
      private val arrangement: LinearArrangement,
  ) : ContainerMeasurer {

      private val isHorizontal: Boolean = arrangement.orientation == Orientation.Horizontal
      private val distribution: AxisDistribution = arrangement.distribution
      private val lineDistribution: AxisDistribution = arrangement.lineDistribution

      override fun produceSize(children: List<ContainerChild>, constraints: Constraints): IntSize {
          val widthRange = constraints.minWidth..constraints.maxWidth
          val heightRange = constraints.minHeight..constraints.maxHeight
          val mainRange = if (isHorizontal) widthRange else heightRange
          val crossRange = if (isHorizontal) heightRange else widthRange
          val linearChildren = children.map { child -> LinearChild(child, arrangement.orientation) }
          measureByContent(
              linearChildren,
              mainRange.last,
              crossRange,
          )
          val lines = createLines(linearChildren, mainRange.last)
          lines.forEach { line -> line.measureMainFill(mainRange.last, crossRange.last) }
          measureWaiting(lines, crossRange)
          val mainSize = (lines.maxOfOrNull { line -> line.mainSize } ?: 0).coerceIn(mainRange)
          val crossSize = (lines.sumOf { line -> line.crossSize } + getLineGaps(lines)).coerceIn(crossRange)
          val offsets = lineDistribution.getOffsets(crossSize, lines.map { line -> line.crossSize })
          lines.forEachIndexed { index, line -> line.place(mainSize, offsets[index]) }
          return if (isHorizontal) IntSize(mainSize, crossSize) else IntSize(crossSize, mainSize)
      }

      private fun measureByContent(
          children: List<LinearChild>,
          maxMain: Int,
          crossRange: IntRange,
      ) {
          val (reserved, measured) = children.partition { child -> child.isMainFill || child.isWaitingForCross }
          val (stretched, own) = measured.partition { child -> child.isCrossFill }
          val gaps = distribution.gap * (children.size - 1)
          val ownSpace = getReducedSpace(maxMain, reserved.sumOf { child -> child.reservedMain } + gaps)
          measureInOrder(
              own,
              ownSpace,
              crossRange.last,
          )
          val free = getReducedSpace(ownSpace, own.sumOf { child -> child.mainSize })
          // Дети fill вдоль и fill поперёк ждут размер друг друга, измерить первым некого. Пример: в строке hug текст во
          // всю ширину рядом с кнопкой во всю высоту. Спрашивается ширина: высота текста без неё неизвестна.
          val isCrossKnown = arrangement.isWrap || crossRange.first == crossRange.last
          val mutual = if (isCrossKnown || stretched.isEmpty()) {
              emptyList()
          } else {
              reserved.filterNot { child -> child.isCrossFill }
          }
          if (isHorizontal && mutual.isNotEmpty()) {
              reserveInOrder(stretched, free)
          } else {
              // Размер вдоль оси нужен до деления места, поэтому точного размера строки такие дети не ждут.
              val ownCross = if (own.isEmpty()) emptyList() else listOf(LinearLine(own, arrangement).getContentCross())
              val stretchedCross = getStretchedSize(
                  ownCross + mutual.map { child -> child.getContentWidth() },
                  children.maxOfOrNull { child -> child.minCross } ?: 0,
                  getLineCrossRange(crossRange),
              )
              measureInOrder(
                  stretched,
                  free,
                  stretchedCross,
              )
          }
      }

      // Дети с известной шириной измеряются последними — по точной высоте строки.
      private fun reserveInOrder(children: List<LinearChild>, maxMain: Int) {
          var free = maxMain
          children.forEach { child ->
              child.reserveMain(minOf(child.getContentWidth(), free))
              free = getReducedSpace(free, child.reservedMain)
          }
      }

      private fun measureInOrder(
          children: List<LinearChild>,
          maxMain: Int,
          maxCross: Int,
      ) {
          var free = maxMain
          children.forEach { child ->
              child.maxMain = free
              child.measure(maxCross)
              free = getReducedSpace(free, child.mainSize)
          }
      }

      // При переносе каждому ребёнку доступна вся строка.
      private fun getReducedSpace(space: Int, occupied: Int): Int {
          return if (arrangement.isWrap || space == Constraints.Infinity) {
              space
          } else {
              (space - occupied).coerceAtLeast(minimumValue = 0)
          }
      }

      private fun createLines(children: List<LinearChild>, maxMain: Int): List<LinearLine> {
          if (!arrangement.isWrap) return listOf(LinearLine(children, arrangement))
          val ranges = createLineRanges(
              maxMain,
              distribution.gap,
              children.map { child -> getWrappedSize(child) },
          )
          return ranges.map { range -> LinearLine(children.slice(range), arrangement) }
      }

      private fun getWrappedSize(child: LinearChild): Int {
          return if (child.isMainFill) {
              // fill без места в строке переходит на новую, поэтому нужен хотя бы пиксель.
              child.reservedMain
                  .coerceAtLeast(minimumValue = 1)
          } else if (child.isWaitingForCross) {
              child.reservedMain
          } else {
              child.mainSize
          }
      }

      private fun measureWaiting(lines: List<LinearLine>, crossRange: IntRange) {
          val lineRange = getLineCrossRange(crossRange)
          val (unknown, known) = lines.partition { line -> line.isCrossUnknown }
          known.forEach { line ->
              val size = line.getContentCross()
              line.measureWaiting(size.coerceIn(lineRange), lineRange)
          }
          val occupied = known.sumOf { line -> line.crossSize } + getLineGaps(lines)
          val sizes = createUnknownLineSizes(unknown, getFreeCross(crossRange.last, occupied))
          unknown.forEachIndexed { index, line -> line.measureWaiting(sizes[index], lineRange) }
      }

      // Строкам без своего размера достаётся поровну всё, что не заняли остальные, но не меньше min их детей.
      private fun createUnknownLineSizes(lines: List<LinearLine>, space: Int): List<Int> {
          return if (space == Constraints.Infinity) {
              lines.map { space }
          } else {
              createFillSizes(space, lines.map { line -> line.minCross..Constraints.Infinity })
          }
      }

      private fun getFreeCross(maxCross: Int, occupied: Int): Int {
          return if (maxCross == Constraints.Infinity) maxCross else maxCross - occupied
      }

      // Единственная строка без переноса занимает контейнер поперёк целиком, строки переноса — по содержимому.
      private fun getLineCrossRange(crossRange: IntRange): IntRange {
          return if (arrangement.isWrap) 0..crossRange.last else crossRange
      }

      private fun getLineGaps(lines: List<LinearLine>): Int {
          return lineDistribution.gap * (lines.size - 1)
      }
  }
  ```
  Файл `container/arrangement/OverlayMeasurer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import androidx.compose.ui.unit.constrain
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.core.layout.isFill
  import io.github.nakulov.uidesign.core.layout.Layout

  internal class OverlayMeasurer(
      private val horizontal: AxisAlignment,
      private val vertical: AxisAlignment,
  ) : ContainerMeasurer {

      override fun produceSize(children: List<ContainerChild>, constraints: Constraints): IntSize {
          val widthRange = constraints.minWidth..constraints.maxWidth
          val heightRange = constraints.minHeight..constraints.maxHeight
          val minWidth = children.maxOfOrNull { child -> child.minWidth } ?: 0
          val minHeight = children.maxOfOrNull { child -> child.minHeight } ?: 0
          val (fillWidth, ownWidth) = children.partition { child -> isFillWidth(child.layout) }
          val (fillHeight, own) = ownWidth.partition { child -> isFillHeight(child.layout) }
          val (fillBoth, fillWidthOnly) = fillWidth.partition { child -> isFillHeight(child.layout) }
          // fill растягивается до размера, который задали остальные, поэтому измеряется после них.
          own.forEach { child -> child.measure(widthRange.last, heightRange.last) }
          // Дети fill по ширине и fill по высоте ждут размер друг друга: ширину вторых приходится спросить заранее.
          val isWidthAsked = fillWidthOnly.isNotEmpty() && widthRange.first != widthRange.last
          val askedWidths = if (isWidthAsked) fillHeight.map { child -> child.getContentWidth() } else emptyList()
          val width = getStretchedSize(
              own.map { child -> child.width } + askedWidths,
              minWidth,
              widthRange,
          )
          fillWidthOnly.forEach { child -> child.measure(width, heightRange.last) }
          val height = getStretchedSize(
              (own + fillWidthOnly).map { child -> child.height },
              minHeight,
              heightRange,
          )
          fillHeight.forEach { child -> child.measure(widthRange.last, height) }
          val measured = own + fillWidthOnly + fillHeight
          val fullWidth = getStretchedSize(
              measured.map { child -> child.width },
              minWidth,
              widthRange,
          )
          val fullHeight = getStretchedSize(
              measured.map { child -> child.height },
              minHeight,
              heightRange,
          )
          fillBoth.forEach { child -> child.measure(fullWidth, fullHeight) }
          val size = getSize(children, constraints)
          children.forEach { child -> align(child, size) }
          return size
      }

      private fun isFillWidth(layout: Layout): Boolean {
          return layout.width
              .isFill()
      }

      private fun isFillHeight(layout: Layout): Boolean {
          return layout.height
              .isFill()
      }

      private fun getSize(children: List<ContainerChild>, constraints: Constraints): IntSize {
          val contentSize = IntSize(
              width = children.maxOfOrNull { child -> child.width } ?: 0,
              height = children.maxOfOrNull { child -> child.height } ?: 0,
          )
          return constraints.constrain(contentSize)
      }

      private fun align(child: ContainerChild, size: IntSize) {
          child.offset = IntOffset(
              x = horizontal.getOffset(size.width, child.width),
              y = vertical.getOffset(size.height, child.height),
          )
      }
  }
  ```
  В `container/arrangement/ContainerArrangementExt.kt` перед `ContainerArrangement.Horizontal.toLinearArrangement` добавить:
  ```kotlin
  internal fun ContainerArrangement.createMeasurer(density: Density): ContainerMeasurer {
      return when (this) {
          is ContainerArrangement.Horizontal -> LinearMeasurer(toLinearArrangement(density))
          is ContainerArrangement.Vertical -> LinearMeasurer(toLinearArrangement(density))
          is ContainerArrangement.HorizontalWrap -> LinearMeasurer(toLinearArrangement(density))
          is ContainerArrangement.VerticalWrap -> LinearMeasurer(toLinearArrangement(density))
          is ContainerArrangement.Overlay -> OverlayMeasurer(horizontal.toAxisAlignment(), vertical.toAxisAlignment())
      }
  }
  ```
  Файл `container/position/CreateEdgeArea.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.position

  import androidx.compose.foundation.layout.PaddingValues
  import androidx.compose.foundation.layout.calculateEndPadding
  import androidx.compose.foundation.layout.calculateStartPadding
  import androidx.compose.ui.layout.MeasureScope
  import androidx.compose.ui.unit.IntSize

  internal fun MeasureScope.createEdgeArea(contentSize: IntSize, contentPadding: PaddingValues): PinnedArea {
      val start = contentPadding.calculateStartPadding(layoutDirection)
          .roundToPx()
      val end = contentPadding.calculateEndPadding(layoutDirection)
          .roundToPx()
      val top = contentPadding.calculateTopPadding()
          .roundToPx()
      val bottom = contentPadding.calculateBottomPadding()
          .roundToPx()
      return PinnedArea(
          horizontal = -start..contentSize.width + end,
          vertical = -top..contentSize.height + bottom,
          density = this,
      )
  }
  ```
  Файл `container/arrangement/ContainerMeasurePolicy.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.layout.PaddingValues
  import androidx.compose.ui.layout.AlignmentLine
  import androidx.compose.ui.layout.FirstBaseline
  import androidx.compose.ui.layout.IntrinsicMeasurable
  import androidx.compose.ui.layout.IntrinsicMeasureScope
  import androidx.compose.ui.layout.LayoutIdParentData
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.MeasurePolicy
  import androidx.compose.ui.layout.MeasureResult
  import androidx.compose.ui.layout.MeasureScope
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.compose.container.position.PinnedArea
  import io.github.nakulov.uidesign.compose.container.position.createEdgeArea
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference

  // contentPadding — отступы самого контейнера: закреплённый ребёнок может отсчитывать место от его края, а не от
  // содержимого. Свой Layout ребёнок передаёт через Modifier.layoutId.
  internal class ContainerMeasurePolicy(
      private val arrangement: ContainerArrangement,
      private val contentPadding: PaddingValues,
  ) : MeasurePolicy {

      override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
          val children = measurables.map { measurable -> ContainerChild(measurable, density = this) }
          val (pinned, flowing) = children.partition { child -> child.isPinned }
          val size = arrangement.createMeasurer(density = this)
              .produceSize(flowing, constraints)
          // После размера контейнера: закреплённые дети на него не влияют.
          pinned.forEach { child ->
              measurePinned(
                  child,
                  size,
                  scope = this,
              )
          }
          // Compose сам берёт линию самого верхнего текста, закреплённые дети тоже в счёт. Чтобы метка в углу не сбивала
          // baseline, контейнер с закреплёнными задаёт линию по остальным.
          val textLines = if (pinned.isEmpty()) emptyMap() else createTextLines(flowing)
          return layout(
              size.width,
              size.height,
              textLines,
          ) {
              // Порядок детей — порядок слоёв, в том числе для закреплённых. При письме справа налево placeRelative
              // отсчитывает место справа.
              children.forEach { child ->
                  child.placeable
                      .placeRelative(child.offset)
              }
          }
      }

      // Внешний контейнер спрашивает ширину, когда она нужна ему до измерения. Ответ по умолчанию раскладывал бы всех
      // детей заново.
      override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int {
          val widths = measurables.filterNot { measurable -> isPinned(measurable) }
              .map { measurable -> measurable.maxIntrinsicWidth(Constraints.Infinity) }
          return arrangement.getContentWidth(widths, density = this)
      }

      private fun createTextLines(children: List<ContainerChild>): Map<AlignmentLine, Int> {
          val lines = children.mapNotNull { child -> child.findTextLine() }
          return mapOf(FirstBaseline to (lines.minOrNull() ?: AlignmentLine.Unspecified))
      }

      private fun isPinned(measurable: IntrinsicMeasurable): Boolean {
          val layoutIdData = measurable.parentData as? LayoutIdParentData
          val layout = layoutIdData?.layoutId as? Layout
          return layout?.position is LayoutPosition.Pinned
      }

      private fun measurePinned(
          child: ContainerChild,
          contentSize: IntSize,
          scope: MeasureScope,
      ) {
          val layout = child.layout
          val pinned = layout.position as? LayoutPosition.Pinned ?: return
          val area = when (pinned.relativeTo) {
              LayoutPinReference.Edge -> scope.createEdgeArea(contentSize, contentPadding)

              LayoutPinReference.Content -> PinnedArea(
                  horizontal = 0..contentSize.width,
                  vertical = 0..contentSize.height,
                  density = scope,
              )
          }
          child.measure(area.getConstraints(layout, pinned))
          child.offset = area.getOffset(pinned, IntSize(child.width, child.height))
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*LinearMeasurerSpec*' --tests '*OverlayMeasurerSpec*' --tests '*ContainerMeasurePolicySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] Дети располагаются по модели `arrangement` — проверено спеками
- [x] Крайние случаи обработаны: `fill` в `hug`, `min` больше соседей и контейнера, `fill` вдоль рядом с `fill` поперёк, `fill` внутри прокрутки, `fixed` больше контейнера, ребёнок без текста и вложенный контейнер при `baseline`, письмо справа налево, ребёнок не применил `modifier`, детей нет

## PR 5: `ContainerView` рисует контейнер из модели
**Объём:** модуль `uidesign-compose-container` — события, компонент; ≈ 6 файлов

### Задача 11: событие контейнера становится `ContainerInteraction`
- Создать: `container/event/ContainerEventExt.kt` — перевод события
- Создать: `container/event/CreateContainerEventConsumer.kt` — получатель событий контейнера
- Создать: `containerTest/event/CreateContainerEventConsumerSpec.kt` — `Click`, `LongPress`

- [ ] 1. Тест: оба события. Файл `containerTest/event/CreateContainerEventConsumerSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.event

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.components.container.ContainerEvent
  import io.github.nakulov.uidesign.components.container.ContainerInteraction
  import io.github.nakulov.uidesign.runtime.Interaction
  import io.github.nakulov.uidesign.runtime.JsonPayload
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.serialization.json.JsonPrimitive

  class CreateContainerEventConsumerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val interactionConsumer = mockk<(Interaction) -> Unit> {
          justRun { this@mockk.invoke(any()) }
      }
      val click = ContainerEvent.Click(payload = JsonPayload(json = JsonPrimitive(value = "openProduct")))
      val longPress = ContainerEvent.LongPress(payload = JsonPayload(json = JsonPrimitive(value = "copyLink")))

      withGivens(
          nameFn = { case -> "событие: ${case.arg1}" },
          case(arg1 = click, arg2 = ContainerInteraction.Click(event = click)),
          case(arg1 = longPress, arg2 = ContainerInteraction.LongPress(event = longPress)),
      ) { event, interaction ->
          `when` {
              createContainerEventConsumer(interactionConsumer).invoke(event)
              then {
                  verifySequence { interactionConsumer(interaction) }
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код: перевод события.
  Файл `container/event/ContainerEventExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.event

  import io.github.nakulov.uidesign.components.container.ContainerEvent
  import io.github.nakulov.uidesign.components.container.ContainerInteraction

  internal fun ContainerEvent.toInteraction(): ContainerInteraction {
      return when (this) {
          is ContainerEvent.Click -> ContainerInteraction.Click(event = this)
          is ContainerEvent.LongPress -> ContainerInteraction.LongPress(event = this)
      }
  }
  ```
  Файл `container/event/CreateContainerEventConsumer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.event

  import io.github.nakulov.uidesign.components.container.ContainerEvent
  import io.github.nakulov.uidesign.runtime.Interaction

  // Отдельная функция, а не лямбда в ContainerView: код внутри @Composable тесты не проверяют.
  internal fun createContainerEventConsumer(interactionConsumer: (Interaction) -> Unit): (ContainerEvent) -> Unit {
      return { event -> interactionConsumer(event.toInteraction()) }
  }
  ```
- [ ] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*CreateContainerEventConsumerSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 12: `ContainerView`
- Изменить: `gradle/libs.versions.toml:24` — библиотека `uidesign-renderers`
- Изменить: `uidesign-compose-container/build.gradle.kts:8` — зависимость
- Создать: `container/ContainerView.kt` — компонент

Тест: не применим — `@Composable` не входит в покрытие (`docs/project/deviations.md`, `KT-TEST-7`), расчёты и события проверены в задачах 3–11. Вид и нажатия — ручная проверка в приёмке.

- [ ] 1. Код: зависимость и компонент.
  В `gradle/libs.versions.toml` после строки `uidesign-models` раздела `[libraries]` добавить:
  ```toml
  uidesign-renderers = { module = "io.github.nakulov:uidesign-renderers", version.ref = "uidesign" }
  ```
  В `uidesign-compose-container/build.gradle.kts` после `api(projects.uidesignComposeCore)` добавить:
  ```kotlin
              api(libs.uidesign.renderers)
  ```
  Файл `container/ContainerView.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.key
  import androidx.compose.runtime.remember
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.layout.Layout
  import androidx.compose.ui.layout.layoutId
  import io.github.nakulov.uidesign.components.container.Container
  import io.github.nakulov.uidesign.compose.container.arrangement.ContainerMeasurePolicy
  import io.github.nakulov.uidesign.compose.container.event.createContainerEventConsumer
  import io.github.nakulov.uidesign.compose.core.component.makeComponent
  import io.github.nakulov.uidesign.compose.core.padding.toPaddingValues
  import io.github.nakulov.uidesign.core.component.ComponentRenderers
  import io.github.nakulov.uidesign.core.component.Render
  import io.github.nakulov.uidesign.runtime.Interaction

  /**
   * Рисует контейнер [component] и располагает его детей.
   *
   * Детей рисуют [renderers]. Каждый ребёнок должен применить `modifier`, который получил: через него контейнер узнаёт
   * размеры и закрепление ребёнка. Ребёнок, который его не применил, стоит в потоке по содержимому.
   *
   * [interactionConsumer] получает нажатия всего дерева: на сам контейнер — `ContainerInteraction`, на ребёнка со своим
   * `click` — только событие ребёнка.
   *
   * Ленивому списку и `BoxWithConstraints` с высотой `fill` задайте ширину `fixed` или `fill`, если рядом стоит ребёнок с
   * шириной `fill`. То же — контейнеру, внутри которого они лежат. Иначе их ширина нужна до измерения, а сообщить её они
   * не могут: Compose завершится ошибкой.
   */
  @Composable
  public fun ContainerView(
      component: Container,
      renderers: ComponentRenderers,
      modifier: Modifier,
      interactionConsumer: (Interaction) -> Unit,
  ) {
      val arrangement = component.arrangement
      val padding = component.padding
      val measurePolicy = remember(arrangement, padding) {
          ContainerMeasurePolicy(arrangement, padding.toPaddingValues())
      }
      val containerModifier = modifier.makeComponent(
          component,
          component.events,
          eventConsumer = createContainerEventConsumer(interactionConsumer),
      )
      Layout(
          content = {
              component.children
                  ?.forEachIndexed { index, child ->
                      // По id ребёнок узнаётся, когда рядом вставили соседа: его состояние не сбрасывается.
                      key(child.id ?: index) {
                          renderers.Render(
                              child,
                              Modifier.layoutId(child.layout),
                              interactionConsumer,
                          )
                      }
                  }
          },
          containerModifier,
          measurePolicy,
      )
  }
  ```
- [ ] 2. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [ ] 3. Коммит

### Приёмка
- [ ] Запустить `./gradlew :uidesign-compose-core:check :uidesign-compose-container:check --parallel` — `BUILD SUCCESSFUL`, порог покрытия 100 в обоих модулях
- [ ] Крайние случаи обработаны: у модели нет детей, у ребёнка нет `id`
- [ ] Ручная проверка до PR, временный код в репозиторий не попадает. Собрать `Container` по образцу `ContainerProductCardSample.json` из `ui-design-system`: фото, название и цена — вложенные `Container` с разным фоном, крестик — `Container` с `click` и `pinned` справа сверху. `ComponentRenderers` — временный, его `Container` вызывает `ContainerView`
  - на десктопе и на Android фото, название и цена стоят в колонке, крестик — в правом верхнем углу
  - нажатие на крестик — приходит только его событие, нажатие на карточку — событие карточки
  - на Android волна от нажатия расходится от пальца и не выходит за скруглённые углы (осталось от #50)
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
Нет.

## После завершения
Нет.
