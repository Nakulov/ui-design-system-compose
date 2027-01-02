plugins {
    alias(libs.plugins.uidesign.compose.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.uidesign.models)
            api(libs.compose.ui)
            api(libs.compose.foundation.layout)
            api(libs.compose.foundation)
            implementation(libs.compose.material.ripple)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
