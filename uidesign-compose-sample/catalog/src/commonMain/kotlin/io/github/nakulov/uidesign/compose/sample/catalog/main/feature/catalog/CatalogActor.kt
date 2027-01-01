package io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.uidesign.compose.sample.catalog.main.feature.catalog.model.CatalogState

// Обработчиков нет, потому что нет действий.
internal class CatalogActor : Actor<CatalogAction, CatalogState, CatalogAction>()
