# Раскладка и имена файлов

Дополняет правила банка `COM-PKG` и `KT-NAME` для `uidesign-compose-core` и модулей компонентов. Модели лежат в библиотеке `uidesign-models`, сущности и их части описаны в контрактах `ui-design-system`.

### LAYOUT-1. Пакет `core` — сущность контракта
Почему: место файла видно по модели, имена те же, что в контрактах.
- Пакеты лежат рядом, друг в друга не вкладываются.
- Внутренний тип — в пакете своей сущности: `AppearanceStroke` → `appearance/`.
- Пакет появляется вместе с первым файлом.

```text
// Разрешено
core/
  appearance/
  corners/
  color/

// Запрещено
core/
  appearance/
    corners/
```

### LAYOUT-2. Функции к модели `X` — в `XExt.kt` и `XModifierExt.kt`
Почему: модель лежит в другой библиотеке, положить расширение рядом с ней нельзя.
- `XExt.kt` — расчёты и преобразования: `CornerRadius.toShape()` в `CornerRadiusExt.kt`.
- `XModifierExt.kt` — применение к `Modifier`: `Modifier.makeLayout(…)` в `LayoutModifierExt.kt`.
- В файле может быть несколько функций: отступление от `KT-NAME-3`, [deviations.md](deviations.md).

### LAYOUT-3. Расширение `Modifier` — с приставкой `make`
Почему: `KT-NAME-9`; имя не спутать с `padding` и `layout` из Compose.

```kotlin
// Разрешено
Modifier.makePadding(component.padding)

// Запрещено
Modifier.padding(component.padding)
```

### LAYOUT-4. Модуль компонента: в корне — сам компонент, части — в пакетах
Почему: по корню видно, что за компонент, а код части лежит в одном месте.
- Имя пакета — часть из контракта, в нижнем регистре: `clearButton` → `clearbutton/`.
- Часть одна — модуль плоский (`COM-PKG-1`).

```text
textfield/
  TextFieldView.kt
  keyboard/
    KeyboardExt.kt
  placeholder/
    PlaceholderView.kt
```

### LAYOUT-5. Функция, которая рисует UI, — `XView` в `XView.kt`
Почему: имя не совпадает с моделью `X` и функциями Compose (`Text`, `Image`).
- Расширение `Modifier` остаётся в `XModifierExt.kt`, даже если рисует фон или обводку.
