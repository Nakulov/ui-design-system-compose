package io.github.nakulov.uidesign.compose.sample.app.android

import androidx.compose.runtime.Composable
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.uidesign.compose.sample.catalog.main.router.CatalogRoute
import io.github.nakulov.uidesign.compose.sample.launch.main.view.LaunchView
import io.github.nakulov.uidesign.compose.sample.launch.main.view.model.LaunchViewState
import io.github.nakulov.uidesign.compose.sample.launch.main.viewmodel.LaunchViewModel

// Только открывает стек: все части, как и экраны, создаёт Dagger.
@ActivityEntry
internal class LaunchActivity :
    InjectedActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchView, LaunchViewModel>(
        viewModelClass = LaunchViewModel::class,
    ) {

    override val startRoute: Route = CatalogRoute

    @Composable
    override fun createSceneStrategies(): List<SceneStrategy<Route>> {
        return listOf(rememberListDetailStrategy())
    }
}
