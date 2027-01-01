package io.github.nakulov.uidesign.sample.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.uidesign.sample.catalog.main.router.CatalogRoute

// Содержимое окна. Стек хранит окно.
@Composable
internal fun SampleApp(component: AppComponent) {
    val stack = rememberStack(component.getMainStack())
    val holder = rememberNavigationHolder(stack.screens, CatalogRoute)
    StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy()))
}
