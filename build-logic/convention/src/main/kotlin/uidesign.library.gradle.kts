import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

// Публикуемый модуль без Compose: KMP-модуль (uidesign.multiplatform), публикация (uidesign.publishing) и контроль
// публичного API. Эталон — api/<цель>/<модуль>.api в git: изменение API видно в диффе PR.
plugins {
    id(/* id = */ "uidesign.multiplatform")
    id(/* id = */ "uidesign.publishing")
}

kotlin {
    explicitApi()
    // DSL экспериментальный, без opt-in не компилируется. checkKotlinAbi в check валит сборку с устаревшим эталоном.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}
