package com.archivestream.tv.ui.theme

import androidx.compose.ui.unit.dp

object TvSpacing {
    /** Fator global de escala da UI. 1.0 = original. */
    const val UiScale = 0.85f

    // Compensa a escala global para manter a margem real de overscan.
    val OverscanHorizontal = (48f / UiScale).dp
    val OverscanVertical = (27f / UiScale).dp

    val SectionGap = 24.dp
    val RailHeadingBottom = 12.dp
    val CardGap = 16.dp
    val InnerPadding = 16.dp
    val CompactPadding = 8.dp
    val PanelPadding = 20.dp
    val RowPaddingH = 16.dp
    val RowPaddingV = 12.dp

    val IconCompact = 16.dp
    val IconStandard = 18.dp
    val IconPlayer = 20.dp

    val CardWidth = 212.dp
    val CardHeight = 148.dp
    val FocusBorderWidth = 3.dp
}
