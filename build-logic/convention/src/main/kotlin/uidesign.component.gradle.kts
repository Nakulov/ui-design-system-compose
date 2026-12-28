import io.github.nakulov.uidesign.buildlogic.libs

// Модуль компонента: публикуемый модуль (uidesign.library) с Compose (uidesign.compose) и интерфейсом отрисовки.
plugins {
    id(/* id = */ "uidesign.library")
    id(/* id = */ "uidesign.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Модели, Modifier и интерфейс отрисовки — в публичных сигнатурах компонента.
            api(libs.uidesign.renderers)
        }
    }
}
