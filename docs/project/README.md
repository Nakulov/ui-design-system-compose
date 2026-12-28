# Правила проекта

Дополняют банк знаний `engineering-standards`. Найди строку своей работы и прочитай её файл целиком.

| Делаешь | Читай | Запусти |
|---------|-------|---------|
| добавляешь модуль | [modules.md](modules.md) | до коммита: `./gradlew build` — `BUILD SUCCESSFUL` |
| делаешь или правишь компонент | [components.md](components.md) | до коммита: `./gradlew :<модуль>:check` — `BUILD SUCCESSFUL` |
| меняешь публичный API модуля | — | после правки: `./gradlew :<модуль>:updateKotlinAbi` — отдельной командой, не вместе с `build` или `check` |
