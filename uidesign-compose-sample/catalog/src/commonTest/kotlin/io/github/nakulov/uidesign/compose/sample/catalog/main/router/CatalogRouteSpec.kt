package io.github.nakulov.uidesign.compose.sample.catalog.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CatalogRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом стеке: смена имени сбросила бы его.
    withJson(makeCatalogRouteJson()) {
        shouldDecodeTest<Route>(CATALOG_ROUTE_RESOURCE, CatalogRoute)
        shouldEncodeTest<Route>(CatalogRoute, CATALOG_ROUTE_RESOURCE)
    }
})
