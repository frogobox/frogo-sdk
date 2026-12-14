package com.frogobox.composeui.list.glide

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp

@Composable
fun FrogoGlideListItem(
    imageUrl: String,
    headlineText: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    overlineText: String? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    placeholder: Painter? = null,
    error: Painter? = null,
    onClick: (() -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.colors()
) {
    val leadingImage: @Composable () -> Unit = {
        FrogoGlideImage(
            imageUrl = imageUrl,
            contentDescription = headlineText,
            modifier = Modifier.size(56.dp),
            placeholder = placeholder,
            error = error,
            shape = RoundedCornerShape(8.dp)
        )
    }

    if (onClick != null) {
        ListItem(
            onClick = onClick,
            modifier = modifier,
            leadingContent = leadingImage,
            trailingContent = trailingContent,
            overlineContent = overlineText?.let { { Text(text = it) } },
            supportingContent = supportingText?.let { { Text(text = it) } },
            colors = colors,
            content = { Text(text = headlineText) }
        )
    } else {
        ListItem(
            modifier = modifier,
            leadingContent = leadingImage,
            trailingContent = trailingContent,
            overlineContent = overlineText?.let { { Text(text = it) } },
            supportingContent = supportingText?.let { { Text(text = it) } },
            colors = colors,
            content = { Text(text = headlineText) }
        )
    }
}
