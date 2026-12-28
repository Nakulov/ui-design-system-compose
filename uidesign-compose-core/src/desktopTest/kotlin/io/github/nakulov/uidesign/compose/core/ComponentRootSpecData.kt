package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerArrangement
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.ContainerVerticalAlignment
import io.github.nakulov.uidesign.compose.core.layout.makeFill
import io.github.nakulov.uidesign.compose.core.layout.makeFixed
import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.appearance.AppearanceStroke
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentId
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.core.component.ComponentTestId
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.borderwidth.BorderWidth
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.github.nakulov.uidesign.runtime.ColorValue

const val SCREEN_TAG = "screen"
const val CARRIER_ID = "carrier"
const val CARRIER_TAG = "carrierTag"
const val BADGE_COLOR = "#0000FF"
private const val CARRIER_COLOR = "#FF0000"
private const val CONTENT_COLOR = "#00FF00"

/** Носитель 100 с красным фоном; в правом верхнем углу — синий бейдж 20 с зазором 4. */
fun makeCarrier(events: Set<ContainerEvent>?): Container {
    return makeCarrierWith(events, makeTopIndicator(makeBadge()))
}

/** Вместо бейджа — индикатор со своими событиями. */
fun makeActiveBadgeCarrier(events: Set<ContainerEvent>, badgeEvents: Set<ContainerEvent>): Container {
    val badge = makeContainer(size = 20).copy(events = badgeEvents)
    return makeCarrierWith(events, makeTopIndicator(badge))
}

/** Бейдж прозрачный и без зазора: под ним виден носитель. */
fun makeGaplessCarrier(events: Set<ContainerEvent>?): Container {
    val badge = makeBadge().copy(appearance = Appearance.Plain())
    return makeCarrierWith(events, makeTopIndicator(badge).copy(gap = null))
}

/** С тенью; зелёное содержимое шире носителя и выступает за него вправо. */
fun makeShadowCarrier(): Container {
    val carrier = makeCarrier(events = null)
    return carrier.copy(
        appearance = makeAppearance(CARRIER_COLOR).copy(shadow = Elevation.Xl),
        children = listOf(makeWideChild()),
    )
}

/** С синим наложением и зелёной обводкой 4. */
fun makeStrokedCarrier(events: Set<ContainerEvent>): Container {
    val stroke = AppearanceStroke(width = BorderWidth.L, color = makeColor(CONTENT_COLOR))
    val overlay = AppearanceFill.Solid(value = makeColor(BADGE_COLOR))
    return makeCarrier(events).copy(
        appearance = makeAppearance(CARRIER_COLOR).copy(overlay = overlay, stroke = stroke),
    )
}

/** С отступом 16 вокруг зелёного содержимого. */
fun makePaddedCarrier(): Container {
    return makeCarrier(events = null).copy(
        padding = Padding.All(value = Spacing.L),
        children = listOf(makeWideChild()),
    )
}

/** Круглый; справа сверху — круглый синий бейдж 20, слева снизу — квадратный зелёный 40, у обоих зазор 4. */
fun makeRoundedCarrier(): Container {
    val smallBadge = makeBadge().copy(
        appearance = makeAppearance(BADGE_COLOR).copy(cornerRadius = CornerRadius.Full),
    )
    val largeBadge = Badge(layout = makeLayout(size = 40), appearance = makeAppearance(CONTENT_COLOR))
    return makeContainer(size = 100).copy(
        appearance = makeAppearance(CARRIER_COLOR).copy(cornerRadius = CornerRadius.Full),
        indicators = listOf(
            makeTopIndicator(smallBadge),
            makeTopIndicator(largeBadge).copy(anchor = ComponentIndicatorAnchor.BottomStart),
        ),
    )
}

/** Размер назначает родитель; зелёное содержимое занимает только часть высоты. */
fun makeFillCarrier(): Container {
    return makeCarrier(events = null).copy(
        layout = Layout(width = makeFill(), height = makeFill()),
        children = listOf(makeWideChild()),
    )
}

fun makeCard(events: Set<ContainerEvent>?, child: Component): Container {
    return makeEmptyCard(events).copy(children = listOf(child))
}

fun makeEmptyCard(events: Set<ContainerEvent>?): Container {
    return makeContainer(size = 200).copy(appearance = Appearance.Plain(), events = events)
}

fun makeBadge(): Badge {
    return Badge(layout = makeLayout(size = 20), appearance = makeAppearance(BADGE_COLOR))
}

fun makeTopIndicator(content: Component): ComponentIndicator {
    return ComponentIndicator(
        anchor = ComponentIndicatorAnchor.TopEnd,
        content = content,
        gap = Spacing.Xs,
    )
}

fun makeLayout(size: Int): Layout {
    return Layout(width = makeFixed(size), height = makeFixed(size))
}

fun makeAppearance(hex: String): Appearance.Plain {
    return Appearance.Plain(background = AppearanceFill.Solid(value = makeColor(hex)))
}

/** Непрозрачный: под волной и подсветкой не видно ничего. */
fun makeRipple(color: Color): ComponentRipple {
    return ComponentRipple(color = color, pressAlpha = 1f, hoverAlpha = 1f)
}

/** Поверхность носителя, где нет ни содержимого, ни бейджа. */
fun makeSurfacePoint(): IntOffset {
    return IntOffset(x = 70, y = 120)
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

private fun makeColor(hex: String): ColorRole {
    return ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
}

private fun makeCarrierWith(events: Set<ContainerEvent>?, indicator: ComponentIndicator): Container {
    return makeContainer(size = 100).copy(
        id = ComponentId(value = CARRIER_ID),
        testId = ComponentTestId(value = CARRIER_TAG),
        events = events,
        indicators = listOf(indicator),
    )
}

private fun makeWideChild(): Container {
    return makeContainer(size = 50).copy(
        layout = makeLayout(size = 50).copy(width = makeFixed(size = 180)),
        appearance = makeAppearance(CONTENT_COLOR),
    )
}

private fun makeContainer(size: Int): Container {
    return Container(
        layout = makeLayout(size),
        appearance = makeAppearance(CARRIER_COLOR),
        arrangement = ContainerArrangement.Overlay(
            horizontal = ContainerHorizontalAlignment.Start,
            vertical = ContainerVerticalAlignment.Top,
        ),
    )
}
