package com.frogobox.composeui.loadingindicator

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A native Jetpack Compose Selector that runs the specified indicator style.
 *
 * @param modifier The modifier to apply.
 * @param indicatorName The name of the indicator style (e.g. "BallPulseIndicator", "BallClipRotateIndicator", "BallScaleIndicator", "LineScaleIndicator", "PacmanIndicator").
 * @param color The drawing color of the indicator shapes, defaulting to [MaterialTheme.colorScheme.primary].
 * @param size The layout bounding box size.
 */
@Composable
fun FrogoLoadingIndicatorCompose(
    modifier: Modifier = Modifier,
    indicatorName: String = "BallPulseIndicator",
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 48.dp
) {
    Box(modifier = modifier.size(size).progressSemantics()) {
        val childModifier = Modifier.fillMaxSize()
        when (indicatorName) {
            "BallPulseIndicator", "BallPulse" -> BallPulseIndicatorCompose(color, childModifier)
            "BallClipRotateIndicator", "BallClipRotate" -> BallClipRotateIndicatorCompose(color, childModifier)
            "BallScaleIndicator", "BallScale" -> BallScaleIndicatorCompose(color, childModifier)
            "LineScaleIndicator", "LineScale" -> LineScaleIndicatorCompose(color, childModifier)
            "PacmanIndicator", "Pacman" -> PacmanIndicatorCompose(color, childModifier)
            else -> BallPulseIndicatorCompose(color, childModifier) // Default fallback
        }
    }
}

@Composable
fun BallPulseIndicatorCompose(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "BallPulse")
    
    val scale1 by transition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(120)
        ), label = "s1"
    )
    val scale2 by transition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(240)
        ), label = "s2"
    )
    val scale3 by transition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ), label = "s3"
    )

    Canvas(modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).then(modifier)) {
        val spacing = 4.dp.toPx()
        val radius = ((size.minDimension - spacing * 2) / 6f).coerceAtLeast(1f)
        val totalWidth = radius * 6f + spacing * 2f
        val startX = (size.width - totalWidth) / 2f
        val centerY = size.height / 2f

        // Left circle
        drawCircle(
            color = color,
            radius = radius * scale1,
            center = Offset(startX + radius, centerY)
        )
        // Middle circle
        drawCircle(
            color = color,
            radius = radius * scale2,
            center = Offset(startX + radius * 3f + spacing, centerY)
        )
        // Right circle
        drawCircle(
            color = color,
            radius = radius * scale3,
            center = Offset(startX + radius * 5f + spacing * 2f, centerY)
        )
    }
}

@Composable
fun BallClipRotateIndicatorCompose(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "BallClipRotate")
    
    val rotation by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "rot"
    )
    
    val scaleVal by transition.animateFloat(
        initialValue = 1f, targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )

    Canvas(modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).then(modifier)) {
        val strokeWidth = 3.dp.toPx()
        val inset = strokeWidth / 2f
        val arcSize = (size.minDimension - strokeWidth).coerceAtLeast(1f)

        rotate(degrees = rotation) {
            scale(scale = scaleVal) {
                drawArc(
                    color = color,
                    startAngle = -45f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = strokeWidth)
                )
            }
        }
    }
}

@Composable
fun BallScaleIndicatorCompose(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "BallScale")
    
    val scale by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ), label = "scale"
    )
    
    val alpha by transition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ), label = "alpha"
    )

    Canvas(modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).then(modifier)) {
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = (size.minDimension / 2) * scale,
            center = center
        )
    }
}

@Composable
fun LineScaleIndicatorCompose(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "LineScale")
    
    val scaleYList = List(5) { i ->
        transition.animateFloat(
            initialValue = 1f, targetValue = 0.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(100 * (i + 1))
            ), label = "s$i"
        )
    }

    Canvas(modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).then(modifier)) {
        val width = size.width
        val height = size.height
        val lineSpacing = 3.dp.toPx()
        val lineWidth = (width - (lineSpacing * 4)) / 5

        for (i in 0 until 5) {
            val scaleY = scaleYList[i].value
            val currentLineHeight = height * scaleY
            val x = i * (lineWidth + lineSpacing)
            val y = (height - currentLineHeight) / 2

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(lineWidth, currentLineHeight),
                cornerRadius = CornerRadius(lineWidth / 2, lineWidth / 2)
            )
        }
    }
}

@Composable
fun PacmanIndicatorCompose(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "Pacman")
    
    val mouthAngle by transition.animateFloat(
        initialValue = 0f, targetValue = 45f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "mouth"
    )

    val dotOffset by transition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "dot"
    )

    Canvas(modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).then(modifier)) {
        val radius = size.minDimension / 2f
        val centerY = size.height / 2f
        val pacmanSize = radius * 1.5f
        val topY = (size.height - pacmanSize) / 2f

        // Draw Pacman vertically centered
        drawArc(
            color = color,
            startAngle = mouthAngle,
            sweepAngle = 360f - 2 * mouthAngle,
            useCenter = true,
            topLeft = Offset(0f, topY),
            size = Size(pacmanSize, pacmanSize)
        )

        // Draw dot moving towards Pacman's mouth
        val dotRadius = 4.dp.toPx()
        val startX = size.width
        val endX = radius * 0.75f
        val currentX = endX + (startX - endX) * dotOffset

        drawCircle(
            color = color.copy(alpha = dotOffset),
            radius = dotRadius,
            center = Offset(currentX, centerY)
        )
    }
}
