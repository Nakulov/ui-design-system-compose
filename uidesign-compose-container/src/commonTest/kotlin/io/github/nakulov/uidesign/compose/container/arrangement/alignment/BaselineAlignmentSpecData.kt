package io.github.nakulov.uidesign.compose.container.arrangement.alignment

private const val TEXT_SIZE = 20
private const val TEXT_BASELINE = 15
private const val TITLE_SIZE = 40
private const val TITLE_BASELINE = 18

internal fun makeTitleAlignment(): BaselineAlignment {
    return BaselineAlignment(sizes = listOf(TEXT_SIZE, TITLE_SIZE), baselines = listOf(TEXT_BASELINE, TITLE_BASELINE))
}

// Ребёнок без текста стоит на линии нижним краем, поэтому его линия равна высоте.
internal fun makeImageAlignment(): BaselineAlignment {
    return BaselineAlignment(sizes = listOf(TEXT_SIZE, TITLE_SIZE), baselines = listOf(TEXT_BASELINE, TITLE_SIZE))
}

internal fun makeEmptyAlignment(): BaselineAlignment {
    return BaselineAlignment(sizes = emptyList(), baselines = emptyList())
}
