package io.github.nakulov.uidesign.sample.catalog.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("catalog")
data object CatalogRoute : Route
