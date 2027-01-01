package io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog.model.CatalogState
import javax.inject.Inject

// Пустая: компонентов в каталоге пока нет, показывать и открывать нечего.
internal class CatalogFeature
@Inject constructor() :
    Feature<CatalogAction, CatalogState, CatalogAction, NoNavigation>(
        initialState = CatalogState,
        actor = CatalogActor(),
        reducer = { state, _ -> state },
    )
