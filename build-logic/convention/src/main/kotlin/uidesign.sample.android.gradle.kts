import io.github.nakulov.uidesign.buildlogic.SampleBuild
import io.github.nakulov.uidesign.buildlogic.createNamespace
import io.github.nakulov.uidesign.buildlogic.libs

// Android-приложение сэмпла: Compose и граф Dagger со всеми экранами. Kotlin встроен в AGP 9, отдельный плагин Kotlin
// не применяется.
plugins {
    id(/* id = */ "com.android.application")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    id(/* id = */ "uidesign.sample.checks")
}

android {
    namespace = createNamespace()
    compileSdk {
        version = release(SampleBuild.ANDROID_COMPILE_SDK) {
            minorApiLevel = SampleBuild.ANDROID_COMPILE_SDK_MINOR
        }
    }
    defaultConfig {
        applicationId = createNamespace()
        minSdk = SampleBuild.ANDROID_MIN_SDK
        targetSdk = SampleBuild.ANDROID_TARGET_SDK
    }
}

kotlin {
    jvmToolchain(SampleBuild.JVM_VERSION)
}

dependencies {
    testImplementation(libs.kotestkit)
    testImplementation(libs.mockk)
}
