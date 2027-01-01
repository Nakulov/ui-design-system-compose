package io.github.nakulov.uidesign.compose.sample.catalog.main.view

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.uidesign.compose.sample.catalog.main.view.model.CatalogViewState
import javax.inject.Inject

private const val EMPTY_TEXT = "Компонентов пока нет"

internal class CatalogView
@Inject constructor() : StrataView<CatalogViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: CatalogViewState, actions: NoActions) {
        BasicText(EMPTY_TEXT, Modifier.safeDrawingPadding())
    }
}
