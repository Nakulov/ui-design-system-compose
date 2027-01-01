package io.github.nakulov.uidesign.compose.sample.catalog.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog.CatalogFeature
import io.github.nakulov.uidesign.compose.sample.catalog.main.view.model.CatalogViewState
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class CatalogViewModel
@Inject constructor(
    feature: CatalogFeature,
) : StrataViewModel<CatalogViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<CatalogViewState> = viewStateOf(feature) { _ -> CatalogViewState }

    override val actions: NoActions = NoActions
}
