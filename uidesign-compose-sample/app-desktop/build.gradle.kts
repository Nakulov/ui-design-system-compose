plugins {
    alias(libs.plugins.uidesign.sample.desktop)
}

dependencies {
    implementation(projects.uidesignComposeSample.catalog)
    implementation(libs.strata.navigation.adaptive)
    implementation(libs.compose.ui)
    // Главный поток Compose Desktop — Swing: без этой зависимости нет Dispatchers.Main.
    implementation(libs.kotlinx.coroutines.swing)
}

val appPackage = "io.github.nakulov.uidesign.compose.sample.app.desktop"
val mainClassName = "$appPackage.MainKt"

compose.desktop {
    application {
        mainClass = mainClassName
    }
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}

kover {
    reports {
        filters {
            excludes {
                // Точка входа: application { } держит поток до закрытия окна, в тестах её не вызвать.
                classes(
                    mainClassName,
                    "$mainClassName\$*",
                    "$appPackage.ComposableSingletons\$MainKt",
                )
            }
        }
    }
}
