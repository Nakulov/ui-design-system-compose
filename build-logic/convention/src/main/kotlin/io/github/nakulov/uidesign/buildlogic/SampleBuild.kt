package io.github.nakulov.uidesign.buildlogic

internal object SampleBuild {

    const val GROUP = "io.github.nakulov.uidesign.sample"
    // Под неё собраны модели дизайн-системы.
    const val JVM_VERSION = 21
    // compileSdk и minSdk требует Compose 1.13.0: меняются вместе с ним.
    const val ANDROID_COMPILE_SDK = 37
    const val ANDROID_COMPILE_SDK_MINOR = 1
    const val ANDROID_MIN_SDK = 24
    const val ANDROID_TARGET_SDK = 37
}
