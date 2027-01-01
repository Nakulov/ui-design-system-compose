import io.github.nakulov.uidesign.buildlogic.PlatformVersions
import io.github.nakulov.uidesign.buildlogic.libs

// Десктоп-приложение сэмпла: Kotlin JVM, Compose Desktop, граф Dagger со всеми экранами. Главный класс задаёт модуль
// в `compose.desktop`.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    id(/* id = */ "uidesign.sample.checks")
}

kotlin {
    jvmToolchain(PlatformVersions.JVM)
}

dependencies {
    testImplementation(libs.kotestkit)
    testImplementation(libs.mockk)
}
