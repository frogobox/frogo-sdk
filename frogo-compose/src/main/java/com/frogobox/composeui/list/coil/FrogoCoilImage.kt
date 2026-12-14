package com.frogobox.composeui.list.coil

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun FrogoCoilImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholder: Painter? = null,
    error: Painter? = null,
    contentScale: ContentScale = ContentScale.Crop,
    crossfadeEnabled: Boolean = true,
    crossfadeDuration: Int = 300,
    shape: Shape = RectangleShape,
    onLoading: (() -> Unit)? = null,
    onSuccess: (() -> Unit)? = null,
    onError: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val request = androidx.compose.runtime.remember(context, imageUrl, crossfadeEnabled, crossfadeDuration) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(if (crossfadeEnabled) crossfadeDuration.coerceAtLeast(1) else 0)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        modifier = modifier.clip(shape),
        placeholder = placeholder,
        error = error,
        contentScale = contentScale,
        onLoading = onLoading?.let { cb -> { cb() } },
        onSuccess = onSuccess?.let { cb -> { cb() } },
        onError = onError?.let { cb -> { cb() } }
    )
}
