package io.github.nakulov.uidesign.compose.sample.catalog

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.uidesign.compose.sample.catalog.main.router.CatalogRoute
import io.github.nakulov.uidesign.compose.sample.catalog.main.view.CatalogView
import io.github.nakulov.uidesign.compose.sample.catalog.main.viewmodel.CatalogViewModel

@ScreenEntry
internal val catalogEntry = createScreenEntry<CatalogRoute, CatalogView, CatalogViewModel>()
