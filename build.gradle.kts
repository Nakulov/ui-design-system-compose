// Плагины загружаются один раз на всю сборку. Без этого блока каждый модуль загрузил бы их заново, и Kotlin
// предупредил бы: «The Kotlin Gradle plugin was loaded multiple times».
plugins {
    alias(libs.plugins.uidesign.sample.library) apply false
}
