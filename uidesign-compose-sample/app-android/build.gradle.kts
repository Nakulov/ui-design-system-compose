plugins {
    alias(libs.plugins.uidesign.sample.android)
}

dependencies {
    implementation(projects.uidesignComposeSample.catalog)
    implementation(projects.uidesignComposeSample.launch)
    implementation(libs.strata.navigation.adaptive)
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
