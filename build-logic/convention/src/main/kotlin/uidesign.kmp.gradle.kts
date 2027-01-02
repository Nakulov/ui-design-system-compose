import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.PlatformVersions
import io.github.nakulov.uidesign.buildlogic.libs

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
        // Отступление от KT-NAME-12 (docs/project/deviations.md): спеки commonTest идут и на Android JVM.
        withHostTest {
            // Неподменённый вызов Android API в тесте падает, а не возвращает молча null или 0.
            isReturnDefaultValues = false
        }
    }
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotestkit)
            implementation(libs.mockk)
        }
    }
}
