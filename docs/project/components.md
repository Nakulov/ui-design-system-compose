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
