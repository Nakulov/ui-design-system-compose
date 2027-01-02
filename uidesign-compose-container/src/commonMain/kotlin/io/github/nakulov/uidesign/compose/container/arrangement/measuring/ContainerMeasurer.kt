package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize

internal interface ContainerMeasurer {

    // Размер контейнера зависит от размеров детей, поэтому здесь же дети измеряются и получают offset. Для тех же детей
    // второй раз не вызывается: измерить ребёнка дважды Compose не даёт.
    fun produceSize(children: List<ContainerChild>, constraints: Constraints): IntSize
}
