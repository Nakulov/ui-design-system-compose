dependencyResolutionManagement {
    val gprUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
        .orNull
    val gprKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
        .orNull
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // standards.kotlin публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
            credentials {
                username = gprUser
                password = gprKey
            }
            // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
            content {
                includeGroup(/* group = */ "standards.kotlin")
                includeGroup(/* group = */ "io.github.nakulov.standards")
            }
        }
        // Плагины Strata — тоже только в GitHub Packages. Группы маркеров — по id плагинов.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroupAndSubgroups(/* groupPrefix = */ "io.github.nakulov.strata")
            }
        }
    }
    versionCatalogs {
        create(/* name = */ "libs") {
            // Один каталог на сборку и build-logic: версии плагинов не дублируются.
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
