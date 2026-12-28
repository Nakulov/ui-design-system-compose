// Модуль компонента: общий модуль с Compose (uidesign.shared) и коробка компонента из uidesign-compose-core.
plugins {
    id(/* id = */ "uidesign.shared")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Приложение получает обёртку UiDesign и Render вместе с любым компонентом.
            api(project(":uidesign-compose-core"))
        }
    }
}
