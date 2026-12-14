package com.frogobox.appcomposeui

import androidx.compose.runtime.Composable
import com.frogobox.compose.view.FrogoComposeActivity
import com.frogobox.composeui.theme.FrogoTheme

class MainComposeUiActivity : FrogoComposeActivity() {

    @Composable
    override fun SetupCompose() {
        FrogoTheme {
            ComposeUiMainScreen()
        }
    }
}
