package com.frogobox.compose.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

abstract class FrogoComposeNavActivity : FrogoComposeActivity() {

    protected var navController: NavHostController? = null

    @Composable
    override fun SetupCompose() {
        val controller = rememberNavController()
        SideEffect {
            navController = controller
        }
        SetupNavigation(controller)
    }

    /**
     * Override this to define your navigation graphs / NavHost.
     */
    @Composable
    abstract fun SetupNavigation(navController: NavHostController)

}
