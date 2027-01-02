package io.github.nakulov.uidesign.compose.core.corners

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.foundation.corners.CornerRadius

public fun CornerRadius.toShape(): Shape {
    return RoundedCornerShape(value.dp)
}
