import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.createNamespace
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

plugins {
    id(/* id = */ "uidesign.kmp")
    id(/* id = */ "uidesign.checks")
}

kotlin {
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
                // Значение CompositionLocal читается только в @Composable, обычным тестом его не вызвать.
                classes("io.github.nakulov.uidesign.compose.core.color.LocalDarkThemeKt")
            }
        }
    }
}
