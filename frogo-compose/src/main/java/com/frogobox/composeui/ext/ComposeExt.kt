package com.frogobox.composeui.ext

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.frogobox.composeui.animation.FrogoAnimationComposeType
import com.frogobox.composeui.animation.frogoAnimationCompose
import com.frogobox.composeui.fireworks.FrogoFireworksStateCompose

/**
 * Extension modifier that applies a default attention animation (Rubberband)
 * to a Composable, mimicking the legacy [View.frogoStartAnimation].
 */
fun Modifier.frogoStartAnimationCompose(
    isRepeat: Boolean = false,
    trigger: Any? = null
): Modifier = this.frogoAnimationCompose(
    type = FrogoAnimationComposeType.Rubberband,
    trigger = trigger,
    durationMillis = 1500,
    repeat = isRepeat
)

/**
 * Extension modifier that registers a click listener and spawns a fireworks explosion
 * directly at the exact tap coordinates inside the [FrogoFireworksStateCompose].
 */
fun Modifier.frogoClickWithFireworksCompose(
    state: FrogoFireworksStateCompose,
    colors: List<Color> = listOf(Color.Red, Color.Yellow, Color.Green, Color.Blue, Color.Magenta, Color.Cyan),
    count: Int = 40,
    onClick: () -> Unit
): Modifier = composed {
    val currentOnClick by rememberUpdatedState(onClick)
    this
        .semantics { role = Role.Button }
        .pointerInput(state, colors, count) {
            detectTapGestures(
                onTap = { offset ->
                    state.explode(offset.x, offset.y, colors, count)
                    currentOnClick()
                }
            )
        }
}
