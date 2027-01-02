plugins {
    alias(libs.plugins.uidesign.compose.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.uidesignComposeCore)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
