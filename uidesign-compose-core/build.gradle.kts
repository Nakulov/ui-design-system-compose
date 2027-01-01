plugins {
    alias(libs.plugins.uidesign.compose.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Модели и ComponentRenderers — часть API: модули компонентов получают их вместе с core.
            api(libs.uidesign.renderers)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
