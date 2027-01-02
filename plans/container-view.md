# Контейнер из модели Container рисуется и располагает детей одним вызовом ContainerView

**Цель:** компонент `ContainerView` рисует модель `Container` и располагает её детей так, как описано в контракте.
**Архитектура:** размер одного ребёнка по его `layout` считает `uidesign-compose-core` (`ARCH-1`). Новый модуль `uidesign-compose-container` делит место между детьми своей раскладкой на `Layout` из Compose и ставит закреплённых. Детей рисует `ComponentRenderers`, который приходит параметром.
**Стек:** Kotlin Multiplatform (десктоп, Android), Compose Multiplatform 1.13.0, `uidesign-models` и `uidesign-renderers` 0.3.0, Kotest с KotestKit, MockK.

---

## Ограничения
- Не трогать: `uidesign-compose-sample/` — на сэмпл другие планы (журнал груминга); временный код ручной проверки в PR не входит
- Не трогать: поведение `makeLayout` и `makeComponent` — ими уже пользуются готовые части
- Не входит: реализация `ComponentRenderers` — задача #59
- Тесты — только unit, на обычных данных и моках `mockk`, только в `commonTest`. `ImageComposeScene` и других тестов, которые запускают Compose, `desktopTest` и сборщиков координат в модуле контейнера нет (решение пользователя, 2027-01-02). Моками не проверить — остановиться и спросить пользователя
- Не трогать: тесты на сцене Compose, которые уже есть в `uidesign-compose-core`, — не образец; убирает их другая задача
- Отступление: `KT-NAME-3` — расширения модели `X` лежат в `XExt.kt`, в файле может быть несколько функций — согласовано: `docs/project/deviations.md`
- Отступление: `KT-NAME-6` — функция `ContainerView` названа с заглавной буквы, как принято в Compose — согласовано: `docs/project/deviations.md`
- Отступление: `KT-NAME-12` — спеки, которым не нужен экран, лежат в `commonTest` и запускаются ещё и на Android JVM — согласовано: `docs/project/deviations.md`
- Отступление: `KT-FUN-1` — `MeasureScope.measure` и `IntrinsicMeasureScope.maxIntrinsicWidth` в `ContainerMeasurePolicy` — расширения внутри класса: так они объявлены в интерфейсе Compose `MeasurePolicy`, иначе их не переопределить — согласовано: в плане, 2027-01-02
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
  - в модуле контейнера нет тестов, которые запускают Compose
  - карточка товара проверена глазами на десктопе и Android
  - глазами проверены письмо справа налево, прокрутка, ленивый список и вложенный контейнер при `baseline`

## Контекст
- Задействованные файлы:
  - `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core/component/ComponentModifierExt.kt:27` — `makeComponent` для нажимаемого компонента
  - `…/core/layout/LayoutModifierExt.kt:19` — `makeLayout`; `Fixed` — `requiredWidth`, поэтому такому ребёнку место не ограничивают; `min` — `widthIn`, он не может превысить место, которое дал родитель
  - `…/core/layout/LayoutDimensionExt.kt:10` — `toMinDp`, `toMaxDp`, `toBoundedDp`, сейчас `internal`
  - `…/core/layout/LayoutExt.kt:9` — готовые `Layout.fillWidth`, `fillHeight`, `fill`, `hug`
  - `…/core/padding/PaddingExt.kt:7` — `toPaddingValues`
  - `docs/project/deviations.md:12` — «Compose не тестируем, вид проверяем запуском сэмпла»
- Паттерны: функции к модели `X` — в `XExt.kt` (`LAYOUT-2`); перевод в пиксели получает `density: Density` параметром (`…/core/elevation/ElevationStyleExt.kt:14`); `layout` ребёнка передаётся готовым `Modifier.layoutId` из Compose, своего модификатора нет
- Зависимости: `uidesign-renderers` 0.3.0 — новая строка каталога, версия общая с `uidesign-models`; репозиторий и фильтр `uidesign-.*` в `settings.gradle.kts` уже подходят
- PR 1–3 влиты в `long/58-container-view` (#63, #64, #66). Прежний PR 4 (#67) закрыт без слияния: раскладка лежала в одном пакете, а проверяла её сцена Compose
- Код PR 4–7 собран в отдельной копии проекта: `check` проходит после каждого из PR 4–7 и отдельно после задачи 13. На устройстве Android не проверялось

## Структура файлов
Карта пакетов `uidesign-compose-container`:
- `io.github.nakulov.uidesign.compose.container` — компонент `ContainerView`
- `….container.arrangement` — сборка раскладки из модели `arrangement`
- `….container.arrangement.measuring` — измерение ребёнка, общее для всех раскладок
- `….container.arrangement.linear` — раскладка строками
- `….container.arrangement.overlay` — раскладка наложением
- `….container.arrangement.alignment` — выравнивание: положение вдоль оси и по базовой линии
- `….container.arrangement.distribution` — распределение детей и строк вдоль оси
- `….container.position` — место закреплённого ребёнка
- `….container.event` — события контейнера
- Зависимости без циклов: `arrangement` → `linear`, `overlay`, `measuring`, `position`; `linear`, `overlay` → `measuring`, `alignment`; `linear` → `distribution` → `alignment`
- Источник структуры: `docs/project/layout.md` (`LAYOUT-4`), внутри `arrangement` — `COM-PKG-1`, `COM-PKG-2`, `COM-PKG-3`

Сокращения путей:
- `core` = `uidesign-compose-core/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/core`
- `coreTest` = `uidesign-compose-core/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/core`
- `container` = `uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container`
- `containerTest` = `uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container`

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
- Создать: `container/arrangement/CreateFillSizes.kt` — деление места между `fill`
- Создать: `containerTest/arrangement/CreateFillSizesSpec.kt`, `CreateFillSizesSpecData.kt` — `min`, `max`, остаток
- Создать: `container/arrangement/LinearArrangement.kt` — раскладка строками, одинаковая для обеих осей
- Создать: `container/arrangement/alignment/ContainerHorizontalAlignmentExt.kt`, `ContainerVerticalAlignmentExt.kt`, `ContainerRowAlignmentExt.kt` — перевод выравнивания
- Создать: `container/arrangement/distribution/ContainerHorizontalDistributionExt.kt`, `ContainerVerticalDistributionExt.kt`, `ContainerLineDistributionExt.kt` — перевод распределения
- Создать: `container/arrangement/ContainerArrangementExt.kt` — перевод `arrangement`; вход: `toLinearArrangement(density): LinearArrangement`, `getContentWidth(widths, density): Int`
- Создать: `containerTest/arrangement/ContainerArrangementExtSpec.kt`, `ContainerArrangementExtSpecData.kt` — перевод моделей, ширина по детям

PR 3, место ребёнка на числах:
- Создать: `container/arrangement/CreateLineRanges.kt` — разбиение на строки
- Создать: `containerTest/arrangement/CreateLineRangesSpec.kt`, `CreateLineRangesSpecData.kt` — перенос
- Создать: `container/arrangement/GetStretchedSize.kt` — размер `fill` по остальным детям
- Создать: `containerTest/arrangement/GetStretchedSizeSpec.kt`, `GetStretchedSizeSpecData.kt` — `min`, границы контейнера
- Создать: `container/arrangement/alignment/BaselineAlignment.kt` — общая базовая линия
- Создать: `containerTest/arrangement/alignment/BaselineAlignmentSpec.kt`, `BaselineAlignmentSpecData.kt` — линия на числах
- Создать: `container/position/AxisPin.kt` — закрепление по одной оси
- Создать: `container/position/LayoutPinHorizontalExt.kt`, `LayoutPinVerticalExt.kt` — перевод закрепления
- Создать: `container/position/PinnedArea.kt` — область закрепления; вход: `getConstraints(layout, pinned): Constraints`, `getOffset(pinned, size): IntOffset`
- Создать: `containerTest/position/PinnedAreaSpec.kt`, `PinnedAreaSpecData.kt` — стороны, центр, растяжение

PR 4, влитая часть по правилам (`PR 2` и `PR 3` выше называют прежние пути):
- Перенести: `container/arrangement/LinearArrangement.kt`, `CreateLineRanges.kt` → `container/arrangement/linear/`
- Перенести и изменить: `container/arrangement/CreateFillSizes.kt:12` → `container/arrangement/linear/` — ветки `if` на своих строках
- Перенести: `container/arrangement/GetStretchedSize.kt` → `container/arrangement/measuring/`
- Перенести: `containerTest/arrangement/CreateFillSizesSpec.kt`, `CreateFillSizesSpecData.kt`, `CreateLineRangesSpec.kt`, `CreateLineRangesSpecData.kt` → `containerTest/arrangement/linear/`
- Перенести: `containerTest/arrangement/GetStretchedSizeSpec.kt`, `GetStretchedSizeSpecData.kt` → `containerTest/arrangement/measuring/`
- Изменить: `container/arrangement/ContainerArrangementExt.kt:10`, `containerTest/arrangement/ContainerArrangementExtSpec.kt:17` — импорт `LinearArrangement`
- Изменить: `docs/project/deviations.md:12` — запрет тестов, которые запускают Compose

PR 5, строка и колонка:
- Создать: `container/arrangement/measuring/ContainerChild.kt` — измеряемый ребёнок
- Создать: `container/arrangement/measuring/ContainerPlacement.kt` — размер контейнера с местами детей
- Создать: `container/arrangement/measuring/ContainerMeasurer.kt` — общий вид раскладки; вход: `createPlacement(children, constraints): ContainerPlacement`
- Создать: `containerTest/arrangement/measuring/ContainerChildSpec.kt`, `ContainerChildSpecData.kt` — место ребёнка, базовая линия; дети на моках для всех спек раскладки
- Создать: `container/arrangement/linear/LinearChild.kt` — ребёнок относительно оси раскладки
- Создать: `container/arrangement/linear/LinearLine.kt` — одна строка детей
- Создать: `container/arrangement/linear/LinearMeasurer.kt` — раскладка строками
- Создать: `containerTest/arrangement/linear/LinearMeasurerSpec.kt`, `LinearMeasurerSpecData.kt` — строки, колонки, перенос

PR 6, раскладка по модели `arrangement`:
- Создать: `container/arrangement/overlay/OverlayMeasurer.kt` — наложение
- Создать: `containerTest/arrangement/overlay/OverlayMeasurerSpec.kt`, `OverlayMeasurerSpecData.kt` — наложение
- Изменить: `container/arrangement/measuring/ContainerChild.kt` — закрепление ребёнка; вход: `pinned: LayoutPosition.Pinned?`
- Создать: `container/arrangement/measuring/IntrinsicMeasurableExt.kt` — чтение `Layout` ребёнка; вход: `getLayout(): Layout`
- Создать: `container/position/CreateEdgeArea.kt` — область закрепления от края
- Изменить: `container/arrangement/ContainerArrangementExt.kt:13` — выбор раскладки; вход: `createMeasurer(density): ContainerMeasurer`
- Изменить: `containerTest/arrangement/ContainerArrangementExtSpec.kt`, `ContainerArrangementExtSpecData.kt` — выбор раскладки
- Создать: `container/arrangement/ContainerMeasurePolicy.kt` — раскладка целиком
- Создать: `containerTest/arrangement/ContainerMeasurePolicySpec.kt`, `ContainerMeasurePolicySpecData.kt` — `pinned`, линия текста, ответ о ширине

PR 7, компонент:
- Создать: `container/event/ContainerEventExt.kt` — событие контейнера в `ContainerInteraction`; вход: `toInteraction(): ContainerInteraction`
- Создать: `container/event/CreateContainerEventConsumer.kt` — получатель событий контейнера
- Создать: `containerTest/event/CreateContainerEventConsumerSpec.kt` — `Click`, `LongPress`
- Изменить: `gradle/libs.versions.toml:24` — библиотека `uidesign-renderers`
- Изменить: `uidesign-compose-container/build.gradle.kts:8` — зависимость от `uidesign-renderers`
- Создать: `container/ContainerView.kt` — компонент; вход: `ContainerView(component, renderers, modifier, interactionConsumer)`
- Удалить: `container/arrangement/distribution/ContainerLineDistributionExt.kt` — расширение знало о контейнере (`ARCH-3`)
- Изменить: `container/arrangement/ContainerArrangementExt.kt` — распределение строк собирает `createLineDistribution`: здесь известны и `lineDistribution`, и `alignment` (код задачи 5 ниже — прежний)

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
  - базовую линию вложенного контейнера Compose берёт по самому верхнему тексту среди всех его детей, закреплённых тоже, а «текста нет» у вложенного контейнера принимает за самую верхнюю линию. Поэтому контейнер всегда задаёт линию сам — по первому по порядку ребёнку в потоке, у которого есть текст: контракт говорит «по базовой линии своего первого текста». Опыт: текст под фото с закреплённой меткой, заголовок рядом вставал на 43 вместо 38
  - граница: ленивый список и `BoxWithConstraints` о ширине не отвечают, Compose завершается ошибкой. Им задают ширину; написано в KDoc `ContainerView`, проверяется вручную
  - граница: при переносе ребёнок `hug` × `fill` поперёк берёт размер самого большого ребёнка из всех строк, а не из своей. Строки известны только после его измерения. В `horizontalWrap` высота соседей `fill` по ширине при этом не в счёт. Детей без `fill` нет — спрашивается ширина, как в строке без переноса, и ребёнок получает высоту своей строки
  - порядок измерения уточнён при плане. В груминге: «без `fill` → `fill` вдоль → `fill` поперёк». В нём разделитель `fixed` × `fill` рядом с `fill` вдоль строки не учитывался бы при делении места, и строка вышла бы за край. Теперь известный размер вдоль оси (`fixed`, `min`, спрошенная ширина) резервируется заранее
  - ребёнок `fill` поперёк при `baseline` стоит у верха строки: он занимает её целиком, выравнивать нечего
  - при переносе `fill` занимает в строке место `min`, но не меньше пикселя; остаток строки делится после разбиения
  - своё распределение вместо `Arrangement` из Compose: `Arrangement.spacedBy` не даёт ребёнку выйти за край и накладывает детей друг на друга, когда места не хватает
  - событие превращает в `ContainerInteraction` отдельная функция: код внутри `@Composable` не входит в покрытие (`ARCH-5`)
  - раскладка возвращает размер и места одним значением `ContainerPlacement`, а не пишет места в ребёнка: спека сравнивает результат с литералом через `shouldReturnTest`, собирать координаты не нужно. Изменено при переписывании плана, 2027-01-02
  - ребёнок в спеке — мок `Measurable`: он отвечает только на то место, которое раскладка должна ему дать, и только один раз. Другое место или второе измерение роняет тест
  - `ContainerMeasurePolicy` проверяется моками `MeasureScope` и `PlacementScope`: спека перехватывает блок размещения и сверяет вызовы через `verifySequence`. Проверено опытом, исключение из правил не понадобилось
  - что зависит от самого Compose — письмо справа налево, прокрутка, ленивый список, вложенный контейнер — проверяется вручную в приёмке PR 7. В груминге: «`desktopTest` через `ImageComposeScene`»; изменено при плане, согласовано 2027-01-02
- Как вписывается в систему: первый компонент библиотеки; следующие повторяют его устройство — `makeComponent`, `renderers`, `interactionConsumer`
- Обратная совместимость: нужна — публичные функции `core` только добавляются
- Запасной: нет — подход проверен в копии проекта
- Отклонено: спеки раскладки на `ImageComposeScene` — проект Compose не тестирует (`docs/project/deviations.md`), а сборщик координат — логика в тесте (`KT-TEST-6`); `CompositionLocal` для `renderers` — забытый падает на экране; лямбда рисования ребёнка — при изменении `Render` правится каждый вызов (`ARCH-6`); `Row`, `Column`, `FlowRow`, `FlowColumn`, `Box` и смешанный вариант — `fill` в `hug` растягивает контейнер до места родителя; `ConstraintLayout` — устарел, `max` и `baseline` без текста неверны; `FlexBox` — падает на `BoxWithConstraints`, не учитывает `max`; раскладка совсем без вопроса о ширине — колонка `hug` с фото во всю высоту и кнопкой во всю ширину выходит 300 вместо 80; расчёт `pinned` в `core` — расширение знало бы о родителе (`ARCH-3`)

## Технические детали
- Структуры данных и изменения: `LinearArrangement` — `orientation`, `isWrap`, `isBaseline`, `alignment`, `distribution`, `lineDistribution`. `AxisDistribution` — `Packed(gap, position)` или `SpaceBetween`. `AxisPin` — `Start`, `Center`, `End`, `Stretch`. `ContainerPlacement` — `size` и `offsets`, места в порядке переданных детей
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
- PR 4: влитая часть контейнера соответствует правилам
  - [x] Задача 10: раскладка строк лежит в своих пакетах
  - [x] Задача 11: правила проекта запрещают тесты, которые запускают Compose
  - [x] Приёмка
- PR 5: строка и колонка считают места детей
  - [x] Задача 12: раскладка строками
  - [x] Приёмка
- PR 6: дети располагаются по модели `arrangement`
  - [x] Задача 13: наложение
  - [x] Задача 14: раскладка целиком
  - [x] Приёмка
- PR 7: `ContainerView` рисует контейнер из модели
  - [x] Задача 15: событие контейнера становится `ContainerInteraction`
  - [x] Задача 16: `ContainerView`
  - [x] Приёмка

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

## PR 4: влитая часть контейнера соответствует правилам
**Объём:** модуль `uidesign-compose-container` — переносы по пакетам; `docs/project/deviations.md`; ≈ 4 файла в лимите, ещё 9 — перенос без правок, кроме `package`

### Задача 10: раскладка строк лежит в своих пакетах
- Перенести: `container/arrangement/LinearArrangement.kt`, `CreateLineRanges.kt`, `CreateFillSizes.kt` → `container/arrangement/linear/`
- Перенести: `container/arrangement/GetStretchedSize.kt` → `container/arrangement/measuring/`
- Перенести: `containerTest/arrangement/CreateFillSizesSpec.kt`, `CreateFillSizesSpecData.kt`, `CreateLineRangesSpec.kt`, `CreateLineRangesSpecData.kt` → `containerTest/arrangement/linear/`
- Перенести: `containerTest/arrangement/GetStretchedSizeSpec.kt`, `GetStretchedSizeSpecData.kt` → `containerTest/arrangement/measuring/`
- Изменить: `container/arrangement/CreateFillSizes.kt:12` — ветки `if` на своих строках
- Изменить: `container/arrangement/ContainerArrangementExt.kt:10`, `containerTest/arrangement/ContainerArrangementExtSpec.kt:17` — импорт `LinearArrangement`

Вид — рефакторинг без изменения поведения: проверки в спеках остаются прежними, меняются только пакеты и импорты.

- [x] 1. Перенести файлы, по одной команде:
  ```
  mkdir -p uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/{linear,measuring}
  mkdir -p uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/{linear,measuring}
  git mv uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/{LinearArrangement,CreateLineRanges,CreateFillSizes}.kt uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/linear/
  git mv uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/GetStretchedSize.kt uidesign-compose-container/src/commonMain/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/measuring/
  git mv uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/{CreateFillSizesSpec,CreateFillSizesSpecData,CreateLineRangesSpec,CreateLineRangesSpecData}.kt uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/linear/
  git mv uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/{GetStretchedSizeSpec,GetStretchedSizeSpecData}.kt uidesign-compose-container/src/commonTest/kotlin/io/github/nakulov/uidesign/compose/container/arrangement/measuring/
  ```
- [x] 2. Первая строка каждого перенесённого файла — новый пакет.
  В семи файлах `linear/`, основных и тестовых:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.linear
  ```
  В трёх файлах `measuring/`, основном и тестовых:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring
  ```
- [x] 3. Импорт в `container/arrangement/ContainerArrangementExt.kt` — после импорта `distribution.toAxisDistribution`, в `containerTest/arrangement/ContainerArrangementExtSpec.kt` — после импорта `distribution.AxisDistribution`:
  ```kotlin
  import io.github.nakulov.uidesign.compose.container.arrangement.linear.LinearArrangement
  ```
- [x] 4. В `container/arrangement/linear/CreateFillSizes.kt` последний `return` функции `createFillSizes` заменить на:
  ```kotlin
      return sizes.mapIndexed { index, size ->
          if (index in growing) {
              size + 1
          } else {
              size
          }
      }
  ```
- [x] 5. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит. `task commit` не берёт удаления старых путей после `git mv`. Если `git status --short` после коммита показывает строки `D`, добавить их: `git add --update uidesign-compose-container`, затем `git commit --amend --no-edit`. В итоге `git status --short` этих строк не показывает

### Задача 11: правила проекта запрещают тесты, которые запускают Compose
- Изменить: `docs/project/deviations.md:12` — причина отступления `KT-TEST-7`

Тест: не применим — документ без логики.

- [x] 1. Строку 12 таблицы заменить на:
  ```
  | `KT-TEST-7` | функции `@Composable` в модулях библиотеки не входят в подсчёт покрытия | Compose не тестируем: `ImageComposeScene` и других тестов, которые запускают Compose, не пишем; вид проверяем запуском сэмпла |
  ```
- [x] 2. Коммит

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] В корне пакета `arrangement` остались только `ContainerArrangementExt.kt` и его спека с данными
- [x] Поведение прежнее: в спеках изменились только `package` и `import`

## PR 5: строка и колонка считают места детей
**Объём:** модуль `uidesign-compose-container` — измерение ребёнка, раскладка строками; ≈ 10 файлов

### Задача 12: раскладка строками
- Создать: `container/arrangement/measuring/ContainerChild.kt` — измеряемый ребёнок
- Создать: `container/arrangement/measuring/ContainerPlacement.kt` — размер контейнера с местами детей
- Создать: `container/arrangement/measuring/ContainerMeasurer.kt` — общий вид раскладки
- Создать: `container/arrangement/linear/LinearChild.kt` — ребёнок относительно оси раскладки
- Создать: `container/arrangement/linear/LinearLine.kt` — одна строка детей
- Создать: `container/arrangement/linear/LinearMeasurer.kt` — раскладка строками
- Создать: `containerTest/arrangement/measuring/ContainerChildSpec.kt`, `ContainerChildSpecData.kt` — место ребёнка, базовая линия; дети на моках
- Создать: `containerTest/arrangement/linear/LinearMeasurerSpec.kt`, `LinearMeasurerSpecData.kt` — строки, колонки, перенос

Задача не делится: ветки `ContainerChild` покрывает только раскладка, без неё порог покрытия 100 не набирается.

- [x] 1. Тест: место ребёнка, строки и колонки в месте 300 × 300.
  Файл `containerTest/arrangement/measuring/ContainerChildSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring

  import androidx.compose.ui.layout.AlignmentLine
  import androidx.compose.ui.layout.FirstBaseline
  import androidx.compose.ui.layout.LayoutIdParentData
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.Placeable
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.Density
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.core.layout.fillWidth
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
  import io.github.nakulov.uidesign.foundation.size.Size
  import io.mockk.every
  import io.mockk.mockk

  private const val SECOND_MEASURE = "Ребёнок измерен второй раз"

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

  fun makePlaceable(size: IntSize): Placeable {
      return makeTextPlaceable(size, AlignmentLine.Unspecified)
  }

  fun makeTextPlaceable(size: IntSize, baseline: Int): Placeable {
      return mockk {
          every { width } returns size.width
          every { height } returns size.height
          every { this@mockk[FirstBaseline] } returns baseline
      }
  }

  // Ребёнок знает один ответ: в месте constraints он становится placeable. Другое место, второе измерение и вопрос о
  // ширине роняют тест, поэтому спека проверяет и то, какое место раскладка дала ребёнку.
  fun makeMeasurable(
      layout: Layout,
      constraints: Constraints,
      placeable: Placeable,
  ): Measurable {
      val layoutIdData = makeLayoutIdData(layout)
      return mockk {
          every { parentData } returns layoutIdData
          every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
      }
  }

  // Компонент не применил modifier, поэтому своего Layout контейнеру не передал.
  fun makeMeasurableWithoutLayout(): Measurable {
      return mockk {
          every { parentData } returns null
      }
  }

  internal fun makeChild(
      layout: Layout,
      constraints: Constraints,
      size: IntSize,
  ): ContainerChild {
      val measurable = makeMeasurable(
          layout,
          constraints,
          makePlaceable(size),
      )
      return ContainerChild(measurable, makeDensity())
  }

  internal fun makeHugChild(constraints: Constraints, size: IntSize): ContainerChild {
      return makeChild(
          Layout.hug,
          constraints,
          size,
      )
  }

  internal fun makeFillWidthChild(constraints: Constraints, size: IntSize): ContainerChild {
      return makeChild(
          Layout.fillWidth,
          constraints,
          size,
      )
  }

  internal fun makeTextChild(
      constraints: Constraints,
      size: IntSize,
      baseline: Int,
  ): ContainerChild {
      val measurable = makeMeasurable(
          Layout.hug,
          constraints,
          makeTextPlaceable(size, baseline),
      )
      return ContainerChild(measurable, makeDensity())
  }

  // Ребёнок, ширину которого раскладка спрашивает до измерения.
  internal fun makeAskedChild(
      layout: Layout,
      contentWidth: Int,
      constraints: Constraints,
      size: IntSize,
  ): ContainerChild {
      val layoutIdData = makeLayoutIdData(layout)
      val placeable = makePlaceable(size)
      val measurable = mockk<Measurable> {
          every { parentData } returns layoutIdData
          every { maxIntrinsicWidth(Constraints.Infinity) } returns contentWidth
          every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
      }
      return ContainerChild(measurable, makeDensity())
  }

  // Один dp — один пиксель.
  fun makeDensity(): Density {
      return Density(density = 1f)
  }

  fun makeLayoutIdData(layout: Layout): LayoutIdParentData {
      return mockk {
          every { layoutId } returns layout
      }
  }
  ```
  Файл `containerTest/arrangement/measuring/ContainerChildSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec

  class ContainerChildSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val constraints = Constraints(maxWidth = 300, maxHeight = 200)
      val size = IntSize(width = 30, height = 20)

      shouldReturnTest(
          expected = Layout.hug,
          options = TestOptions(name = "ребёнок не применил modifier — в потоке по содержимому"),
      ) {
          ContainerChild(makeMeasurableWithoutLayout(), makeDensity()).layout
      }

      withGivens(
          nameFn = { case -> "базовая линия: ${case.arg1}" },
          case(
              arg1 = "у текста — своя",
              arg2 = makeTextChild(
                  constraints,
                  size,
                  baseline = 15,
              ),
              arg3 = 15,
          ),
          case(
              arg1 = "без текста — нижний край",
              arg2 = makeHugChild(constraints, size),
              arg3 = 20,
          ),
      ) { _, child, expected ->
          shouldReturnTest(expected) {
              child.measure(maxWidth = 300, maxHeight = 200)
              child.baseline
          }
      }

      withGivens(
          nameFn = { case -> "место ребёнка: ${case.arg1}" },
          case(
              arg1 = "fixed не ограничено",
              arg2 = makeFixed(size = 400),
              arg3 = Constraints(maxHeight = 200),
          ),
          case(
              arg1 = "min больше места",
              arg2 = makeMinFill(min = 400),
              arg3 = Constraints(maxWidth = 400, maxHeight = 200),
          ),
      ) { _, width, expectedConstraints ->
          val child = makeChild(
              Layout(width = width, height = makeHug()),
              expectedConstraints,
              IntSize(width = 400, height = 20),
          )
          shouldReturnTest(expected = 400) {
              child.measure(maxWidth = 300, maxHeight = 200)
              child.width
          }
      }
  })
  ```
  Файл `containerTest/arrangement/linear/LinearMeasurerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.linear

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeAskedChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFillWidthChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHug
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHugChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMaxFill
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextChild
  import io.github.nakulov.uidesign.compose.core.layout.fillHeight
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension

  internal fun makeStretchedColumnChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 299), IntSize(width = 80, height = 20)),
          makeChild(
              Layout(width = makeFill(), height = makeFixed(size = 1)),
              Constraints(maxWidth = 80),
              IntSize(width = 80, height = 1),
          ),
      )
  }

  internal fun makeStretchedColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 80, height = 21),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = 20)),
      )
  }

  // Ребёнок 80, fill с min 100 и ещё один fill.
  internal fun makeMinColumnChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 20)),
          makeMinFillChild(),
          makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 270), IntSize(width = 100, height = 10)),
      )
  }

  internal fun makeMinColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 100, height = 40),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 0, y = 20),
              IntOffset(x = 0, y = 30),
          ),
      )
  }

  // Те же дети в колонке шириной 90: fill с min 100 всё равно получает 100.
  internal fun makeNarrowMinColumnChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 90, maxHeight = 300), IntSize(width = 80, height = 20)),
          makeMinFillChild(),
          makeFillWidthChild(Constraints(maxWidth = 90, maxHeight = 270), IntSize(width = 90, height = 10)),
      )
  }

  internal fun makeNarrowMinColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 90, height = 40),
          offsets = listOf(
              IntOffset(x = 10, y = 0),
              IntOffset(x = -10, y = 20),
              IntOffset(x = 0, y = 30),
          ),
      )
  }

  internal fun makeFixedColumnChildren(): List<ContainerChild> {
      return listOf(
          makeChild(
              Layout(width = makeFixed(size = 200), height = makeHug()),
              Constraints(maxHeight = 300),
              IntSize(width = 200, height = 10),
          ),
      )
  }

  internal fun makeFixedColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(size = IntSize(width = 64, height = 10), offsets = listOf(IntOffset(x = -136, y = 0)))
  }

  internal fun makeFillColumnChildren(): List<ContainerChild> {
      return listOf(makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)))
  }

  internal fun makeFillColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(size = IntSize(width = 300, height = 10), offsets = listOf(IntOffset.Zero))
  }

  // Фото во всю высоту и кнопка во всю ширину.
  internal fun makePhotoColumnChildren(): List<ContainerChild> {
      return listOf(
          makeAskedChild(
              layout = Layout.fillHeight,
              contentWidth = 80,
              constraints = Constraints(maxWidth = 300, maxHeight = 280),
              size = IntSize(width = 80, height = 280),
          ),
          makeFillWidthChild(Constraints(maxWidth = 80, maxHeight = 300), IntSize(width = 80, height = 20)),
      )
  }

  internal fun makePhotoColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 80, height = 300),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = 280)),
      )
  }

  // У прокрутки нет границы по высоте.
  internal fun makeScrollColumnChildren(): List<ContainerChild> {
      return listOf(
          makeChild(
              Layout.fillHeight,
              Constraints(maxWidth = 300),
              IntSize(width = 20, height = 15),
          ),
      )
  }

  internal fun makeScrollColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(size = IntSize(width = 20, height = 15), offsets = listOf(IntOffset.Zero))
  }

  internal fun makeScrollRowChildren(): List<ContainerChild> {
      return listOf(
          makeChild(
              Layout(width = makeFixed(size = 20), height = makeFill()),
              Constraints(),
              IntSize(width = 20, height = 15),
          ),
      )
  }

  internal fun makeScrollRowPlacement(): ContainerPlacement {
      return ContainerPlacement(size = IntSize(width = 20, height = 15), offsets = listOf(IntOffset.Zero))
  }

  // Текст высотой 40 и разделитель fill с min 60.
  internal fun makeMinDividerRowChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 299, maxHeight = 300), IntSize(width = 50, height = 40)),
          makeChild(
              Layout(width = makeFixed(size = 1), height = makeMinFill(min = 60)),
              Constraints(maxHeight = 60),
              IntSize(width = 1, height = 60),
          ),
      )
  }

  internal fun makeMinDividerRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 51, height = 60),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 50, y = 0)),
      )
  }

  // Второму ребёнку нужно 100, но осталось 50.
  internal fun makeShrunkRowChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 250, height = 10)),
          makeHugChild(Constraints(maxWidth = 50, maxHeight = 300), IntSize(width = 50, height = 10)),
      )
  }

  internal fun makeShrunkRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 10),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 250, y = 0)),
      )
  }

  internal fun makeMaxRowChildren(): List<ContainerChild> {
      return listOf(
          makeChild(
              Layout(width = makeMaxFill(max = 64), height = makeHug()),
              Constraints(maxWidth = 64, maxHeight = 300),
              IntSize(width = 64, height = 10),
          ),
          makeFillWidthChild(Constraints(maxWidth = 236, maxHeight = 300), IntSize(width = 236, height = 10)),
      )
  }

  internal fun makeMaxRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 10),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 64, y = 0)),
      )
  }

  internal fun makeDividerRowChildren(): List<ContainerChild> {
      return listOf(
          makeFillWidthChild(Constraints(maxWidth = 299, maxHeight = 300), IntSize(width = 299, height = 40)),
          makeDivider(height = 40),
      )
  }

  internal fun makeDividerRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 40),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 299, y = 0)),
      )
  }

  // Текст во всю ширину и кнопка во всю высоту.
  internal fun makeButtonRowChildren(): List<ContainerChild> {
      return listOf(
          makeFillWidthChild(Constraints(maxWidth = 240, maxHeight = 300), IntSize(width = 240, height = 40)),
          makeSmallButton(),
      )
  }

  internal fun makeButtonRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 40),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 240, y = 0)),
      )
  }

  internal fun makeIconButtonRowChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 24, height = 24)),
          makeFillWidthChild(Constraints(maxWidth = 216, maxHeight = 300), IntSize(width = 216, height = 40)),
          makeSmallButton(),
      )
  }

  internal fun makeIconButtonRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 40),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 24, y = 0),
              IntOffset(x = 240, y = 0),
          ),
      )
  }

  // Обеим кнопкам нужно по 200.
  internal fun makeTwoButtonRowChildren(): List<ContainerChild> {
      return listOf(
          makeFillWidthChild(Constraints(maxWidth = 0, maxHeight = 300), IntSize(width = 0, height = 40)),
          makeLargeButton(width = 200),
          makeLargeButton(width = 100),
      )
  }

  internal fun makeTwoButtonRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 40),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset.Zero,
              IntOffset(x = 200, y = 0),
          ),
      )
  }

  internal fun makeBaselineChildren(): List<ContainerChild> {
      return listOf(
          makeTextChild(
              Constraints(maxWidth = 299, maxHeight = 300),
              IntSize(width = 30, height = 20),
              baseline = 15,
          ),
          makeHugChild(Constraints(maxWidth = 269, maxHeight = 300), IntSize(width = 10, height = 10)),
          makeDivider(height = 20),
      )
  }

  internal fun makeBaselinePlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 41, height = 20),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 30, y = 5),
              IntOffset(x = 40, y = 0),
          ),
      )
  }

  internal fun makeBaselineFillChildren(): List<ContainerChild> {
      return listOf(
          makeTextChild(
              Constraints(maxWidth = 300, maxHeight = 300),
              IntSize(width = 30, height = 20),
              baseline = 15,
          ),
          makeHugChild(Constraints(maxWidth = 270, maxHeight = 300), IntSize(width = 10, height = 40)),
          makeChild(
              Layout.fillHeight,
              Constraints(maxWidth = 260, maxHeight = 45),
              IntSize(width = 20, height = 45),
          ),
      )
  }

  internal fun makeBaselineFillPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 60, height = 45),
          offsets = listOf(
              IntOffset(x = 0, y = 25),
              IntOffset(x = 30, y = 0),
              IntOffset(x = 40, y = 0),
          ),
      )
  }

  internal fun makeWrapChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 200, height = 20)),
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 10)),
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 150, height = 10)),
      )
  }

  internal fun makeWrapPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 288, height = 34),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 208, y = 0),
              IntOffset(x = 0, y = 24),
          ),
      )
  }

  internal fun makeWrapFillChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 200, height = 10)),
          makeFillWidthChild(Constraints(maxWidth = 92, maxHeight = 300), IntSize(width = 92, height = 10)),
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
          makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
      )
  }

  internal fun makeWrapFillPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 30),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 208, y = 0),
              IntOffset(x = 0, y = 10),
              IntOffset(x = 0, y = 20),
          ),
      )
  }

  internal fun makeWrapCrossFillChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 40, height = 20)),
          makeChild(
              Layout.fillHeight,
              Constraints(maxWidth = 300, maxHeight = 20),
              IntSize(width = 40, height = 20),
          ),
      )
  }

  internal fun makeWrapCrossFillPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 88, height = 20),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 48, y = 0)),
      )
  }

  internal fun makeWrapButtonRowChildren(): List<ContainerChild> {
      return listOf(
          makeFillWidthChild(Constraints(maxWidth = 232, maxHeight = 300), IntSize(width = 232, height = 40)),
          makeSmallButton(),
      )
  }

  internal fun makeWrapButtonRowPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 300, height = 40),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 240, y = 0)),
      )
  }

  internal fun makeWrapPhotoColumnChildren(): List<ContainerChild> {
      return listOf(
          makeAskedChild(
              layout = Layout.fillHeight,
              contentWidth = 80,
              constraints = Constraints(maxWidth = 300, maxHeight = 80),
              size = IntSize(width = 80, height = 80),
          ),
          makeFillWidthChild(Constraints(maxWidth = 80, maxHeight = 100), IntSize(width = 80, height = 20)),
      )
  }

  internal fun makeWrapPhotoColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 80, height = 100),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = 80)),
      )
  }

  // Ребёнок шириной 200 занимает свою строку, высоту ему задаёт только контейнер.
  internal fun makeFillLine(dimension: LayoutDimension, height: Int): ContainerChild {
      return makeChild(
          Layout(width = makeFixed(size = 200), height = dimension),
          Constraints(maxHeight = height),
          IntSize(width = 200, height = height),
      )
  }

  internal fun makeFillLinePlacement(secondLine: Int): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 200, height = 100),
          offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = secondLine)),
      )
  }

  internal fun makeWrapColumnChildren(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 10, height = 30)),
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 20, height = 50)),
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 30, height = 60)),
      )
  }

  internal fun makeWrapColumnPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 54, height = 100),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 0, y = 50),
              IntOffset(x = 24, y = 0),
          ),
      )
  }

  internal fun makeRow(): LinearArrangement {
      return makeSingleRow(isBaseline = false)
  }

  internal fun makeBaselineRow(): LinearArrangement {
      return makeSingleRow(isBaseline = true)
  }

  internal fun makeColumn(alignment: AxisAlignment): LinearArrangement {
      return LinearArrangement(
          orientation = Orientation.Vertical,
          isWrap = false,
          isBaseline = false,
          alignment = alignment,
          distribution = makeStartDistribution(gap = 0),
          lineDistribution = makeStartDistribution(gap = 0),
      )
  }

  internal fun makeWrapRow(lineDistribution: AxisDistribution): LinearArrangement {
      return LinearArrangement(
          orientation = Orientation.Horizontal,
          isWrap = true,
          isBaseline = false,
          alignment = AxisAlignment.Start,
          distribution = makeStartDistribution(gap = 8),
          lineDistribution = lineDistribution,
      )
  }

  internal fun makeWrapColumn(): LinearArrangement {
      return LinearArrangement(
          orientation = Orientation.Vertical,
          isWrap = true,
          isBaseline = false,
          alignment = AxisAlignment.Start,
          distribution = AxisDistribution.SpaceBetween,
          lineDistribution = makeStartDistribution(gap = 4),
      )
  }

  private fun makeSingleRow(isBaseline: Boolean): LinearArrangement {
      return LinearArrangement(
          orientation = Orientation.Horizontal,
          isWrap = false,
          isBaseline = isBaseline,
          alignment = AxisAlignment.Start,
          distribution = makeStartDistribution(gap = 0),
          lineDistribution = makeStartDistribution(gap = 0),
      )
  }

  private fun makeStartDistribution(gap: Int): AxisDistribution {
      return AxisDistribution.Packed(gap = gap, position = AxisAlignment.Start)
  }

  private fun makeMinFillChild(): ContainerChild {
      return makeChild(
          Layout(width = makeMinFill(min = 100), height = makeHug()),
          Constraints(maxWidth = 100, maxHeight = 280),
          IntSize(width = 100, height = 10),
      )
  }

  private fun makeDivider(height: Int): ContainerChild {
      return makeChild(
          Layout(width = makeFixed(size = 1), height = makeFill()),
          Constraints(maxHeight = height),
          IntSize(width = 1, height = height),
      )
  }

  private fun makeSmallButton(): ContainerChild {
      return makeAskedChild(
          layout = Layout.fillHeight,
          contentWidth = 60,
          constraints = Constraints(maxWidth = 60, maxHeight = 40),
          size = IntSize(width = 60, height = 40),
      )
  }

  private fun makeLargeButton(width: Int): ContainerChild {
      return makeAskedChild(
          layout = Layout.fillHeight,
          contentWidth = 200,
          constraints = Constraints(maxWidth = width, maxHeight = 40),
          size = IntSize(width = width, height = 40),
      )
  }
  ```
  Файл `containerTest/arrangement/linear/LinearMeasurerSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.linear

  import androidx.compose.ui.unit.Constraints
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec

  class LinearMeasurerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val hug = Constraints(maxWidth = 300, maxHeight = 300)
      val fixedWidth = Constraints(
          minWidth = 300,
          maxWidth = 300,
          maxHeight = 300,
      )
      val fixedHeight = Constraints(
          maxWidth = 300,
          minHeight = 100,
          maxHeight = 100,
      )
      val row = makeRow()
      val column = makeColumn(AxisAlignment.Start)
      val endColumn = makeColumn(AxisAlignment.End)
      val packedWrapRow = makeWrapRow(AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start))
      val spacedWrapRow = makeWrapRow(AxisDistribution.SpaceBetween)

      withGivens(
          nameFn = { case -> case.arg1 },
          case(
              arg1 = "колонка hug: fill — по ширине остальных",
              arg2 = column,
              arg3 = hug,
              arg4 = makeStretchedColumnChildren(),
              arg5 = makeStretchedColumnPlacement(),
          ),
          case(
              arg1 = "колонка hug: min у fill больше остальных — по min",
              arg2 = column,
              arg3 = hug,
              arg4 = makeMinColumnChildren(),
              arg5 = makeMinColumnPlacement(),
          ),
          case(
              arg1 = "колонка 90: min 100 у fill не помещается — выходит за край по выравниванию",
              arg2 = endColumn,
              arg3 = Constraints(
                  minWidth = 90,
                  maxWidth = 90,
                  maxHeight = 300,
              ),
              arg4 = makeNarrowMinColumnChildren(),
              arg5 = makeNarrowMinColumnPlacement(),
          ),
          case(
              arg1 = "колонка 64: fixed не сжимается и выходит за край по выравниванию",
              arg2 = endColumn,
              arg3 = Constraints(
                  minWidth = 64,
                  maxWidth = 64,
                  maxHeight = 300,
              ),
              arg4 = makeFixedColumnChildren(),
              arg5 = makeFixedColumnPlacement(),
          ),
          case(
              arg1 = "колонка hug: только fill — всё доступное место",
              arg2 = column,
              arg3 = hug,
              arg4 = makeFillColumnChildren(),
              arg5 = makeFillColumnPlacement(),
          ),
          case(
              arg1 = "фото во всю высоту и кнопка fill: колонка hug — по ширине фото",
              arg2 = column,
              arg3 = hug,
              arg4 = makePhotoColumnChildren(),
              arg5 = makePhotoColumnPlacement(),
          ),
          case(
              arg1 = "внутри прокрутки: fill вдоль оси — по содержимому",
              arg2 = column,
              arg3 = Constraints(maxWidth = 300),
              arg4 = makeScrollColumnChildren(),
              arg5 = makeScrollColumnPlacement(),
          ),
          case(
              arg1 = "внутри прокрутки: fill поперёк оси — по содержимому",
              arg2 = row,
              arg3 = Constraints(maxWidth = 300),
              arg4 = makeScrollRowChildren(),
              arg5 = makeScrollRowPlacement(),
          ),
          case(
              arg1 = "строка hug: min у разделителя больше остальных — по min",
              arg2 = row,
              arg3 = hug,
              arg4 = makeMinDividerRowChildren(),
              arg5 = makeMinDividerRowPlacement(),
          ),
          case(
              arg1 = "строка: hug сжимается до остатка",
              arg2 = row,
              arg3 = hug,
              arg4 = makeShrunkRowChildren(),
              arg5 = makeShrunkRowPlacement(),
          ),
          case(
              arg1 = "строка: max первого fill — остальное второму",
              arg2 = row,
              arg3 = fixedWidth,
              arg4 = makeMaxRowChildren(),
              arg5 = makeMaxRowPlacement(),
          ),
          case(
              arg1 = "строка: разделитель fill рядом с fill вдоль строки",
              arg2 = row,
              arg3 = fixedWidth,
              arg4 = makeDividerRowChildren(),
              arg5 = makeDividerRowPlacement(),
          ),
          case(
              arg1 = "текст fill и кнопка hug: кнопка — во всю высоту текста",
              arg2 = row,
              arg3 = fixedWidth,
              arg4 = makeButtonRowChildren(),
              arg5 = makeButtonRowPlacement(),
          ),
          case(
              arg1 = "текст fill и кнопка hug: иконка ниже текста высоту кнопки не меняет",
              arg2 = row,
              arg3 = fixedWidth,
              arg4 = makeIconButtonRowChildren(),
              arg5 = makeIconButtonRowPlacement(),
          ),
          case(
              arg1 = "текст fill и две кнопки hug: не хватает места — вторая сжимается",
              arg2 = row,
              arg3 = fixedWidth,
              arg4 = makeTwoButtonRowChildren(),
              arg5 = makeTwoButtonRowPlacement(),
          ),
          case(
              arg1 = "baseline: ребёнок без текста нижним краем на линии",
              arg2 = makeBaselineRow(),
              arg3 = hug,
              arg4 = makeBaselineChildren(),
              arg5 = makeBaselinePlacement(),
          ),
          case(
              arg1 = "baseline: fill поперёк — по высоте строки вместе с частью под линией",
              arg2 = makeBaselineRow(),
              arg3 = hug,
              arg4 = makeBaselineFillChildren(),
              arg5 = makeBaselineFillPlacement(),
          ),
          case(
              arg1 = "перенос: строки с промежутком",
              arg2 = makeWrapRow(AxisDistribution.Packed(gap = 4, position = AxisAlignment.Start)),
              arg3 = hug,
              arg4 = makeWrapChildren(),
              arg5 = makeWrapPlacement(),
          ),
          case(
              arg1 = "перенос: fill берёт остаток строки, без остатка — новую строку",
              arg2 = packedWrapRow,
              arg3 = hug,
              arg4 = makeWrapFillChildren(),
              arg5 = makeWrapFillPlacement(),
          ),
          case(
              arg1 = "перенос: fill поперёк — по высоте остальных",
              arg2 = packedWrapRow,
              arg3 = hug,
              arg4 = makeWrapCrossFillChildren(),
              arg5 = makeWrapCrossFillPlacement(),
          ),
          case(
              arg1 = "перенос: текст fill и кнопка hug — кнопка во всю высоту текста",
              arg2 = packedWrapRow,
              arg3 = hug,
              arg4 = makeWrapButtonRowChildren(),
              arg5 = makeWrapButtonRowPlacement(),
          ),
          case(
              arg1 = "перенос: фото во всю высоту и кнопка fill — кнопка по ширине фото",
              arg2 = makeWrapColumn(),
              arg3 = fixedHeight,
              arg4 = makeWrapPhotoColumnChildren(),
              arg5 = makeWrapPhotoColumnPlacement(),
          ),
          case(
              arg1 = "перенос: строки без своей высоты делят место поровну",
              arg2 = spacedWrapRow,
              arg3 = fixedHeight,
              arg4 = listOf(makeFillLine(makeFill(), height = 50), makeFillLine(makeFill(), height = 50)),
              arg5 = makeFillLinePlacement(secondLine = 50),
          ),
          case(
              arg1 = "перенос: строка без своей высоты не меньше min",
              arg2 = spacedWrapRow,
              arg3 = fixedHeight,
              arg4 = listOf(makeFillLine(makeMinFill(min = 80), height = 80), makeFillLine(makeFill(), height = 20)),
              arg5 = makeFillLinePlacement(secondLine = 80),
          ),
          case(
              arg1 = "перенос: колонки, дети в колонке у краёв",
              arg2 = makeWrapColumn(),
              arg3 = fixedHeight,
              arg4 = makeWrapColumnChildren(),
              arg5 = makeWrapColumnPlacement(),
          ),
      ) { _, arrangement, constraints, children, expected ->
          shouldReturnTest(expected) {
              LinearMeasurer(arrangement).createPlacement(children, constraints)
          }
      }
  })
  ```
- [x] 2. Минимальный код: измерение и места детей.
  Файл `container/arrangement/measuring/ContainerChild.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring

  import androidx.compose.ui.layout.AlignmentLine
  import androidx.compose.ui.layout.FirstBaseline
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.Placeable
  import androidx.compose.ui.layout.layoutId
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.Density
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
  import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension

  internal class ContainerChild(
      private val measurable: Measurable,
      val density: Density,
  ) {

      // Компонент не применил modifier, который получил от контейнера, — стоит в потоке по содержимому.
      val layout: Layout = measurable.layoutId as? Layout ?: Layout.hug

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

      val placeable: Placeable
          get() = measured

      private lateinit var measured: Placeable

      // Базовая линия от верха ребёнка; null — текста нет.
      fun findTextBaseline(): Int? {
          return placeable[FirstBaseline].takeIf { line -> line != AlignmentLine.Unspecified }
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
  Файл `container/arrangement/measuring/ContainerPlacement.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring

  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize

  // offsets — места детей в том порядке, в котором их передали раскладке.
  internal data class ContainerPlacement(
      val size: IntSize,
      val offsets: List<IntOffset>,
  )
  ```
  Файл `container/arrangement/measuring/ContainerMeasurer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring

  import androidx.compose.ui.unit.Constraints

  internal interface ContainerMeasurer {

      // Размер контейнера зависит от размеров детей, поэтому дети измеряются здесь же. Для тех же детей второй раз не
      // вызывается: измерить ребёнка дважды Compose не даёт.
      fun createPlacement(children: List<ContainerChild>, constraints: Constraints): ContainerPlacement
  }
  ```
  Файл `container/arrangement/linear/LinearChild.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.linear

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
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

      fun createOffset(mainOffset: Int, crossOffset: Int): IntOffset {
          return if (isHorizontal) IntOffset(mainOffset, crossOffset) else IntOffset(crossOffset, mainOffset)
      }
  }
  ```
  Файл `container/arrangement/linear/LinearLine.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.linear

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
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
                  if (child.isWaitingForCross) {
                      child.reservedMain
                  } else {
                      child.mainSize
                  }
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

      fun createOffsets(mainSpace: Int, lineOffset: Int): List<IntOffset> {
          val mainOffsets = distribution.getOffsets(mainSpace, children.map { child -> child.mainSize })
          return children.mapIndexed { index, child ->
              child.createOffset(mainOffsets[index], crossOffset = lineOffset + getCrossOffset(child))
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
  Файл `container/arrangement/linear/LinearMeasurer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.linear

  import androidx.compose.foundation.gestures.Orientation
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerMeasurer
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.getStretchedSize

  internal class LinearMeasurer(
      private val arrangement: LinearArrangement,
  ) : ContainerMeasurer {

      private val isHorizontal: Boolean = arrangement.orientation == Orientation.Horizontal
      private val distribution: AxisDistribution = arrangement.distribution
      private val lineDistribution: AxisDistribution = arrangement.lineDistribution

      override fun createPlacement(children: List<ContainerChild>, constraints: Constraints): ContainerPlacement {
          val widthRange = constraints.minWidth..constraints.maxWidth
          val heightRange = constraints.minHeight..constraints.maxHeight
          val mainRange = if (isHorizontal) widthRange else heightRange
          val crossRange = if (isHorizontal) heightRange else widthRange
          val linearChildren = children.map { child -> LinearChild(child, arrangement.orientation) }
          measureBeforeLines(
              linearChildren,
              mainRange.last,
              crossRange,
          )
          val lines = createLines(linearChildren, mainRange.last)
          lines.forEach { line -> line.measureMainFill(mainRange.last, crossRange.last) }
          measureWaiting(lines, crossRange)
          val mainSize = (lines.maxOfOrNull { line -> line.mainSize } ?: 0).coerceIn(mainRange)
          val crossSize = (lines.sumOf { line -> line.crossSize } + getLineGaps(lines)).coerceIn(crossRange)
          val lineOffsets = lineDistribution.getOffsets(crossSize, lines.map { line -> line.crossSize })
          return ContainerPlacement(
              size = if (isHorizontal) IntSize(mainSize, crossSize) else IntSize(crossSize, mainSize),
              offsets = lines.flatMapIndexed { index, line -> line.createOffsets(mainSize, lineOffsets[index]) },
          )
      }

      // Разбить детей на строки можно, только когда известен их размер вдоль оси. Кого измерить ещё рано, тому место
      // резервируется: второй раз измерить ребёнка Compose не даёт.
      private fun measureBeforeLines(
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
          val mutual = findMutual(
              reserved,
              stretched,
              isCrossKnown(own, crossRange),
          )
          if (isHorizontal && mutual.isNotEmpty()) {
              reserveInOrder(stretched, free)
          } else {
              // Размер вдоль оси нужен до деления места, поэтому точного размера строки такие дети не ждут.
              val stretchedCross = getStretchedCross(
                  own = own,
                  mutual = mutual,
                  minCross = children.maxOfOrNull { child -> child.minCross } ?: 0,
                  crossRange = crossRange,
              )
              measureInOrder(
                  stretched,
                  free,
                  stretchedCross,
              )
          }
      }

      // Размер контейнера поперёк строкам переноса не подходит: их высота — по детям без fill, если такие есть.
      private fun isCrossKnown(own: List<LinearChild>, crossRange: IntRange): Boolean {
          return if (arrangement.isWrap) {
              isHorizontal && own.isNotEmpty()
          } else {
              crossRange.first == crossRange.last
          }
      }

      // Дети fill вдоль и fill поперёк ждут размер друг друга, измерить первым некого. Пример: в строке hug текст во
      // всю ширину рядом с кнопкой во всю высоту. Спрашивается ширина: высота текста без неё неизвестна.
      private fun findMutual(
          reserved: List<LinearChild>,
          stretched: List<LinearChild>,
          isCrossKnown: Boolean,
      ): List<LinearChild> {
          return if (isCrossKnown || stretched.isEmpty()) {
              emptyList()
          } else {
              reserved.filterNot { child -> child.isCrossFill }
          }
      }

      private fun getStretchedCross(
          own: List<LinearChild>,
          mutual: List<LinearChild>,
          minCross: Int,
          crossRange: IntRange,
      ): Int {
          val ownCross = if (own.isEmpty()) emptyList() else listOf(LinearLine(own, arrangement).getContentCross())
          return getStretchedSize(
              ownCross + mutual.map { child -> child.getContentWidth() },
              minCross,
              getLineCrossRange(crossRange),
          )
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
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*ContainerChildSpec*' --tests '*LinearMeasurerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] Строка и колонка считают места детей, с переносом и без — проверено спеками
- [x] Крайние случаи обработаны: `fill` в `hug`, `min` больше соседей и контейнера, `fill` вдоль рядом с `fill` поперёк — и при переносе, нет границы по высоте, `fixed` больше контейнера, ребёнок без текста при `baseline`, ребёнок не применил `modifier`

## PR 6: дети располагаются по модели `arrangement`
**Объём:** модуль `uidesign-compose-container` — наложение, `pinned`, выбор раскладки; ≈ 11 файлов

### Задача 13: наложение
- Создать: `container/arrangement/overlay/OverlayMeasurer.kt` — наложение
- Создать: `containerTest/arrangement/overlay/OverlayMeasurerSpec.kt`, `OverlayMeasurerSpecData.kt` — `fill`, `min`, детей нет

- [x] 1. Тест: наложение в месте 300 × 300.
  Файл `containerTest/arrangement/overlay/OverlayMeasurerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.overlay

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeAskedChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFillWidthChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHugChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
  import io.github.nakulov.uidesign.compose.core.layout.fill
  import io.github.nakulov.uidesign.compose.core.layout.fillHeight
  import io.github.nakulov.uidesign.core.layout.Layout

  // Ребёнок 100 × 60 и три fill: по ширине, по высоте и по обеим осям.
  internal fun makeStretchedOverlay(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 100, height = 60)),
          makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 300), IntSize(width = 100, height = 20)),
          makeAskedChild(
              layout = Layout.fillHeight,
              contentWidth = 40,
              constraints = Constraints(maxWidth = 300, maxHeight = 60),
              size = IntSize(width = 40, height = 60),
          ),
          makeChild(
              Layout.fill,
              Constraints(maxWidth = 100, maxHeight = 60),
              IntSize(width = 100, height = 60),
          ),
      )
  }

  internal fun makeStretchedOverlayPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 100, height = 60),
          offsets = listOf(
              IntOffset.Zero,
              IntOffset(x = 0, y = 40),
              IntOffset(x = 30, y = 0),
              IntOffset.Zero,
          ),
      )
  }

  // Ребёнок 80 × 40, fill с min 100 × 60 и fill по ширине.
  internal fun makeMinOverlay(): List<ContainerChild> {
      return listOf(
          makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 40)),
          makeChild(
              Layout(width = makeMinFill(min = 100), height = makeMinFill(min = 60)),
              Constraints(maxWidth = 100, maxHeight = 60),
              IntSize(width = 100, height = 60),
          ),
          makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 300), IntSize(width = 100, height = 10)),
      )
  }

  internal fun makeMinOverlayPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 100, height = 60),
          offsets = listOf(
              IntOffset(x = 10, y = 20),
              IntOffset.Zero,
              IntOffset(x = 0, y = 50),
          ),
      )
  }

  // Ширину задаёт второй ребёнок, высоту — первый.
  internal fun makeMutualOverlay(): List<ContainerChild> {
      return listOf(
          makeFillWidthChild(Constraints(maxWidth = 80, maxHeight = 300), IntSize(width = 80, height = 30)),
          makeAskedChild(
              layout = Layout.fillHeight,
              contentWidth = 80,
              constraints = Constraints(maxWidth = 300, maxHeight = 30),
              size = IntSize(width = 80, height = 30),
          ),
      )
  }

  internal fun makeMutualOverlayPlacement(): ContainerPlacement {
      return ContainerPlacement(
          size = IntSize(width = 80, height = 30),
          offsets = listOf(IntOffset.Zero, IntOffset.Zero),
      )
  }

  internal fun makeFillOverlay(): List<ContainerChild> {
      return listOf(
          makeChild(
              Layout.fill,
              Constraints(maxWidth = 300, maxHeight = 300),
              IntSize(width = 300, height = 300),
          ),
      )
  }

  internal fun makeFillOverlayPlacement(): ContainerPlacement {
      return ContainerPlacement(size = IntSize(width = 300, height = 300), offsets = listOf(IntOffset.Zero))
  }
  ```
  Файл `containerTest/arrangement/overlay/OverlayMeasurerSpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.overlay

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec

  class OverlayMeasurerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val measurer = OverlayMeasurer(horizontal = AxisAlignment.Center, vertical = AxisAlignment.End)

      withGivens(
          nameFn = { case -> "наложение: ${case.arg1}" },
          case(
              arg1 = "fill — по размеру остальных",
              arg2 = makeStretchedOverlay(),
              arg3 = makeStretchedOverlayPlacement(),
          ),
          case(
              arg1 = "min у fill больше остальных — по min",
              arg2 = makeMinOverlay(),
              arg3 = makeMinOverlayPlacement(),
          ),
          case(
              arg1 = "fill по ширине и fill по высоте — по размеру друг друга",
              arg2 = makeMutualOverlay(),
              arg3 = makeMutualOverlayPlacement(),
          ),
          case(
              arg1 = "только fill — всё доступное место",
              arg2 = makeFillOverlay(),
              arg3 = makeFillOverlayPlacement(),
          ),
          case(
              arg1 = "детей нет",
              arg2 = emptyList(),
              arg3 = ContainerPlacement(size = IntSize.Zero, offsets = emptyList()),
          ),
      ) { _, children, expected ->
          shouldReturnTest(expected) {
              measurer.createPlacement(children, Constraints(maxWidth = 300, maxHeight = 300))
          }
      }
  })
  ```
- [x] 2. Минимальный код: наложение.
  Файл `container/arrangement/overlay/OverlayMeasurer.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.overlay

  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import androidx.compose.ui.unit.constrain
  import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerMeasurer
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.getStretchedSize
  import io.github.nakulov.uidesign.compose.core.layout.isFill
  import io.github.nakulov.uidesign.core.layout.Layout

  internal class OverlayMeasurer(
      private val horizontal: AxisAlignment,
      private val vertical: AxisAlignment,
  ) : ContainerMeasurer {

      override fun createPlacement(children: List<ContainerChild>, constraints: Constraints): ContainerPlacement {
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
          return ContainerPlacement(size = size, offsets = children.map { child -> createOffset(child, size) })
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

      private fun createOffset(child: ContainerChild, size: IntSize): IntOffset {
          return IntOffset(
              x = horizontal.getOffset(size.width, child.width),
              y = vertical.getOffset(size.height, child.height),
          )
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*OverlayMeasurerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 14: раскладка целиком
- Изменить: `container/arrangement/measuring/ContainerChild.kt` — закрепление ребёнка
- Создать: `container/arrangement/measuring/IntrinsicMeasurableExt.kt` — чтение `Layout` ребёнка
- Создать: `container/position/CreateEdgeArea.kt` — область закрепления от края
- Изменить: `container/arrangement/ContainerArrangementExt.kt:13` — `createMeasurer`
- Создать: `container/arrangement/ContainerMeasurePolicy.kt` — раскладка целиком, ответ о ширине
- Изменить: `containerTest/arrangement/ContainerArrangementExtSpec.kt`, `ContainerArrangementExtSpecData.kt` — выбор раскладки
- Создать: `containerTest/arrangement/ContainerMeasurePolicySpec.kt`, `ContainerMeasurePolicySpecData.kt` — `pinned`, линия текста, ответ о ширине

- [x] 1. Тест: выбор раскладки, закреплённый ребёнок, линия текста.
  В `containerTest/arrangement/ContainerArrangementExtSpecData.kt` добавить импорты по алфавиту:
  ```kotlin
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
  import io.github.nakulov.uidesign.core.layout.Layout
  ```
  и после `makeChildWidths`:
  ```kotlin
  // Размеры fixed, поэтому место у этих детей одно и то же при любой раскладке.
  internal fun makeFixedChildren(): List<ContainerChild> {
      return listOf(
          makeChild(
              Layout(width = makeFixed(size = 150), height = makeFixed(size = 10)),
              Constraints(),
              IntSize(width = 150, height = 10),
          ),
          makeChild(
              Layout(width = makeFixed(size = 140), height = makeFixed(size = 20)),
              Constraints(),
              IntSize(width = 140, height = 20),
          ),
      )
  }
  ```
  В `containerTest/arrangement/ContainerArrangementExtSpec.kt` добавить импорты по алфавиту:
  ```kotlin
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
  import io.kotest.core.spec.IsolationMode
  ```
  Начало спеки, до `withGivens` с именем «horizontal, выравнивание», заменить на:
  ```kotlin
  class ContainerArrangementExtSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val density = Density(density = 2f)

      withGivens(
          nameFn = { case -> "раскладка: ${case.arg1}" },
          case(
              arg1 = makePackedRow(),
              arg2 = IntSize(width = 300, height = 20),
              arg3 = listOf(IntOffset.Zero, IntOffset(x = 166, y = 0)),
          ),
          case(
              arg1 = makePackedColumn(),
              arg2 = IntSize(width = 150, height = 40),
              arg3 = listOf(IntOffset.Zero, IntOffset(x = 0, y = 26)),
          ),
          case(
              arg1 = makePackedWrapRow(),
              arg2 = IntSize(width = 150, height = 30),
              arg3 = listOf(IntOffset.Zero, IntOffset(x = 0, y = 10)),
          ),
          case(
              arg1 = makePackedWrapColumn(),
              arg2 = IntSize(width = 290, height = 20),
              arg3 = listOf(IntOffset.Zero, IntOffset(x = 150, y = 0)),
          ),
          case(
              arg1 = makeCenterOverlay(),
              arg2 = IntSize(width = 150, height = 20),
              arg3 = listOf(IntOffset(x = 0, y = 5), IntOffset(x = 5, y = 0)),
          ),
      ) { arrangement, size, offsets ->
          shouldReturnTest(expected = ContainerPlacement(size = size, offsets = offsets)) {
              arrangement.createMeasurer(density)
                  .createPlacement(makeFixedChildren(), Constraints(maxWidth = 300, maxHeight = 40))
          }
      }
  ```
  Файл `containerTest/arrangement/ContainerMeasurePolicySpecData.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.ui.layout.IntrinsicMeasurable
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.Placeable
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeLayoutIdData
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMeasurable
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextPlaceable
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.core.layout.Layout
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
  import io.github.nakulov.uidesign.foundation.spacing.Spacing
  import io.mockk.every
  import io.mockk.mockk

  fun makeTextMeasurable(placeable: Placeable): Measurable {
      return makeMeasurable(
          Layout.hug,
          Constraints(maxWidth = 300, maxHeight = 300),
          placeable,
      )
  }

  fun makeCloseMeasurable(relativeTo: LayoutPinReference, placeable: Placeable): Measurable {
      return makeMeasurable(
          makeCloseLayout(relativeTo),
          Constraints(),
          placeable,
      )
  }

  fun makeClosePlaceable(): Placeable {
      return makeTextPlaceable(IntSize(width = 24, height = 24), baseline = 5)
  }

  fun makeIntrinsicText(width: Int): IntrinsicMeasurable {
      return makeIntrinsicMeasurable(Layout.hug, width)
  }

  fun makeIntrinsicClose(width: Int): IntrinsicMeasurable {
      return makeIntrinsicMeasurable(makeCloseLayout(LayoutPinReference.Edge), width)
  }

  private fun makeIntrinsicMeasurable(layout: Layout, width: Int): IntrinsicMeasurable {
      val layoutIdData = makeLayoutIdData(layout)
      return mockk {
          every { parentData } returns layoutIdData
          every { maxIntrinsicWidth(Constraints.Infinity) } returns width
      }
  }

  // Крестик 24 × 24 в правом верхнем углу, смещения — 8.
  private fun makeCloseLayout(relativeTo: LayoutPinReference): Layout {
      return Layout(
          width = makeFixed(size = 24),
          height = makeFixed(size = 24),
          position = LayoutPosition.Pinned(
              horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
              vertical = LayoutPinVertical.Top(offset = Spacing.S),
              relativeTo = relativeTo,
          ),
      )
  }
  ```
  Файл `containerTest/arrangement/ContainerMeasurePolicySpec.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement

  import androidx.compose.foundation.layout.PaddingValues
  import androidx.compose.ui.layout.AlignmentLine
  import androidx.compose.ui.layout.FirstBaseline
  import androidx.compose.ui.layout.IntrinsicMeasurable
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.MeasureResult
  import androidx.compose.ui.layout.MeasureScope
  import androidx.compose.ui.layout.Placeable
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import androidx.compose.ui.unit.LayoutDirection
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextPlaceable
  import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.slot
  import io.mockk.verifySequence

  private const val TEXT_BASELINE = 15

  class ContainerMeasurePolicySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val result = mockk<MeasureResult>()
      // Плотность 1: один dp — один пиксель.
      val scope = mockk<MeasureScope> {
          every { density } returns 1f
          every { layoutDirection } returns LayoutDirection.Ltr
          every {
              12.dp
                  .roundToPx()
          } returns 12
          every {
              4.dp
                  .roundToPx()
          } returns 4
          every {
              16.dp
                  .roundToPx()
          } returns 16
          every {
              8.dp
                  .roundToPx()
          } returns 8
      }
      val policy = ContainerMeasurePolicy(
          makePackedColumn(),
          PaddingValues(
              start = 12.dp,
              top = 4.dp,
              end = 16.dp,
              bottom = 8.dp,
          ),
      )
      // measure и maxIntrinsicWidth — расширения внутри MeasurePolicy: вызвать их можно только с policy в роли this.
      val measureFunction: ContainerMeasurePolicy.(List<Measurable>) -> MeasureResult = { children ->
          scope.measure(children, Constraints(maxWidth = 300, maxHeight = 300))
      }
      val widthFunction: ContainerMeasurePolicy.(List<IntrinsicMeasurable>) -> Int = { children ->
          scope.maxIntrinsicWidth(children, Constraints.Infinity)
      }

      withGivens(
          nameFn = { case -> "крестик под текстом, место от ${case.arg1}" },
          case(arg1 = LayoutPinReference.Edge, arg2 = IntOffset(x = 84, y = 4)),
          case(arg1 = LayoutPinReference.Content, arg2 = IntOffset(x = 68, y = 8)),
      ) { reference, closeOffset ->
          val close = makeClosePlaceable()
          val text = makeTextPlaceable(IntSize(width = 100, height = 50), TEXT_BASELINE)
          val placementScope = mockk<Placeable.PlacementScope>(relaxUnitFun = true)
          val placementConsumer = slot<Placeable.PlacementScope.() -> Unit>()
          val expectedPlacementConsumer: Placeable.PlacementScope.() -> Unit = {
              close.placeRelative(closeOffset)
              text.placeRelative(IntOffset.Zero)
          }
          every {
              scope.layout(
                  width = 100,
                  height = 50,
                  alignmentLines = mapOf(FirstBaseline to TEXT_BASELINE),
                  placementBlock = capture(placementConsumer),
              )
          } returns result
          `when` {
              policy.measureFunction(listOf(makeCloseMeasurable(reference, close), makeTextMeasurable(text)))
              placementConsumer.captured
                  .invoke(placementScope)
              then {
                  verifySequence { placementScope.expectedPlacementConsumer() }
              }
          }
      }

      withGivens(
          nameFn = { case -> "линия контейнера: ${case.arg1}" },
          case(
              arg1 = "текст только у закреплённого — линии нет",
              arg2 = listOf(makeCloseMeasurable(LayoutPinReference.Edge, makeClosePlaceable())),
              arg3 = IntSize.Zero,
              arg4 = AlignmentLine.Unspecified,
          ),
          case(
              arg1 = "закреплённых нет — по тексту ребёнка",
              arg2 = listOf(makeTextMeasurable(makeTextPlaceable(IntSize(width = 100, height = 50), TEXT_BASELINE))),
              arg3 = IntSize(width = 100, height = 50),
              arg4 = TEXT_BASELINE,
          ),
      ) { _, children, size, baseline ->
          every {
              scope.layout(
                  width = size.width,
                  height = size.height,
                  alignmentLines = mapOf(FirstBaseline to baseline),
                  placementBlock = any(),
              )
          } returns result
          shouldReturnTest(expected = result) {
              policy.measureFunction(children)
          }
      }

      shouldReturnTest(
          expected = 80,
          options = TestOptions(name = "ширина для внешнего контейнера: закреплённый не в счёт"),
      ) {
          policy.widthFunction(listOf(makeIntrinsicText(width = 80), makeIntrinsicClose(width = 200)))
      }
  })
  ```
- [x] 2. Минимальный код: закрепление и сборка раскладки.
  В `container/arrangement/measuring/ContainerChild.kt` последним добавить импорт:
  ```kotlin
  import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
  ```
  удалить импорты `androidx.compose.ui.layout.layoutId` и `io.github.nakulov.uidesign.compose.core.layout.hug`, а свойство `layout` вместе с комментарием над ним заменить на:
  ```kotlin
      val layout: Layout = measurable.getLayout()

      // null — ребёнок стоит в потоке.
      val pinned: LayoutPosition.Pinned?
          get() = layout.position as? LayoutPosition.Pinned
  ```
  Файл `container/arrangement/measuring/IntrinsicMeasurableExt.kt`:
  ```kotlin
  package io.github.nakulov.uidesign.compose.container.arrangement.measuring

  import androidx.compose.ui.layout.IntrinsicMeasurable
  import androidx.compose.ui.layout.LayoutIdParentData
  import io.github.nakulov.uidesign.compose.core.layout.hug
  import io.github.nakulov.uidesign.core.layout.Layout

  // Готовый layoutId из Compose объявлен только для Measurable, а на вопрос о ширине приходят IntrinsicMeasurable.
  internal fun IntrinsicMeasurable.getLayout(): Layout {
      val layoutIdData = parentData as? LayoutIdParentData
      // Компонент не применил modifier, который получил от контейнера, — стоит в потоке по содержимому.
      return layoutIdData?.layoutId as? Layout ?: Layout.hug
  }
  ```
  В `container/arrangement/ContainerArrangementExt.kt` после импорта `LinearArrangement` добавить:
  ```kotlin
  import io.github.nakulov.uidesign.compose.container.arrangement.linear.LinearMeasurer
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerMeasurer
  import io.github.nakulov.uidesign.compose.container.arrangement.overlay.OverlayMeasurer
  ```
  и перед `ContainerArrangement.Horizontal.toLinearArrangement`:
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
  import androidx.compose.ui.layout.Measurable
  import androidx.compose.ui.layout.MeasurePolicy
  import androidx.compose.ui.layout.MeasureResult
  import androidx.compose.ui.layout.MeasureScope
  import androidx.compose.ui.unit.Constraints
  import androidx.compose.ui.unit.IntOffset
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
  import io.github.nakulov.uidesign.compose.container.arrangement.measuring.getLayout
  import io.github.nakulov.uidesign.compose.container.position.PinnedArea
  import io.github.nakulov.uidesign.compose.container.position.createEdgeArea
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
          val flowing = children.filter { child -> child.pinned == null }
          val placement = arrangement.createMeasurer(density = this)
              .createPlacement(flowing, constraints)
          val size = placement.size
          val flowingOffsets = flowing.zip(placement.offsets)
          // После размера контейнера: закреплённые дети на него не влияют.
          measurePinned(
              children,
              size,
              scope = this,
          )
          // После измерения: место у конечной стороны зависит от размера ребёнка.
          val pinnedOffsets = createPinnedOffsets(
              children,
              size,
              scope = this,
          )
          val offsets = (flowingOffsets + pinnedOffsets).toMap()
          // Compose сам берёт линию самого верхнего текста и ошибается дважды: считает закреплённых детей и принимает
          // «текста нет» у вложенного контейнера за самую верхнюю линию. Поэтому контейнер всегда задаёт линию сам.
          return layout(
              size.width,
              size.height,
              createTextLines(flowingOffsets),
          ) {
              // Порядок детей — порядок слоёв, в том числе для закреплённых. При письме справа налево placeRelative
              // отсчитывает место справа.
              children.forEach { child ->
                  child.placeable
                      .placeRelative(offsets.getValue(child))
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

      private fun measurePinned(
          children: List<ContainerChild>,
          contentSize: IntSize,
          scope: MeasureScope,
      ) {
          children.forEach { child ->
              child.pinned
                  ?.let { pinned ->
                      val area = createPinnedArea(
                          pinned.relativeTo,
                          contentSize,
                          scope,
                      )
                      child.measure(area.getConstraints(child.layout, pinned))
                  }
          }
      }

      private fun createPinnedOffsets(
          children: List<ContainerChild>,
          contentSize: IntSize,
          scope: MeasureScope,
      ): List<Pair<ContainerChild, IntOffset>> {
          return children.mapNotNull { child ->
              child.pinned
                  ?.let { pinned ->
                      val area = createPinnedArea(
                          pinned.relativeTo,
                          contentSize,
                          scope,
                      )
                      child to area.getOffset(pinned, IntSize(child.width, child.height))
                  }
          }
      }

      private fun createPinnedArea(
          reference: LayoutPinReference,
          contentSize: IntSize,
          scope: MeasureScope,
      ): PinnedArea {
          return when (reference) {
              LayoutPinReference.Edge -> scope.createEdgeArea(contentSize, contentPadding)

              LayoutPinReference.Content -> PinnedArea(
                  horizontal = 0..contentSize.width,
                  vertical = 0..contentSize.height,
                  density = scope,
              )
          }
      }

      private fun createTextLines(offsets: List<Pair<ContainerChild, IntOffset>>): Map<AlignmentLine, Int> {
          // Контракт: «по базовой линии своего первого текста» — первого по порядку детей, а не самого верхнего.
          val line = offsets.firstNotNullOfOrNull { (child, offset) ->
              child.findTextBaseline()
                  ?.let { baseline -> offset.y + baseline }
          }
          return mapOf(FirstBaseline to (line ?: AlignmentLine.Unspecified))
      }

      private fun isPinned(measurable: IntrinsicMeasurable): Boolean {
          val layout = measurable.getLayout()
          return layout.position is LayoutPosition.Pinned
      }
  }
  ```
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*ContainerArrangementExtSpec*' --tests '*ContainerMeasurePolicySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`, порог покрытия 100
- [x] Дети располагаются по модели `arrangement` — проверено спеками
- [x] Крайние случаи обработаны: закреплённый от края поверх отступов и от содержимого, текст только у закреплённого, закреплённый не влияет на ширину, в наложении только `fill`, детей нет

## PR 7: `ContainerView` рисует контейнер из модели
**Объём:** модуль `uidesign-compose-container` — события, компонент; ≈ 6 файлов

### Задача 15: событие контейнера становится `ContainerInteraction`
- Создать: `container/event/ContainerEventExt.kt` — перевод события
- Создать: `container/event/CreateContainerEventConsumer.kt` — получатель событий контейнера
- Создать: `containerTest/event/CreateContainerEventConsumerSpec.kt` — `Click`, `LongPress`

- [x] 1. Тест: оба события. Файл `containerTest/event/CreateContainerEventConsumerSpec.kt`:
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
- [x] 2. Минимальный код: перевод события.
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
- [x] 3. Запустить `./gradlew :uidesign-compose-container:desktopTest --tests '*CreateContainerEventConsumerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 16: `ContainerView`
- Изменить: `gradle/libs.versions.toml:24` — библиотека `uidesign-renderers`
- Изменить: `uidesign-compose-container/build.gradle.kts:8` — зависимость
- Создать: `container/ContainerView.kt` — компонент

Тест: не применим — `@Composable` не входит в покрытие (`docs/project/deviations.md`, `KT-TEST-7`), расчёты и события проверены в задачах 3–15. Вид и нажатия — ручная проверка в приёмке.

- [x] 1. Код: зависимость и компонент.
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
- [x] 2. Запустить `./gradlew :uidesign-compose-container:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew :uidesign-compose-core:check :uidesign-compose-container:check --parallel` — `BUILD SUCCESSFUL`, порог покрытия 100 в обоих модулях
- [x] Тестов на Compose в модуле нет: `git grep -nE 'ImageComposeScene|runComposeUiTest' -- uidesign-compose-container` ничего не выводит, папки `uidesign-compose-container/src/desktopTest` нет
- [x] Крайние случаи обработаны: у модели нет детей, у ребёнка нет `id`
- [x] Ручная проверка до PR, временный код в репозиторий не попадает. Собрать `Container` по образцу `ContainerProductCardSample.json` из `ui-design-system`: фото, название и цена — вложенные `Container` с разным фоном, крестик — `Container` с `click` и `pinned` справа сверху. `ComponentRenderers` — временный, его `Container` вызывает `ContainerView` — ✋ вручную: не автоматизируется, проверяет человек
  - на десктопе и на Android фото, название и цена стоят в колонке, крестик — в правом верхнем углу
  - нажатие на крестик — приходит только его событие, нажатие на карточку — событие карточки
  - на Android волна от нажатия расходится от пальца и не выходит за скруглённые углы (осталось от #50)
- [x] Ручная проверка на десктопе — то, что зависит от самого Compose. `ComponentRenderers` — тот же временный — ✋ вручную: не автоматизируется, проверяет человек
  - письмо справа налево (`LocalLayoutDirection provides LayoutDirection.Rtl`): строка начинается справа, крестик с `pinned` у конца — слева
  - контейнер внутри `verticalScroll`: ребёнок с высотой `fill` занимает высоту по содержимому, ошибки нет
  - колонка `hug` с `LazyColumn` по содержимому рисуется. `LazyRow` с высотой `fill` и шириной `fixed` рядом с текстом `fill` по ширине рисуется, с шириной `hug` — Compose завершается ошибкой, как написано в KDoc
  - строка с `baseline`, текст и карточка: картинка, под ней такой же текст, в углу метка с `pinned`. Тексты стоят на одной линии, метка её не сбивает. Карточка без текста под картинкой стоит на линии нижним краем
  - то же, но картинка с меткой — отдельный контейнер внутри карточки: тексты по-прежнему на одной линии
  - строка: текст `fill` по ширине и вложенная строка `fill` по высоте с двумя детьми и крестиком `pinned`. Вложенная строка шириной по детям, крестик её не расширяет
- [x] Критерии цели из «Обзора» — по пунктам — ✋ вручную: проверка глазами и нажатие на ребёнка не автоматизируются, проверяет человек; остальные пункты подтверждены спеками и `check`

## Открыто
Нет.

## После завершения
Нет.
