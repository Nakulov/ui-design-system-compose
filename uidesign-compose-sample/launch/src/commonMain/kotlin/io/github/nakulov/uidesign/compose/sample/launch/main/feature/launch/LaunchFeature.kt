package io.github.nakulov.uidesign.compose.sample.launch.main.feature.launch

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.uidesign.compose.sample.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.uidesign.compose.sample.launch.main.feature.launch.model.LaunchState
import javax.inject.Inject

// Пустая: своей логики у Activity нет, всё содержимое — на экранах стека.
class LaunchFeature
@Inject constructor() :
    Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
        initialState = LaunchState,
        actor = LaunchActor(),
        reducer = { state, _ -> state },
    )
