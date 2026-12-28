package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyRole
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk

@OptIn(ExperimentalTestApi::class)
class RoleTextStyleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val alias = mockk<TypographyRole> {
        every { name } returns TEXT_ROLE_NAME
        every { value } returns makeRoleStyle()
    }
    val largeTheme = spyk(SampleTheme()) {
        every { typographies } returns mapOf(TEXT_ROLE_NAME to makeRoleStyle().copy(fontSize = 20f))
    }

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "стиль алиаса",
            arg2 = SampleTheme(),
            arg3 = makeRoleTextStyle(),
        ),
        case(
            arg1 = "тема меняет стиль по имени",
            arg2 = largeTheme,
            arg3 = makeRoleTextStyle().copy(fontSize = 20.sp),
        ),
    ) { name, theme, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val styles = mutableListOf<TextStyle>()
            getUiResult({ styles += theme.getTextStyle(alias) }) { styles.first() }
        }
    }
})
