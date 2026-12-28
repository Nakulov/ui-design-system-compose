package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk

class RoleColorSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val alias = mockk<ColorRole> {
        every { name } returns COLOR_ROLE_NAME
        every { value } returns makeThemedColor()
    }
    val greenTheme = spyk(SampleTheme()) {
        every { colors } returns mapOf(COLOR_ROLE_NAME to makeGreenColor(), CUSTOM_ROLE_NAME to makeGreenColor())
    }

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "светлая тема — light алиаса",
            arg2 = SampleTheme(isDark = false),
            arg3 = Color.Red,
        ),
        case(
            arg1 = "тёмная тема — dark алиаса",
            arg2 = SampleTheme(isDark = true),
            arg3 = Color.Blue,
        ),
        case(
            arg1 = "тема меняет алиас по имени",
            arg2 = greenTheme,
            arg3 = Color.Green,
        ),
    ) { name, theme, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            theme.getColor(alias)
        }
    }

    shouldReturnTest(expected = Color.Red, options = TestOptions(name = "цвет custom тема не меняет")) {
        greenTheme.getColor(ColorRole.Custom(value = makeThemedColor()))
    }
})
