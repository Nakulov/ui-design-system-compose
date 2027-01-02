package io.github.nakulov.uidesign.compose.container.position

internal sealed interface AxisPin {

    fun getOffset(area: IntRange, size: Int): Int

    data class Start(
        val offset: Int,
    ) : AxisPin {

        override fun getOffset(area: IntRange, size: Int): Int {
            return area.first + offset
        }
    }

    data class Center(
        val offset: Int,
    ) : AxisPin {

        override fun getOffset(area: IntRange, size: Int): Int {
            return area.first + (area.last - area.first - size) / 2 + offset
        }
    }

    data class End(
        val offset: Int,
    ) : AxisPin {

        override fun getOffset(area: IntRange, size: Int): Int {
            return area.last - size - offset
        }
    }

    data class Stretch(
        val start: Int,
        val end: Int,
    ) : AxisPin {

        override fun getOffset(area: IntRange, size: Int): Int {
            return area.first + start
        }

        fun getSize(area: IntRange): Int {
            return (area.last - area.first - start - end).coerceAtLeast(minimumValue = 0)
        }
    }
}
