package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.unit.Constraints

internal interface ContainerMeasurer {

    // Размер контейнера зависит от размеров детей, поэтому дети измеряются здесь же. Для тех же детей второй раз не
    // вызывается: измерить ребёнка дважды Compose не даёт.
    fun createPlacement(children: List<ContainerChild>, constraints: Constraints): ContainerPlacement
}
