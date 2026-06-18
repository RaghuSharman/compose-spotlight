package io.github.raghusharman.composespotlight

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.defaultMinSize

@Composable
fun SpotlightHost(
    state: SpotlightState,
    modifier: Modifier = Modifier,
    style: SpotlightStyle = SpotlightStyle(),
    contentStyle: SpotlightContentStyle = SpotlightContentStyle.Card,
    enableOverlayClick: Boolean = true,
    onCompleted: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        content()

        val target = state.currentTarget

        if (state.isVisible && target != null) {
            SpotlightOverlay(
                target = target,
                state = state,
                style = style,
                contentStyle = contentStyle,
                enableOverlayClick = enableOverlayClick,
                onCompleted = onCompleted
            )
        }
    }
}

@Composable
private fun SpotlightOverlay(
    target: SpotlightTarget,
    state: SpotlightState,
    style: SpotlightStyle,
    contentStyle: SpotlightContentStyle,
    enableOverlayClick: Boolean,
    onCompleted: () -> Unit
) {
    val density = LocalDensity.current

    val moveNext: () -> Unit = {
        val wasLastTarget = state.isLastTarget()

        state.next()

        if (wasLastTarget) {
            onCompleted()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "spotlight_pulse")

    val pulseProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = style.pulseDurationMillis,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "spotlight_pulse_progress"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (enableOverlayClick) {
                    Modifier.clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = moveNext
                    )
                } else {
                    Modifier
                }
            )
    ) {
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val screenWidthPx = with(density) { maxWidth.toPx() }

        val targetBounds = target.resolvedBounds(
            highlightWidthPx = target.highlightWidth?.let { with(density) { it.toPx() } },
            highlightHeightPx = target.highlightHeight?.let { with(density) { it.toPx() } },
            paddingPx = with(density) { target.padding.toPx() }
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.99f
                }
        ) {
            drawRect(
                color = style.overlayColor,
                size = size
            )

            when (val shape = target.shape) {
                SpotlightShape.Circle -> {
                    val radius = maxOf(
                        targetBounds.width,
                        targetBounds.height
                    ) / 2f

                    drawCircle(
                        color = Color.Transparent,
                        radius = radius,
                        center = targetBounds.center,
                        blendMode = BlendMode.Clear,
                        style = Fill
                    )

                    if (style.pulseEnabled) {
                        val expansion = style.pulseMaxExpansion.toPx() * pulseProgress.value
                        val alpha = 1f - pulseProgress.value

                        drawCircle(
                            color = style.pulseColor.copy(alpha = alpha * 0.75f),
                            radius = radius + expansion,
                            center = targetBounds.center,
                            style = Stroke(width = style.pulseStrokeWidth.toPx())
                        )
                    }
                }

                is SpotlightShape.RoundedRect -> {
                    val cornerRadius = shape.cornerRadius.toPx()

                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(targetBounds.left, targetBounds.top),
                        size = Size(targetBounds.width, targetBounds.height),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                        blendMode = BlendMode.Clear,
                        style = Fill
                    )

                    if (style.pulseEnabled) {
                        val expansion = style.pulseMaxExpansion.toPx() * pulseProgress.value
                        val alpha = 1f - pulseProgress.value
                        val expandedBounds = targetBounds.inflate(expansion)

                        drawRoundRect(
                            color = style.pulseColor.copy(alpha = alpha * 0.75f),
                            topLeft = Offset(expandedBounds.left, expandedBounds.top),
                            size = Size(expandedBounds.width, expandedBounds.height),
                            cornerRadius = CornerRadius(
                                cornerRadius + expansion,
                                cornerRadius + expansion
                            ),
                            style = Stroke(width = style.pulseStrokeWidth.toPx())
                        )
                    }
                }
            }
        }

        when (val selectedContentStyle = target.contentStyle ?: contentStyle) {
            SpotlightContentStyle.Card -> {

                val cardEstimatedHeightPx = with(density) {
                    style.cardEstimatedHeight.toPx()
                }

                val cardVerticalOffsetPx = with(density) {
                    style.cardVerticalOffset.toPx()
                }

                val spacingPx = with(density) {
                    style.contentSpacing.toPx()
                }

                val contentY = when (target.contentPlacement) {
                    SpotlightContentPlacement.Auto -> {
                        val contentShouldShowBelow = targetBounds.center.y < screenHeightPx / 2f

                        if (contentShouldShowBelow) {
                            targetBounds.bottom + spacingPx + cardVerticalOffsetPx
                        } else {
                            targetBounds.top - spacingPx - cardEstimatedHeightPx + cardVerticalOffsetPx
                        }
                    }

                    SpotlightContentPlacement.Top -> {
                        targetBounds.top - spacingPx - cardEstimatedHeightPx + cardVerticalOffsetPx
                    }

                    SpotlightContentPlacement.Bottom -> {
                        targetBounds.bottom + spacingPx + cardVerticalOffsetPx
                    }

                    SpotlightContentPlacement.Center -> {
                        screenHeightPx / 2f - cardEstimatedHeightPx / 2f + cardVerticalOffsetPx
                    }
                }

                val contentX = targetBounds.center.x - with(density) {
                    style.contentMaxWidth.toPx() / 2f
                }

                val minX = with(density) { style.cardEdgePadding.toPx() }
                val maxX = screenWidthPx -
                        with(density) { style.contentMaxWidth.toPx() } -
                        with(density) { style.cardEdgePadding.toPx() }

                val minY = with(density) { style.cardEdgePadding.toPx() }
                val maxY = screenHeightPx -
                        cardEstimatedHeightPx -
                        with(density) { style.cardEdgePadding.toPx() }

                SpotlightContentCard(
                    target = target,
                    state = state,
                    style = style,
                    onNext = moveNext,
                    onCompleted = onCompleted,
                    modifier = Modifier.offset {
                        IntOffset(
                            x = contentX
                                .safeCoerceIn(
                                    minimumValue = minX,
                                    maximumValue = maxX
                                )
                                .roundToInt(),
                            y = contentY
                                .safeCoerceIn(
                                    minimumValue = minY,
                                    maximumValue = maxY
                                )
                                .roundToInt()
                        )
                    }
                )
            }

            is SpotlightContentStyle.Expanded -> {
                SpotlightExpandedContent(
                    target = target,
                    state = state,
                    style = style,
                    contentStyle = selectedContentStyle,
                    onNext = moveNext,
                    onCompleted = onCompleted
                )

                SpotlightPulseLayer(
                    target = target,
                    targetBounds = targetBounds,
                    style = style,
                    pulseProgress = pulseProgress.value
                )
            }
        }
    }
}

@Composable
private fun SpotlightExpandedContent(
    target: SpotlightTarget,
    state: SpotlightState,
    style: SpotlightStyle,
    contentStyle: SpotlightContentStyle.Expanded,
    onNext: () -> Unit,
    onCompleted: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(contentStyle.alignment)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(contentStyle.widthFraction)
                .height(contentStyle.height)
                .background(
                    color = contentStyle.backgroundColor,
                    shape = contentStyle.shape
                )
                .padding(
                    start = contentStyle.contentHorizontalPadding,
                    end = contentStyle.contentHorizontalPadding,
                    top = contentStyle.contentTopPadding,
                    bottom = contentStyle.contentBottomPadding
                )
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = contentStyle.contentMaxWidth)
                    .align(contentStyle.contentAlignment),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (style.showProgress) {
                    SpotlightProgressText(
                        state = state,
                        style = style,
                        progressTextColor = contentStyle.skipTextColor
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                when (target.imagePosition) {
                    SpotlightImagePosition.Top -> {
                        SpotlightImage(
                            target = target,
                            style = style,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        if (target.image != null) {
                            Spacer(modifier = Modifier.height(style.imageSpacing))
                        }

                        SpotlightTextContent(
                            target = target,
                            style = style,
                            titleColor = contentStyle.titleColor,
                            descriptionColor = contentStyle.descriptionColor
                        )
                    }

                    SpotlightImagePosition.Bottom -> {
                        SpotlightTextContent(
                            target = target,
                            style = style,
                            titleColor = contentStyle.titleColor,
                            descriptionColor = contentStyle.descriptionColor
                        )

                        if (target.image != null) {
                            Spacer(modifier = Modifier.height(style.imageSpacing))

                            SpotlightImage(
                                target = target,
                                style = style,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }

                    SpotlightImagePosition.Start -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SpotlightImage(target = target, style = style)

                            if (target.image != null) {
                                Spacer(modifier = Modifier.width(style.imageSpacing))
                            }

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                SpotlightTextContent(
                                    target = target,
                                    style = style,
                                    titleColor = contentStyle.titleColor,
                                    descriptionColor = contentStyle.descriptionColor
                                )
                            }
                        }
                    }

                    SpotlightImagePosition.End -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                SpotlightTextContent(
                                    target = target,
                                    style = style,
                                    titleColor = contentStyle.titleColor,
                                    descriptionColor = contentStyle.descriptionColor
                                )
                            }

                            if (target.image != null) {
                                Spacer(modifier = Modifier.width(style.imageSpacing))
                            }

                            SpotlightImage(target = target, style = style)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            state.skip()
                            onCompleted()
                        }
                    ) {
                        Text(
                            text = style.skipText,
                            color = contentStyle.skipTextColor
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    if (style.showPreviousButton && state.currentIndex > 0) {
                        TextButton(
                            onClick = {
                                state.previous()
                            }
                        ) {
                            Text(
                                text = style.previousText,
                                color = contentStyle.skipTextColor
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = contentStyle.buttonColor,
                            contentColor = contentStyle.buttonTextColor
                        )
                    ) {
                        Text(
                            text = if (state.isLastTarget()) style.doneText else style.nextText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightContentCard(
    target: SpotlightTarget,
    state: SpotlightState,
    style: SpotlightStyle,
    onNext: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .widthIn(max = style.contentMaxWidth)
            .then(
                if (style.cardMinHeight != null) {
                    Modifier.defaultMinSize(minHeight = style.cardMinHeight)
                } else {
                    Modifier
                }
            )
            .background(
                color = style.cardBackgroundColor,
                shape = style.cardShape
            )
            .padding(
                horizontal = style.contentHorizontalPadding,
                vertical = style.contentVerticalPadding
            )
    ) {
        if (style.showProgress) {
            Row(
                modifier = Modifier.widthIn(max = style.contentMaxWidth),
                horizontalArrangement = Arrangement.End
            ) {
                SpotlightProgressText(
                    state = state,
                    style = style
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
        when (target.imagePosition) {
            SpotlightImagePosition.Top -> {
                SpotlightImage(
                    target = target,
                    style = style,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                if (target.image != null) {
                    Spacer(modifier = Modifier.height(style.imageSpacing))
                }

                SpotlightTextContent(target = target, style = style)
            }

            SpotlightImagePosition.Bottom -> {
                SpotlightTextContent(target = target, style = style)

                if (target.image != null) {
                    Spacer(modifier = Modifier.height(style.cardContentSpacing))

                    SpotlightImage(
                        target = target,
                        style = style,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            SpotlightImagePosition.Start -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpotlightImage(target = target, style = style)

                    if (target.image != null) {
                        Spacer(modifier = Modifier.width(style.imageSpacing))
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        SpotlightTextContent(target = target, style = style)
                    }
                }
            }

            SpotlightImagePosition.End -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        SpotlightTextContent(target = target, style = style)
                    }

                    if (target.image != null) {
                        Spacer(modifier = Modifier.width(style.imageSpacing))
                    }

                    SpotlightImage(target = target, style = style)
                }
            }
        }

        Spacer(modifier = Modifier.height(style.cardContentSpacing))

        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    state.skip()
                    onCompleted()
                }
            ) {
                Text(text = style.skipText)
            }

            Spacer(modifier = Modifier.weight(1f))

            if (style.showPreviousButton && state.currentIndex > 0) {
                TextButton(
                    onClick = {
                        state.previous()
                    }
                ) {
                    Text(text = style.previousText)
                }

                Spacer(modifier = Modifier.width(8.dp))
            }

            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = style.buttonColor,
                    contentColor = style.buttonTextColor
                )
            ) {
                Text(
                    text = if (state.isLastTarget()) style.doneText else style.nextText
                )
            }
        }
    }
}

@Composable
private fun SpotlightTextContent(
    target: SpotlightTarget,
    style: SpotlightStyle,
    titleColor: Color = style.titleColor,
    descriptionColor: Color = style.descriptionColor
) {
    Text(
        text = target.title,
        color = titleColor,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = target.description,
        color = descriptionColor
    )
}

@Composable
private fun SpotlightProgressText(
    state: SpotlightState,
    style: SpotlightStyle,
    progressTextColor: Color = style.progressTextColor
) {
    if (!style.showProgress) return

    Text(
        text = "${state.currentIndex + 1} / ${state.targets.size}",
        color = progressTextColor,
        fontSize = 12.sp
    )
}

@Composable
private fun SpotlightImage(
    target: SpotlightTarget,
    style: SpotlightStyle,
    modifier: Modifier = Modifier
) {
    val image = target.image ?: return

    Image(
        painter = image,
        contentDescription = null,
        modifier = modifier.size(style.imageSize)
    )
}

@Composable
private fun SpotlightPulseLayer(
    target: SpotlightTarget,
    targetBounds: Rect,
    style: SpotlightStyle,
    pulseProgress: Float
) {
    if (!style.pulseEnabled) return

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        when (val shape = target.shape) {
            SpotlightShape.Circle -> {
                val radius = maxOf(
                    targetBounds.width,
                    targetBounds.height
                ) / 2f

                val expansion = style.pulseMaxExpansion.toPx() * pulseProgress
                val alpha = 1f - pulseProgress

                drawCircle(
                    color = style.pulseColor.copy(alpha = alpha * 0.95f),
                    radius = radius + expansion,
                    center = targetBounds.center,
                    style = Stroke(width = style.pulseStrokeWidth.toPx())
                )
            }

            is SpotlightShape.RoundedRect -> {
                val cornerRadius = shape.cornerRadius.toPx()

                val expansion = style.pulseMaxExpansion.toPx() * pulseProgress
                val alpha = 1f - pulseProgress
                val expandedBounds = targetBounds.inflate(expansion)

                drawRoundRect(
                    color = style.pulseColor.copy(alpha = alpha * 0.95f),
                    topLeft = Offset(expandedBounds.left, expandedBounds.top),
                    size = Size(expandedBounds.width, expandedBounds.height),
                    cornerRadius = CornerRadius(
                        cornerRadius + expansion,
                        cornerRadius + expansion
                    ),
                    style = Stroke(width = style.pulseStrokeWidth.toPx())
                )
            }
        }
    }
}

private fun Rect.inflate(padding: Float): Rect {
    return Rect(
        left = left - padding,
        top = top - padding,
        right = right + padding,
        bottom = bottom + padding
    )
}

private fun Float.safeCoerceIn(
    minimumValue: Float,
    maximumValue: Float
): Float {
    return if (maximumValue < minimumValue) {
        minimumValue
    } else {
        coerceIn(minimumValue, maximumValue)
    }
}

private fun SpotlightTarget.resolvedBounds(
    highlightWidthPx: Float?,
    highlightHeightPx: Float?,
    paddingPx: Float
): Rect {
    val originalBounds = bounds

    val resolvedWidth = highlightWidthPx ?: originalBounds.width
    val resolvedHeight = highlightHeightPx ?: originalBounds.height

    val center = originalBounds.center

    val resizedBounds = Rect(
        left = center.x - resolvedWidth / 2f,
        top = center.y - resolvedHeight / 2f,
        right = center.x + resolvedWidth / 2f,
        bottom = center.y + resolvedHeight / 2f
    )

    return resizedBounds.inflate(paddingPx)
}