pluginManagement {
    includeBuild(/* rootProject = */ "build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // standards.kotlin публикуется только в GitHub Packages: без gpr.user и gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
            credentials {
                username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                    .orNull
                password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                    .orNull
            }
            // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
            content {
                includeGroup(/* group = */ "standards.kotlin")
                includeGroup(/* group = */ "io.github.nakulov.standards")
            }
        }
    }
}

plugins {
    // Версия строкой: каталог libs в блоке plugins файла settings недоступен.
    id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    val packagesUser = providers.gradleProperty(/* propertyName = */ "gpr.user")
        .orNull
    val packagesKey = providers.gradleProperty(/* propertyName = */ "gpr.key")
        .orNull
    val packagesGroup = "io\\.github\\.nakulov"
    repositories {
        google()
        mavenCentral()
        // KotestKit публикуется только в GitHub Packages.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/KotestKit")
            credentials {
                username = packagesUser
                password = packagesKey
            }
            content {
                includeModuleByRegex(packagesGroup, /* moduleNameRegex = */ "kotestkit.*")
            }
        }
        // Модели и интерфейс отрисовки — GitHub Packages репозитория ui-design-system.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/ui-design-system")
            credentials {
                username = packagesUser
                password = packagesKey
            }
            content {
                includeModuleByRegex(packagesGroup, /* moduleNameRegex = */ "uidesign-(models|renderers).*")
            }
        }
    }
}

rootProject.name = "ui-design-system-compose"

include(":uidesign-compose-core")
