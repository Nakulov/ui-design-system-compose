import io.github.nakulov.uidesign.buildlogic.PlatformVersions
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
    namespace = createNamespace(SampleBuild.GROUP)
    compileSdk {
        version = release(PlatformVersions.ANDROID_COMPILE_SDK) {
            minorApiLevel = PlatformVersions.ANDROID_COMPILE_SDK_MINOR
        }
    }
    defaultConfig {
        applicationId = createNamespace(SampleBuild.GROUP)
        minSdk = PlatformVersions.ANDROID_MIN_SDK
        targetSdk = SampleBuild.ANDROID_TARGET_SDK
    }
}

kotlin {
    jvmToolchain(PlatformVersions.JVM)
}

dependencies {
    testImplementation(libs.kotestkit)
    testImplementation(libs.mockk)
}
