package io.github.nakulov.uidesign.buildlogic

import org.gradle.api.Project

private const val WORD_SEPARATOR = '-'
private const val PACKAGE_SEPARATOR = '.'

// Сэмпл: :design-system-sample-app:app-android → io.github.nakulov.uidesign.sample.app.android.
// Библиотека: :uidesign-compose-core → io.github.nakulov.uidesign.compose.core.
internal fun Project.createNamespace(group: String): String {
    return group + PACKAGE_SEPARATOR + name.replace(WORD_SEPARATOR, PACKAGE_SEPARATOR)
}
