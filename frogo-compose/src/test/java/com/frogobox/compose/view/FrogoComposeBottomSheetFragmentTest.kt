package com.frogobox.compose.view

import android.os.Looper
import android.view.View
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentActivity
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class FrogoComposeBottomSheetFragmentTest {

    class TestBottomSheetFragment : FrogoComposeBottomSheetFragment() {
        var setupViewModelCalled = false
        var setupComposeCalled = false

        override fun setupViewModel() {
            super.setupViewModel()
            setupViewModelCalled = true
        }

        @Composable
        override fun SetupCompose() {
            setupComposeCalled = true
            Text(text = "Hello Test BottomSheet Compose")
        }
    }

    @Test
    fun testBottomSheetFragmentLifecycle() {
        val activity = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val container = android.widget.FrameLayout(activity).apply {
            id = View.generateViewId()
        }
        activity.setContentView(container)

        val fragment = TestBottomSheetFragment().apply {
            showsDialog = false
        }

        activity.supportFragmentManager.beginTransaction()
            .replace(container.id, fragment, "test_bottom_sheet")
            .commitNow()

        container.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        container.layout(0, 0, 1080, 1920)
        shadowOf(Looper.getMainLooper()).idle()

        assertNotNull(fragment)
        assertTrue(fragment.setupViewModelCalled)
        assertNotNull(fragment.view)
        assertTrue("SetupCompose() should be invoked after view creation and layout", fragment.setupComposeCalled)
    }
}
