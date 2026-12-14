package com.frogobox.composeui.list.basic

import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun FrogoListItem(
    headlineText: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    overlineText: String? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.colors()
) {
    if (onClick != null) {
        ListItem(
            onClick = onClick,
            modifier = modifier,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            overlineContent = overlineText?.let { { Text(text = it) } },
            supportingContent = supportingText?.let { { Text(text = it) } },
            colors = colors,
            content = { Text(text = headlineText) }
        )
    } else {
        ListItem(
            modifier = modifier,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            overlineContent = overlineText?.let { { Text(text = it) } },
            supportingContent = supportingText?.let { { Text(text = it) } },
            colors = colors,
            content = { Text(text = headlineText) }
        )
    }
}
