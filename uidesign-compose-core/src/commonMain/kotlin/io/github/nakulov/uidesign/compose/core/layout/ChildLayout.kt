package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.core.layout.Layout

// layout ребёнка для раскладки родителя: по нему родитель узнаёт детей с fill.
internal data class ChildLayout(
    val layout: Layout,
) : ParentDataModifier {

    override fun Density.modifyParentData(parentData: Any?): Any = this@ChildLayout
}
