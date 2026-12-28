// Публикация модуля: группа, POM и репозиторий. Имя артефакта — имя модуля.
plugins {
    `maven-publish`
}

group = "io.github.nakulov"

publishing {
    publications.withType<MavenPublication>()
        .configureEach {
            pom {
                name = project.name
                url = "https://github.com/Nakulov/ui-design-system-compose"
            }
        }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/ui-design-system-compose")
            // Логин и токен — свойства GitHubPackagesUsername и GitHubPackagesPassword, нужны только при publish.
            credentials(PasswordCredentials::class)
        }
    }
}
