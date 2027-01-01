package io.github.nakulov.uidesign.compose.sample.catalog.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CATALOG_ROUTE_RESOURCE = "route/catalog.json"

// Как в сохранённом стеке: маршрут — полиморфный Route, его имя — в поле type.
fun makeCatalogRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(CatalogRoute::class)
            }
        }
    }
}
