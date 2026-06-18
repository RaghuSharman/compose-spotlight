package io.github.raghusharman.composespotlight



import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

sealed class SpotlightShape {

    data object Circle : SpotlightShape()

    data class RoundedRect(
        val cornerRadius: Dp = 16.dp
    ) : SpotlightShape()
}