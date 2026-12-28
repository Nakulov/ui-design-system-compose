# ui-design-system-compose

Компоненты дизайн-системы [ui-design-system](https://github.com/Nakulov/ui-design-system) на Compose Multiplatform для Android и десктопа. Модели компонентов приходят оттуда готовыми артефактами, здесь — их отрисовка.

## Модули

| Модуль | Что в нём |
|--------|-----------|
| `uidesign-compose-core` | общий код компонентов |

## Сборка

Нужны JDK 21 и токен GitHub с правом `read:packages`: плагин стандарта, KotestKit и модели лежат в GitHub Packages. Логин и токен — в `~/.gradle/gradle.properties`:

```properties
gpr.user=<логин GitHub>
gpr.key=<токен>
```

```sh
./gradlew build
```

## Где что искать

| Что | Где |
|-----|-----|
| Правила проекта и команды | [docs/project/README.md](docs/project/README.md) |
| Как добавить модуль | [docs/project/modules.md](docs/project/modules.md) |
| Как сделать компонент | [docs/project/components.md](docs/project/components.md) |
| Контракты и модели | [ui-design-system](https://github.com/Nakulov/ui-design-system) |
| Задачи | [GitHub Issues](https://github.com/Nakulov/ui-design-system-compose/issues) |

## Процесс

Работаем по стандарту [engineering-standards](https://github.com/Nakulov/engineering-standards): груминг → план → выполнение → PR в `dev`. Его скиллы подключены плагином в `.claude/settings.json`.
