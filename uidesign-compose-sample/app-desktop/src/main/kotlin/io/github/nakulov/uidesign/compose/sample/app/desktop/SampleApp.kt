package io.github.nakulov.uidesign.compose.sample.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.uidesign.compose.sample.catalog.main.router.CatalogRoute

// Стек — здесь, а не в main() рядом с компонентом: rememberStack хранит его в окне и вне Window падает.
@Composable
internal fun SampleApp(component: AppComponent) {
    val stack = rememberStack(component.getMainStack())
    val holder = rememberNavigationHolder(stack.screens, CatalogRoute)
    StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy()))
}
