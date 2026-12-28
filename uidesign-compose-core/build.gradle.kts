plugins {
    alias(libs.plugins.uidesign.multiplatform)
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
