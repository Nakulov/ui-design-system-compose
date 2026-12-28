# Компоненты

## Откуда знания о компоненте

| Что | Где |
|-----|-----|
| поля, значения по умолчанию | модель из `uidesign-models` |
| назначение типа и поля | `@Documentation(description = …)` в модели |
| поведение | `@Documentation(behavior = …)` у класса модели, у базового интерфейса `Component` и у типов полей: общее поведение описано в `Component`, `Layout`, `Event`, `Appearance` |
| сигнатура функции | `ComponentRenderers` из `uidesign-renderers` |
| вид | Figma: файл [PluginTest](https://www.figma.com/design/OcmhZW9KunFMsbpUN0DIN7/PluginTest), страница `Samples`, карточки `<Компонент>#<образец>` |

## Как открыть модель

В IDE — перейти к классу модели и скачать исходники (Download Sources).

В терминале — исходники лежат в `uidesign-models-desktop-<версия>-sources.jar`, версия — `uidesign` в `gradle/libs.versions.toml`. Токену `gh` нужно право `read:packages`: `gh auth refresh -s read:packages`.

```sh
curl -fL --create-dirs -u "$(gh api user --jq .login):$(gh auth token)" -o build/models-sources.jar https://maven.pkg.github.com/Nakulov/ui-design-system/io/github/nakulov/uidesign-models-desktop/<версия>/uidesign-models-desktop-<версия>-sources.jar
unzip -p build/models-sources.jar 'commonMain/io/github/nakulov/uidesign/components/container/Container.kt'
```

## Как собрать компонент

Коробку — размеры, отступы, оформление, нажатия, индикаторы — рисует `ComponentRoot` из `uidesign-compose-core`. Модуль компонента выбирает вид и содержимое по состоянию, переводит свои события в `Interaction` и рисует содержимое:

```kotlin
@Composable
public fun Pressable(
    component: Pressable,
    modifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    ComponentRoot(
        component = component,
        appearance = component.appearance
            .getPlain(component.enabled, isPressed),
        modifier = modifier,
        interactionConsumer = interactionConsumer,
        press = ComponentPress(
            interactionFunction = { event -> makeInteraction(event) },
            isEnabled = component.enabled,
            events = component.events,
            interactionSource = interactionSource,
        ),
    ) {
        ComponentOverlay(contentAlignment = Alignment.Center) {
            RenderChild(component.getChild(isPressed), interactionConsumer = interactionConsumer)
        }
    }
}

private fun Pressable.getChild(isPressed: Boolean): Component {
    return when {
        !enabled -> states.disabled
        isPressed -> states.pressed
        else -> states.default
    }
}

private fun makeInteraction(event: PressableEvent): PressableInteraction {
    return when (event) {
        is PressableEvent.Click -> PressableInteraction.Click(event = event)
        is PressableEvent.LongPress -> PressableInteraction.LongPress(event = event)
    }
}
```

- Детей рисует `RenderChild`, а не `Render`: `Render` — для корня экрана.
- Дети не друг над другом — своя раскладка: `layout` ребёнка даёт `childLayout`, размер `fill` — `getFillSize`.
- Цвет и стиль текста — из темы: `localComponentTheme.current`, `getColor`, `getTextStyle`.
- Код, нужный одному компоненту, остаётся в его модуле.

## Что делать при расхождении

| Расхождение | Решение |
|-------------|---------|
| вид в Compose не такой, как в Figma | делаем как в Figma |
| Figma расходится с описанием в аннотации | верно описание |
| в Figma есть то, чего нет ни в модели, ни в описании | задача в [ui-design-system](https://github.com/Nakulov/ui-design-system/issues), в компонент не добавляем |

## Когда компонент готов

- на каждый пункт «Поведения» есть тест;
- компонент показан в витрине (витрина — #2);
- вид сверен с Figma.

## Отступления от банка

- `KT-NAME-6` — функции `@Composable` называются с заглавной буквы: `Container`, а не `container`. Причина: соглашение Compose, и так же названы функции `ComponentRenderers`. Проверка — `detekt-project.yml`.
- `KT-NAME-12`, `KT-KIT-3` — где лежат спеки и чем заменить интерфейс с `@Composable`-функциями в тестах: [modules.md](modules.md#отступления-от-банка).
