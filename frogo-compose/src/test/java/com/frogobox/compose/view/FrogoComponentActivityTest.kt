package com.frogobox.compose.view

import android.os.Bundle
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class FrogoComponentActivityTest {

    class ConcreteComponentActivity : FrogoComponentActivity() {
        var setupViewModelCalled = false
        var setupDelegatesCalled = false
        var setupComposeCalled = false
        val callOrder = ArrayList<String>()

        override fun setupViewModel() {
            super.setupViewModel()
            setupViewModelCalled = true
            callOrder.add("setupViewModel")
        }

        override fun setupDelegates() {
            super.setupDelegates()
            setupDelegatesCalled = true
            callOrder.add("setupDelegates")
        }

        @Composable
        override fun SetupCompose() {
            setupComposeCalled = true
            callOrder.add("SetupCompose")
            Text(text = "Hello ComponentActivity")
        }
    }

    @Test
    fun testActivityLaunchAndLifecycleOrder() {
        val controller = Robolectric.buildActivity(ConcreteComponentActivity::class.java).setup()
        val activity = controller.get()

        assertNotNull(activity)
        assertTrue(activity.setupViewModelCalled)
        assertTrue(activity.setupDelegatesCalled)
        assertTrue(activity.setupComposeCalled)

        assertEquals(3, activity.callOrder.size)
        assertEquals("setupDelegates", activity.callOrder[0])
        assertEquals("setupViewModel", activity.callOrder[1])
        assertEquals("SetupCompose", activity.callOrder[2])
    }

    class BackPressFinishActivity : FrogoComponentActivity() {
        override fun onCreateExt(savedInstanceState: Bundle?) {
            super.onCreateExt(savedInstanceState)
            isBackPressFinishEnabled = true
        }

        @Composable
        override fun SetupCompose() {
            Text(text = "Back Press Finish Activity")
        }
    }

    @Test
    fun testBackPressFinishEnabledInOnCreateExtFinishesActivity() {
        val controller = Robolectric.buildActivity(BackPressFinishActivity::class.java).setup()
        val activity = controller.get()

        assertFalse(activity.isFinishing)
        activity.onBackPressedExt()
        assertTrue("Activity should finish when isBackPressFinishEnabled is set in onCreateExt", activity.isFinishing)
    }

    class BackHandlerDelegatedActivity : FrogoComponentActivity() {
        var childBackHandled = false

        @Composable
        override fun SetupCompose() {
            BackHandler {
                childBackHandled = true
            }
            Text(text = "Back Handler Delegated")
        }
    }

    @Test
    fun testBackPressFinishDisabledByDefaultDoesNotFinishActivity() {
        val controller = Robolectric.buildActivity(BackHandlerDelegatedActivity::class.java).setup()
        val activity = controller.get()
        shadowOf(Looper.getMainLooper()).idle()

        assertFalse(activity.isBackPressFinishEnabled)
        assertFalse(activity.isFinishing)
        activity.onBackPressedExt()
        assertTrue("Compose BackHandler should receive back press when isBackPressFinishEnabled is false", activity.childBackHandled)
        assertFalse("Activity should not finish when Compose BackHandler handles back press", activity.isFinishing)
    }

    @Test
    @Config(sdk = [34])
    fun testLaunchCompatibility_API34() {
        val controller = Robolectric.buildActivity(ConcreteComponentActivity::class.java).setup()
        assertNotNull(controller.get())
    }
}
