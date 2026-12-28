package io.github.nakulov.uidesign.compose.core.layout

/**
 * Границы размера по одной оси в пикселях. Равные границы — размер задан точно.
 */
public data class AxisBounds(
    val min: Int,
    val max: Int,
) {

    val isExact: Boolean
        get() = min == max
}
