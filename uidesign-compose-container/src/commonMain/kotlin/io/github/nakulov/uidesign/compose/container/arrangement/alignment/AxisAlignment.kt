package io.github.nakulov.uidesign.compose.container.arrangement.alignment

internal enum class AxisAlignment {
    Start,
    Center,
    End,
    ;

    fun getOffset(space: Int, size: Int): Int {
        return when (this) {
            Start -> 0
            Center -> (space - size) / 2
            End -> space - size
        }
    }
}
