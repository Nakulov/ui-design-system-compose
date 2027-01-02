pluginManagement {
    includeBuild(/* rootProject = */ "build-logic")
    // Блок не видит объявлений вне себя, поэтому ключи читаются и здесь, и в dependencyResolutionManagement.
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
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/strata")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroupAndSubgroups(/* groupPrefix = */ "io.github.nakulov.strata")
            }
        }
    }
}

plugins {
    // Версия строкой: каталог libs в блоке plugins настроек недоступен.
    id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    val gprUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
        .orNull
    val gprKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
        .orNull
    repositories {
        google()
        mavenCentral()
        // KotestKit публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/KotestKit")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroup(/* group = */ "io.github.nakulov")
            }
        }
        // Модели дизайн-системы — тоже только в GitHub Packages. Группа общая с KotestKit, поэтому отбор по имени.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/ui-design-system")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeModuleByRegex(/* groupRegex = */ "io\\.github\\.nakulov", /* moduleNameRegex = */ "uidesign-.*")
            }
        }
        // Модули Strata — тоже только в GitHub Packages.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/strata")
            credentials {
                username = gprUser
                password = gprKey
            }
            content {
                includeGroup(/* group = */ "io.github.nakulov.strata")
            }
        }
    }
}

enableFeaturePreview(/* name = */ "TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "ui-design-system-compose"

include(":uidesign-compose-sample:app-android")
include(":uidesign-compose-sample:app-desktop")
include(":uidesign-compose-sample:catalog")
include(":uidesign-compose-sample:launch")
include(":uidesign-compose-core")
include(":uidesign-compose-container")
