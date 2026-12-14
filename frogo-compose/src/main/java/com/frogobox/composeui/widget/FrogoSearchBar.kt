package com.frogobox.composeui.widget

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrogoSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search...",
    content: @Composable () -> Unit
) {
    val searchBarState = rememberSearchBarState(
        initialValue = if (active) SearchBarValue.Expanded else SearchBarValue.Collapsed
    )
    val textFieldState = rememberTextFieldState(initialText = query)

    val currentQuery by rememberUpdatedState(query)
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    val currentActive by rememberUpdatedState(active)
    val currentOnActiveChange by rememberUpdatedState(onActiveChange)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { currentText ->
                if (currentText != currentQuery) {
                    currentOnQueryChange(currentText)
                }
            }
    }

    LaunchedEffect(active) {
        if (active && searchBarState.currentValue != SearchBarValue.Expanded) {
            searchBarState.animateToExpanded()
        } else if (!active && searchBarState.currentValue != SearchBarValue.Collapsed) {
            searchBarState.animateToCollapsed()
        }
    }

    LaunchedEffect(searchBarState) {
        snapshotFlow { searchBarState.currentValue == SearchBarValue.Expanded }
            .collect { isExpanded ->
                if (isExpanded != currentActive) {
                    currentOnActiveChange(isExpanded)
                }
            }
    }

    val inputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = onSearch,
            placeholder = { Text(text = placeholder) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            trailingIcon = {
                if (active && textFieldState.text.isNotEmpty()) {
                    IconButton(onClick = {
                        textFieldState.setTextAndPlaceCursorAtEnd("")
                        currentOnQueryChange("")
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear Icon")
                    }
                }
            }
        )
    }

    SearchBar(
        state = searchBarState,
        inputField = inputField,
        modifier = modifier
    )

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField
    ) {
        content()
    }
}
