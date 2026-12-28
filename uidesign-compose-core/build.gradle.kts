plugins {
    alias(libs.plugins.uidesign.shared)
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
