import io.github.nakulov.uidesign.buildlogic.libs
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

// Общий модуль с Compose: публикуемый модуль (uidesign.library), Compose (uidesign.compose), модели с интерфейсом
// отрисовки и тесты экрана на десктопе. На нём стоят uidesign-compose-core и модули компонентов (uidesign.component).
plugins {
    id(/* id = */ "uidesign.library")
    id(/* id = */ "uidesign.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Модели, Modifier и интерфейс отрисовки — в публичных сигнатурах модуля.
            api(libs.uidesign.renderers)
            implementation(libs.compose.foundation)
        }
        named(/* name = */ "desktopTest") {
            dependencies {
                implementation(libs.compose.ui.test)
                // Skia под систему, на которой идут тесты: без неё runComposeUiTest не рисует.
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

// Без классов DefaultImpls: они нужны только потребителям, собранным со старым способом, а таких нет.
tasks.withType<KotlinJvmCompile>()
    .configureEach {
        compilerOptions.jvmDefault = JvmDefaultMode.NO_COMPATIBILITY
    }
