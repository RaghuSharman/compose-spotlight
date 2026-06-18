package io.github.raghusharman.composespotlight

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape

data class SpotlightStyle(
    val overlayColor: Color = Color.Black.copy(alpha = 0.78f),

    val targetPadding: Dp = 8.dp,

    val contentMaxWidth: Dp = 280.dp,
    val contentSpacing: Dp = 16.dp,
    val contentHorizontalPadding: Dp = 24.dp,
    val contentVerticalPadding: Dp = 24.dp,
    val cardMinHeight: Dp? = null,
    val cardContentSpacing: Dp = 20.dp,

    val cardEdgePadding: Dp = 24.dp,
    val cardVerticalOffset: Dp = 0.dp,
    val cardEstimatedHeight: Dp = 260.dp,

    val cardCornerRadius: Dp = 20.dp,
    val cardShape: Shape = RoundedCornerShape(cardCornerRadius),
    val cardBackgroundColor: Color = Color.White,

    val titleColor: Color = Color.Black,
    val descriptionColor: Color = Color.DarkGray,

    val buttonColor: Color = Color(0xFF2563EB),
    val buttonTextColor: Color = Color.White,

    val imageSize: Dp = 72.dp,
    val imageSpacing: Dp = 16.dp,

    val pulseEnabled: Boolean = true,
    val pulseColor: Color = Color.White,
    val pulseStrokeWidth: Dp = 3.dp,
    val pulseMaxExpansion: Dp = 18.dp,
    val pulseDurationMillis: Int = 1200,

    val skipText: String = "Skip",
    val nextText: String = "Next",
    val previousText: String = "Previous",
    val doneText: String = "Done",
    val showPreviousButton: Boolean = false,

    val showProgress: Boolean = true,
    val progressTextColor: Color = Color.Gray,


)