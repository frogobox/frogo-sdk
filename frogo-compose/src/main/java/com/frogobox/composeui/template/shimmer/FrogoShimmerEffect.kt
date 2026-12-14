package com.frogobox.composeui.template.shimmer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

fun Modifier.frogoShimmerEffect(
    showShimmer: Boolean = true,
    targetValue: Float = 1000f,
    colors: List<Color>? = null
): Modifier = composed {
    if (!showShimmer) return@composed this

    val defaultBaseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surfaceContainerHighest

    val shimmerColors = colors ?: listOf(
        defaultBaseColor.copy(alpha = 0.6f),
        highlightColor.copy(alpha = 0.3f),
        defaultBaseColor.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val translateAnimation by transition.animateFloat(
        initialValue = 0f,
        targetValue = targetValue,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslate"
    )

    this.drawWithCache {
        val bandWidth = (size.width * 0.6f).coerceAtLeast(1f)
        onDrawBehind {
            val offset = translateAnimation
            val brush = Brush.linearGradient(
                colors = shimmerColors,
                start = Offset(x = offset - bandWidth, y = offset - bandWidth),
                end = Offset(x = offset, y = offset)
            )
            drawRect(brush = brush)
        }
    }
}
