package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.geometry.Offset
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerArrangement
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.components.container.ContainerVerticalAlignment
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentId
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.github.nakulov.uidesign.foundation.size.Size
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.github.nakulov.uidesign.runtime.ColorValue
import io.github.nakulov.uidesign.runtime.Interaction

const val SCREEN_TAG = "screen"
const val CARRIER_ID = "carrier"

/** Носитель 100 с красным фоном; в правом верхнем углу — синий бейдж 20 с зазором 4. */
fun makeCarrier(events: Set<ContainerEvent>?): Container {
    return makeCarrierWith(events, makeBadge())
}

/** Вместо бейджа — индикатор со своими событиями. */
fun makeActiveBadgeCarrier(events: Set<ContainerEvent>, badgeEvents: Set<ContainerEvent>): Container {
    return makeCarrierWith(events, makeContainer(size = 20).copy(events = badgeEvents))
}

/** С тенью; зелёное содержимое шире носителя и выступает за него вправо. */
fun makeShadowCarrier(): Container {
    val carrier = makeCarrier(events = null)
    return carrier.copy(
        appearance = makeAppearance(hex = "#FF0000").copy(shadow = Elevation.Xl),
        children = listOf(makeWideChild()),
    )
}

fun makeCard(events: Set<ContainerEvent>, child: Component): Container {
    return makeContainer(size = 200).copy(
        appearance = Appearance.Plain(),
        events = events,
        children = listOf(child),
    )
}

fun makeSentClick(event: ContainerEvent.Click): List<Interaction> {
    return listOf(ContainerInteraction.Click(event = event))
}

fun makeSentLongPress(event: ContainerEvent.LongPress): List<Interaction> {
    return listOf(ContainerInteraction.LongPress(event = event))
}

fun makeCarrierPoint(): Offset {
    return Offset(x = 90f, y = 90f)
}

/** Часть бейджа внутри носителя. */
fun makeBadgePoint(): Offset {
    return Offset(x = 136f, y = 44f)
}

/** Часть бейджа за границей носителя. */
fun makeOuterBadgePoint(): Offset {
    return Offset(x = 146f, y = 34f)
}

/** Зазор между бейджем и носителем. */
fun makeGapPoint(): Offset {
    return Offset(x = 128f, y = 45f)
}

private fun makeCarrierWith(events: Set<ContainerEvent>?, badge: Component): Container {
    return makeContainer(size = 100).copy(
        id = ComponentId(value = CARRIER_ID),
        events = events,
        indicators = listOf(makeIndicator(badge)),
    )
}

private fun makeBadge(): Badge {
    return Badge(layout = makeLayout(size = 20), appearance = makeAppearance(hex = "#0000FF"))
}

private fun makeWideChild(): Container {
    return makeContainer(size = 50).copy(
        layout = makeLayout(size = 50).copy(width = makeDimension(size = 180)),
        appearance = makeAppearance(hex = "#00FF00"),
    )
}

private fun makeContainer(size: Int): Container {
    return Container(
        layout = makeLayout(size),
        appearance = makeAppearance(hex = "#FF0000"),
        arrangement = ContainerArrangement.Overlay(
            horizontal = ContainerHorizontalAlignment.Start,
            vertical = ContainerVerticalAlignment.Top,
        ),
    )
}

private fun makeIndicator(content: Component): ComponentIndicator {
    return ComponentIndicator(
        anchor = ComponentIndicatorAnchor.TopEnd,
        content = content,
        gap = Spacing.Xs,
    )
}

private fun makeLayout(size: Int): Layout {
    return Layout(width = makeDimension(size), height = makeDimension(size))
}

private fun makeDimension(size: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
}

private fun makeAppearance(hex: String): Appearance.Plain {
    val color = ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
    return Appearance.Plain(background = AppearanceFill.Solid(value = color))
}
