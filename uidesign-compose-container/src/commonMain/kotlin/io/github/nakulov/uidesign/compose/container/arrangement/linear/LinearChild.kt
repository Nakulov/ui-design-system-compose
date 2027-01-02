package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.core.layout.isFill
import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension

internal class LinearChild(
    private val child: ContainerChild,
    private val orientation: Orientation,
) {

    val isMainFill: Boolean
        get() = main.isFill()

    val isCrossFill: Boolean
        get() = cross.isFill()

    // Размер вдоль оси известен без измерения, поэтому ребёнок может дождаться точного размера строки поперёк.
    val isWaitingForCross: Boolean
        get() = isCrossFill && (isMainFill || knownMain != null)

    val mainBounds: IntRange
        get() = main.toPxBounds(child.density)

    val reservedMain: Int
        get() = knownMain ?: mainBounds.first

    val minCross: Int
        get() = if (isHorizontal) child.minHeight else child.minWidth

    val mainSize: Int
        get() = if (isHorizontal) child.width else child.height

    val crossSize: Int
        get() = if (isHorizontal) child.height else child.width

    val baseline: Int
        get() = child.baseline

    var maxMain: Int = Constraints.Infinity

    private val isHorizontal: Boolean
        get() = orientation == Orientation.Horizontal

    private val layout: Layout
        get() = child.layout

    private val main: LayoutDimension
        get() = if (isHorizontal) layout.width else layout.height

    private val cross: LayoutDimension
        get() = if (isHorizontal) layout.height else layout.width

    private var knownMain: Int? = main.toFixedPx(child.density)

    fun getContentWidth(): Int {
        return child.getContentWidth()
    }

    fun reserveMain(size: Int) {
        knownMain = size
        maxMain = size
    }

    fun measure(maxCross: Int) {
        if (isHorizontal) {
            child.measure(maxWidth = maxMain, maxHeight = maxCross)
        } else {
            child.measure(maxWidth = maxCross, maxHeight = maxMain)
        }
    }

    fun createOffset(mainOffset: Int, crossOffset: Int): IntOffset {
        return if (isHorizontal) IntOffset(mainOffset, crossOffset) else IntOffset(crossOffset, mainOffset)
    }
}
