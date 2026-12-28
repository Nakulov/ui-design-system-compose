package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.spacing.Spacing

fun makeCarrierSize(): IntSize {
    return IntSize(width = 200, height = 100)
}

fun makeBadgeIndicator(cornerRadius: CornerRadius?, gap: Spacing?): ComponentIndicator {
    return ComponentIndicator(
        anchor = ComponentIndicatorAnchor.TopEnd,
        content = Badge(appearance = Appearance.Plain(cornerRadius = cornerRadius)),
        gap = gap,
    )
}
