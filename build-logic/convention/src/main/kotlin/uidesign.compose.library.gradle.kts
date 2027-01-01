import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.createNamespace
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Модуль библиотеки компонентов: общая основа KMP и проверки, без Strata и Dagger.
plugins {
    id(/* id = */ "uidesign.kmp")
    id(/* id = */ "uidesign.checks")
}

kotlin {
    // Без `public` объявление не компилируется: внутренний код не попадает в API библиотеки случайно.
    explicitApi()
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        namespace = createNamespace(group = "io.github.nakulov")
    }
}

extensions.configure<KoverProjectExtension> {
    reports {
        filters {
            excludes {
                // Отступление от KT-TEST-7 (docs/project/deviations.md): Compose не тестируем.
                annotatedBy("androidx.compose.runtime.Composable")
            }
        }
    }
}
