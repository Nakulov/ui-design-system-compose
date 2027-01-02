package io.github.nakulov.uidesign.compose.core.color

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/**
 * Режим, который задаёт приложение: `true` — тёмный, `false` — светлый, `null` — как в системе.
 */
public val LocalDarkTheme: ProvidableCompositionLocal<Boolean?> = compositionLocalOf { null }
