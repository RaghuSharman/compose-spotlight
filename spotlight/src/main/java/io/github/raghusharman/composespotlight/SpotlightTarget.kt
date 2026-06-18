package io.github.raghusharman.composespotlight

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class SpotlightTarget(
    val key: String,
    val title: String,
    val description: String,
    val order: Int,
    val bounds: Rect,
    val shape: SpotlightShape = SpotlightShape.RoundedRect(),
    val padding: Dp = 8.dp,
    val highlightWidth: Dp? = null,
    val highlightHeight: Dp? = null,
    val image: Painter? = null,
    val imagePosition: SpotlightImagePosition = SpotlightImagePosition.Top,
    val contentStyle: SpotlightContentStyle? = null,
    val contentPlacement: SpotlightContentPlacement = SpotlightContentPlacement.Auto
)