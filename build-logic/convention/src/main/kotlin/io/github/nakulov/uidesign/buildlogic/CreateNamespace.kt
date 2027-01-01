package io.github.nakulov.uidesign.buildlogic

import org.gradle.api.Project

private const val WORD_SEPARATOR = '-'
private const val PACKAGE_SEPARATOR = '.'

// :design-system-sample-app:app-android → io.github.nakulov.uidesign.sample.app.android.
internal fun Project.createNamespace(): String {
    return SampleBuild.GROUP + PACKAGE_SEPARATOR + name.replace(WORD_SEPARATOR, PACKAGE_SEPARATOR)
}
