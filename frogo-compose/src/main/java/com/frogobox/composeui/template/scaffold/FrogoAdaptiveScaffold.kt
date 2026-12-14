package com.frogobox.composeui.template.scaffold

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Window width size classifications adhering to Material Design 3 guidelines.
 */
enum class FrogoWindowWidthSizeClass {
    /** Phones in portrait, typically < 600dp width */
    Compact,
    /** Foldables unfolded, small tablets, phones in landscape (600dp - 839dp width) */
    Medium,
    /** Large tablets, desktops, large foldables (>= 840dp width) */
    Expanded
}

/**
 * Adaptive Scaffold template that dynamically adapts its layout chrome
 * (Navigation Bar, Navigation Rail, or Permanent Navigation Drawer)
 * based on available screen width.
 *
 * Automatically infers [FrogoWindowWidthSizeClass] via [BoxWithConstraints].
 *
 * Created by Muhammad Faisal Amir
 * github.com/amirisback
 */
@Composable
fun FrogoAdaptiveScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    navigationRail: @Composable () -> Unit = {},
    navigationDrawer: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (paddingValues: PaddingValues, windowSizeClass: FrogoWindowWidthSizeClass) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val windowSizeClass = when {
            maxWidth < 600.dp -> FrogoWindowWidthSizeClass.Compact
            maxWidth < 840.dp -> FrogoWindowWidthSizeClass.Medium
            else -> FrogoWindowWidthSizeClass.Expanded
        }

        when (windowSizeClass) {
            FrogoWindowWidthSizeClass.Compact -> {
                // Phone layout: TopBar + BottomBar
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = topBar,
                    bottomBar = bottomBar,
                    snackbarHost = snackbarHost,
                    floatingActionButton = floatingActionButton,
                    containerColor = containerColor,
                    contentWindowInsets = contentWindowInsets
                ) { innerPadding ->
                    content(innerPadding, windowSizeClass)
                }
            }

            FrogoWindowWidthSizeClass.Medium -> {
                // Foldable / Small Tablet layout: NavigationRail on side + TopBar
                // Avoid double-consuming start insets on the inner Scaffold alongside NavigationRail
                val innerInsets = contentWindowInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
                Row(modifier = Modifier.fillMaxSize()) {
                    navigationRail()
                    Scaffold(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        topBar = topBar,
                        snackbarHost = snackbarHost,
                        floatingActionButton = floatingActionButton,
                        containerColor = containerColor,
                        contentWindowInsets = innerInsets
                    ) { innerPadding ->
                        content(innerPadding, windowSizeClass)
                    }
                }
            }

            FrogoWindowWidthSizeClass.Expanded -> {
                // Large Tablet / Desktop layout: Permanent NavigationDrawer on side
                // Avoid double-consuming start insets on the inner Scaffold alongside NavigationDrawer
                val innerInsets = contentWindowInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
                Row(modifier = Modifier.fillMaxSize()) {
                    navigationDrawer()
                    Scaffold(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        topBar = topBar,
                        snackbarHost = snackbarHost,
                        floatingActionButton = floatingActionButton,
                        containerColor = containerColor,
                        contentWindowInsets = innerInsets
                    ) { innerPadding ->
                        content(innerPadding, windowSizeClass)
                    }
                }
            }
        }
    }
}
