package com.frogobox.composeui.template.tab

import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.ComposeView
import com.frogobox.composeui.theme.FrogoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1080dp-h1920dp")
class FrogoTabRowTest {

    @Test
    fun testTabRowsRenderSafelyWithEmptyTabs() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)

        composeView.setContent {
            FrogoTheme {
                Column {
                    FrogoTabRow(
                        selectedTabIndex = 0,
                        tabs = emptyList(),
                        onTabSelected = {}
                    )
                    FrogoScrollableTabRow(
                        selectedTabIndex = 3,
                        tabs = emptyList(),
                        onTabSelected = {}
                    )
                }
            }
        }

        activity.setContentView(composeView)
        composeView.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        composeView.layout(0, 0, 1080, 1920)
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(1080, composeView.measuredWidth)
    }

    @Test
    fun testTabRowsRenderSafelyWithOutOfRangeSelectedIndex() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        val tabs = listOf("First", "Second")

        composeView.setContent {
            FrogoTheme {
                Column {
                    FrogoTabRow(
                        selectedTabIndex = 99,
                        tabs = tabs,
                        onTabSelected = {}
                    )
                    FrogoScrollableTabRow(
                        selectedTabIndex = -5,
                        tabs = tabs,
                        onTabSelected = {}
                    )
                }
            }
        }

        activity.setContentView(composeView)
        composeView.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        composeView.layout(0, 0, 1080, 1920)
        shadowOf(Looper.getMainLooper()).idle()

        assertTrue(composeView.childCount > 0)
    }
}
