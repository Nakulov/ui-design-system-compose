plugins {
    `kotlin-dsl`
}

dependencies {
    // Скрипты подключают плагины по id без версии: классы и версии даёт build-logic, а не корень сборки.
    implementation(libs.plugins.kotlin.multiplatform.toMarker())
    implementation(libs.plugins.kotlin.jvm.toMarker())
    implementation(libs.plugins.kotlin.compose.toMarker())
    implementation(libs.plugins.kotlin.serialization.toMarker())
    implementation(libs.plugins.android.application.toMarker())
    implementation(libs.plugins.android.kotlin.multiplatform.library.toMarker())
    implementation(libs.plugins.compose.multiplatform.toMarker())
    implementation(libs.plugins.standards.kotlin.toMarker())
    implementation(libs.plugins.strata.dagger.screens.toMarker())
    implementation(libs.plugins.strata.dagger.app.toMarker())
    // detekt и Kover применяет standards.kotlin; их классы нужны плагинам проверок и библиотеки.
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    // Типизированный каталог в скриптах (`libs.kotestkit`): приём опирается на сгенерированный класс Gradle
    // и может сломаться при обновлении Gradle — опечатка в имени библиотеки зато видна при компиляции build-logic.
    val catalogClasses = libs.javaClass
        .superclass
        .protectionDomain
        .codeSource
        .location
    implementation(files(catalogClasses))
}

// Маркер `<id>:<id>.gradle.plugin` — артефакт, по которому Gradle находит плагин по id.
fun Provider<PluginDependency>.toMarker(): Provider<String> = map { plugin ->
    val version = plugin.version
    "${plugin.pluginId}:${plugin.pluginId}.gradle.plugin:${version.requiredVersion}"
}
