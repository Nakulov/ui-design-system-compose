package io.github.nakulov.uidesign.compose.container.arrangement.alignment

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class BaselineAlignmentSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "высота строки: ${case.arg1}" },
        case(
            arg1 = "подпись и заголовок",
            arg2 = makeTitleAlignment(),
            arg3 = 40,
        ),
        case(
            arg1 = "подпись под линией картинки",
            arg2 = makeImageAlignment(),
            arg3 = 45,
        ),
        case(
            arg1 = "детей нет",
            arg2 = makeEmptyAlignment(),
            arg3 = 0,
        ),
    ) { _, alignment, expected ->
        shouldReturnTest(expected) {
            alignment.getSize()
        }
    }

    withGivens(
        nameFn = { case -> "отступ подписи с линией 15: ${case.arg1}" },
        case(
            arg1 = "рядом заголовок с линией 18",
            arg2 = makeTitleAlignment(),
            arg3 = 3,
        ),
        case(
            arg1 = "рядом картинка высотой 40",
            arg2 = makeImageAlignment(),
            arg3 = 25,
        ),
    ) { _, alignment, expected ->
        shouldReturnTest(expected) {
            alignment.getOffset(baseline = 15)
        }
    }
})
