import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.SampleBuild
import io.github.nakulov.uidesign.buildlogic.createNamespace
import io.github.nakulov.uidesign.buildlogic.libs

// Модуль экранов сэмпла: KMP с целями Android и десктоп, Compose, маршруты на kotlinx.serialization, экраны Strata
// на Dagger.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "org.jetbrains.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger")
    id(/* id = */ "uidesign.sample.checks")
}

kotlin {
    jvmToolchain(SampleBuild.JVM_VERSION)
    jvm(name = "desktop")
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        namespace = createNamespace()
        compileSdk {
            version = release(SampleBuild.ANDROID_COMPILE_SDK) {
                minorApiLevel = SampleBuild.ANDROID_COMPILE_SDK_MINOR
            }
        }
        minSdk = SampleBuild.ANDROID_MIN_SDK
    }
    sourceSets {
        // Спеки общего кода идут на JVM-цели (KT-NAME-12).
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit)
            implementation(libs.kotestkit.serialization)
            implementation(libs.mockk)
        }
    }
}
