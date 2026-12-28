plugins {
    alias(libs.plugins.uidesign.shared)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Только рипл, без material3: вид компонентов — из модели и темы приложения.
            implementation(libs.compose.material3.ripple)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
