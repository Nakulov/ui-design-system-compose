# Правила проекта

Дополняют банк знаний `engineering-standards`. Найди строку своей работы и прочитай её файл целиком.

| Делаешь | Читай | Запусти |
|---------|-------|---------|
| пишешь, правишь или проверяешь код Kotlin в модулях | [deviations.md](deviations.md) | `./gradlew :<модуль>:check` — до коммита |
| пишешь, правишь или проверяешь код Kotlin в `build-logic` | [deviations.md](deviations.md) | `./gradlew -p build-logic :convention:check` — до коммита; detekt здесь не подключён, стиль проверяет ревью |
| создаёшь, переносишь или проверяешь файл кода Kotlin в `uidesign-compose-core` или модуле компонента; обсуждаешь их раскладку | [layout.md](layout.md) | — |
| обсуждаешь, планируешь, пишешь, правишь или проверяешь код библиотеки — всё, кроме `uidesign-compose-sample` и `build-logic` | [architecture.md](architecture.md) | — |
