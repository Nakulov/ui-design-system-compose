import dev.detekt.gradle.extensions.DetektExtension

// Проверки любого модуля: detekt с правилами стандарта и проекта, тесты на JUnit Platform, покрытие. Применяется после
// плагина Kotlin. Порог покрытия задаёт модуль в `standards { coverageMinBound }`.
plugins {
    id(/* id = */ "standards.kotlin")
}

// Правила проекта поверх стандарта: имена @Composable с заглавной.
extensions.configure<DetektExtension> {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }
