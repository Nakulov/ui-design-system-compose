package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.geometry.Offset
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.compose.core.BADGE_COLOR
import io.github.nakulov.uidesign.compose.core.makeAppearance
import io.github.nakulov.uidesign.compose.core.makeBadge
import io.github.nakulov.uidesign.compose.core.makeCarrier
import io.github.nakulov.uidesign.compose.core.makeEmptyCard
import io.github.nakulov.uidesign.compose.core.makeLayout
import io.github.nakulov.uidesign.compose.core.makeTopIndicator
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.foundation.elevation.Elevation

/** Два соседа друг над другом: снизу — нажимаемая карточка 200, сверху — [upper]. */
fun makeSiblings(lowerEvents: Set<ContainerEvent>, upper: Component): Container {
    return makeEmptyCard(events = null).copy(children = listOf(makeEmptyCard(lowerEvents), upper))
}

/** Носитель 30: меньше области касания 48, которую Compose даёт маленьким компонентам. */
fun makeSmallCarrier(events: Set<ContainerEvent>): Container {
    return makeCarrier(events).copy(layout = makeLayout(size = 30))
}

/** Бейдж 40 вместо 20: зазор отодвигается от угла. */
fun makeGrownBadgeCarrier(events: Set<ContainerEvent>): Container {
    val badge = Badge(layout = makeLayout(size = 40), appearance = makeAppearance(BADGE_COLOR))
    return makeCarrier(events).copy(indicators = listOf(makeTopIndicator(badge)))
}

/** Тень — только у бейджа. */
fun makeShadowBadgeCarrier(): Container {
    val badge = makeBadge().copy(appearance = makeAppearance(BADGE_COLOR).copy(shadow = Elevation.Xl))
    return makeCarrier(events = null).copy(indicators = listOf(makeTopIndicator(badge)))
}

/** Справа сверху — бейдж с зазором, слева снизу — прозрачный бейдж без зазора: под ним виден носитель. */
fun makePartialGapCarrier(): Container {
    val plainBadge = makeBadge().copy(appearance = Appearance.Plain())
    val gaplessIndicator = makeTopIndicator(plainBadge).copy(
        anchor = ComponentIndicatorAnchor.BottomStart,
        gap = null,
    )
    return makeCarrier(events = null).copy(indicators = listOf(makeTopIndicator(makeBadge()), gaplessIndicator))
}

/** Зазор бейджа у носителя 30. */
fun makeSmallCarrierGapPoint(): Offset {
    return Offset(x = 58f, y = 48f)
}

/** Зазор круглого бейджа: угол прямоугольника бейджа вне его круга. */
fun makeRoundedGapPoint(): Offset {
    return Offset(x = 117f, y = 63f)
}

/** Рядом с бейджем: за зазором и за границей носителя. */
fun makeNearBadgePoint(): Offset {
    return Offset(x = 158f, y = 34f)
}

/** Носитель, пока бейдж 20; зазор, когда бейдж 40. */
fun makeGrownBadgeGapPoint(): Offset {
    return Offset(x = 118f, y = 45f)
}
