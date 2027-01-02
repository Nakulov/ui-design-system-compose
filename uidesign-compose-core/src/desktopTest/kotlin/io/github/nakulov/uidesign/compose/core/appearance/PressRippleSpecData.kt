package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

const val BLUE_UNDER_RIPPLE = 0xFF00007F

private const val RIPPLE_SCENE_SIZE = 100

fun makeCenterPress(): PressInteraction.Press {
    return PressInteraction.Press(Offset(x = 50f, y = 50f))
}

// Синий круг с полупрозрачной чёрной волной; красные квадраты — содержимое в срезанном углу и внутри круга.
fun makeRoundRippleScene(interactionSource: InteractionSource): ImageComposeScene {
    return ImageComposeScene(width = RIPPLE_SCENE_SIZE, height = RIPPLE_SCENE_SIZE) {
        val circleModifier = Modifier.fillMaxSize()
            .background(Color.Blue, CircleShape)
            .indication(interactionSource, PressRipple(color = Color(color = 0x80000000), shape = CircleShape))
        val cornerModifier = Modifier.size(10.dp)
            .background(Color.Red)
        val innerModifier = Modifier.offset(x = 20.dp, y = 50.dp)
            .size(10.dp)
            .background(Color.Red)
        Box(circleModifier) {
            Box(cornerModifier)
            Box(innerModifier)
        }
    }
}
