package io.github.raghusharman.composespotlight

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

sealed class SpotlightContentStyle {

    data object Card : SpotlightContentStyle()

    data class Expanded(
        val height: Dp = 420.dp,
        val widthFraction: Float = 1f,
        val shape: Shape = RoundedCornerShape(
            bottomStart = 260.dp,
            bottomEnd = 260.dp
        ),
        val backgroundColor: Color = Color(0xFFFFE7B8).copy(alpha = 0.78f),
        val alignment: Alignment = Alignment.TopCenter,
        val contentAlignment: Alignment = Alignment.Center,

        val contentMaxWidth: Dp = 300.dp,
        val contentTopPadding: Dp = 72.dp,
        val contentBottomPadding: Dp = 56.dp,
        val contentHorizontalPadding: Dp = 24.dp,

        val titleColor: Color = Color.White,
        val descriptionColor: Color = Color.White,
        val buttonColor: Color = Color.White,
        val buttonTextColor: Color = Color(0xFFFF7A9A),
        val skipTextColor: Color = Color(0xFF6D51A8)
    ) : SpotlightContentStyle()
}