import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.PlatformVersions
import io.github.nakulov.uidesign.buildlogic.libs

// Основа KMP-модуля сэмпла и библиотеки: цели Android и десктоп, Compose, библиотеки тестов. Пакет модуля задаёт плагин,
// который её применяет.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.compose")
}

kotlin {
    jvmToolchain(PlatformVersions.JVM)
    jvm(name = "desktop")
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        compileSdk {
            version = release(PlatformVersions.ANDROID_COMPILE_SDK) {
                minorApiLevel = PlatformVersions.ANDROID_COMPILE_SDK_MINOR
            }
        }
        minSdk = PlatformVersions.ANDROID_MIN_SDK
    }
    sourceSets {
        // Спеки общего кода идут на JVM-цели (KT-NAME-12).
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit)
            implementation(libs.mockk)
        }
    }
}
