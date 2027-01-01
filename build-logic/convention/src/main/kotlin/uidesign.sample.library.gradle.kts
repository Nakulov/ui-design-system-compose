import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.SampleBuild
import io.github.nakulov.uidesign.buildlogic.createNamespace
import io.github.nakulov.uidesign.buildlogic.libs

// Модуль экранов сэмпла: общая основа KMP, маршруты на kotlinx.serialization, экраны Strata на Dagger.
plugins {
    id(/* id = */ "uidesign.kmp")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "io.github.nakulov.strata.dagger")
    id(/* id = */ "uidesign.sample.checks")
}

kotlin {
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        namespace = createNamespace(SampleBuild.GROUP)
    }
    sourceSets {
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
        }
    }
}
