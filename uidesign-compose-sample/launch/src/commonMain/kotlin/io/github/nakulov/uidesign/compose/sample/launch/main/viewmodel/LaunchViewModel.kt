package io.github.nakulov.uidesign.compose.sample.launch.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import io.github.nakulov.uidesign.compose.sample.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.uidesign.compose.sample.launch.main.view.model.LaunchViewState
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class LaunchViewModel
@Inject constructor(
    feature: LaunchFeature,
) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<LaunchViewState> = viewStateOf(feature) { _ -> LaunchViewState }

    override val actions: NoActions = NoActions
}
