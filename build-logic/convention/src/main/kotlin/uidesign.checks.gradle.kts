import dev.detekt.gradle.extensions.DetektExtension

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
