import dev.detekt.gradle.Detekt
import io.github.nakulov.uidesign.buildlogic.libs
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Проверки модуля сэмпла: общие проверки, правила Strata для detekt и исключения для созданного кода. Применяют
// uidesign.sample.library, uidesign.sample.android и uidesign.sample.desktop — после плагина Kotlin.
plugins {
    id(/* id = */ "uidesign.checks")
}

dependencies {
    "detektPlugins"(libs.strata.detekt)
}

// Код, созданный при сборке, никто не правит: стандарт проверяет только написанный.
tasks.withType<Detekt>()
    .configureEach {
        exclude { element ->
            val file = element.file
            "/build/generated/" in file.invariantSeparatorsPath
        }
    }

// Android lint читает папку созданного кода, но KSP не ждёт: без порядка он падает, если KSP в этот момент её
// переписывает.
tasks.named { name -> name.startsWith(prefix = "lintAnalyze") }
    .configureEach {
        mustRunAfter(tasks.named { name -> name.startsWith(prefix = "ksp") })
    }

extensions.configure<KoverProjectExtension> {
    currentProject {
        sources {
            // Java в модулях нет: её создаёт только Dagger.
            excludeJava = true
        }
    }
    reports {
        filters {
            excludes {
                // Отступление от KT-TEST-7 (docs/project/deviations.md): тесты на созданный код не пишем.
                // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана и по @StrataApp.
                classes(
                    "*EntryModule",
                    "*EntryModule\$*",
                    "*EntryBindings",
                    "*EntryBindings\$*",
                    "*EntryComponent",
                    "*EntryComponent\$*",
                    "*.StrataAppModule",
                    "*.StrataAppModule\$*",
                    "*StackComponent",
                    "*StackComponent\$*",
                    "*StackModules",
                    "io.github.nakulov.strata.dagger.index.*",
                )
            }
        }
    }
}
