package io.github.raghusharman.composespotlight

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.spotlightTarget(
    state: SpotlightState,
    key: String,
    title: String,
    description: String,
    order: Int,
    shape: SpotlightShape = SpotlightShape.RoundedRect(),
    padding: Dp = 8.dp,
    highlightWidth: Dp? = null,
    highlightHeight: Dp? = null,
    image: Painter? = null,
    imagePosition: SpotlightImagePosition = SpotlightImagePosition.Top,
    contentStyle: SpotlightContentStyle? = null,
    contentPlacement: SpotlightContentPlacement = SpotlightContentPlacement.Auto
): Modifier {
    return this.onGloballyPositioned { coordinates ->
        val bounds: Rect = coordinates.boundsInRoot()

        state.registerTarget(
            SpotlightTarget(
                key = key,
                title = title,
                description = description,
                order = order,
                bounds = bounds,
                shape = shape,
                padding = padding,
                highlightWidth = highlightWidth,
                highlightHeight = highlightHeight,
                image = image,
                imagePosition = imagePosition,
                contentStyle = contentStyle,
                contentPlacement = contentPlacement
            )
        )
    }
}


// MARK : USAGE

/**
 * val spotlightState = rememberSpotlightState()
 *
 * IconButton(
 *     onClick = {},
 *     modifier = Modifier.spotlightTarget(
 *         state = spotlightState,
 *         key = "search",
 *         title = "Search",
 *         description = "Search anything from here.",
 *         order = 1,
 *         shape = SpotlightShape.Circle,
 *         highlightWidth = 2.dp,
 *         highlightHeight = 2.dp
 *     )
 * ) {
 *     // icon
 * }
 */