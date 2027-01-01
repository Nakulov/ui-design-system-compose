package io.github.nakulov.uidesign.buildlogic

internal object PlatformVersions {

    const val JVM = 21
    // compileSdk и minSdk требует Compose 1.13.0: меняются вместе с ним.
    const val ANDROID_COMPILE_SDK = 37
    const val ANDROID_COMPILE_SDK_MINOR = 1
    const val ANDROID_MIN_SDK = 24
}
