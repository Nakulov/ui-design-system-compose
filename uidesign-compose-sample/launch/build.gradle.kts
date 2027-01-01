plugins {
    alias(libs.plugins.uidesign.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Базовые классы частей — в API модуля: приложение называет их в своей Activity.
            api(libs.strata.screen)
            implementation(libs.compose.foundation)
        }
    }
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
