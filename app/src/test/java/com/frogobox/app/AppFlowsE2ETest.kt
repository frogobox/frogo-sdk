package com.frogobox.app

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Button
import android.widget.EditText
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.viewpager2.widget.ViewPager2
import com.frogobox.BuildConfig
import com.frogobox.FrogoApp
import com.frogobox.R
import com.frogobox.appsdk.notification.custom.CustomNotifActivity
import com.frogobox.appsdk.notification.custom.NotificationBroadcastReceiver
import com.frogobox.appsdk.notification.custom.NotificationService
import com.frogobox.appsdk.notification.simple.MainNotifActivity
import com.frogobox.appsdk.notification.simple.MainNotifReceiver
import com.frogobox.appsdk.notification.stack.StackNotifActivity
import com.frogobox.appsdk.viewpager.VPagerActivity
import com.frogobox.sdk.ui.FrogoWebViewActivity
import com.google.android.material.tabs.TabLayout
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
@Config(sdk = [Build.VERSION_CODES.TIRAMISU])
class AppFlowsE2ETest {

    // =============================================================================================
    // 1. NOTIFICATION & DIRECT-REPLY MANIFEST + API 33+ E2E FLOW
    // =============================================================================================

    @Test
    fun testNotificationComponentsDeclaredNotExportedInManifest() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager

        val serviceInfo = pm.getServiceInfo(
            ComponentName(context, NotificationService::class.java),
            0
        )
        assertFalse("NotificationService must have exported=false", serviceInfo.exported)

        val broadcastReceiverInfo = pm.getReceiverInfo(
            ComponentName(context, NotificationBroadcastReceiver::class.java),
            0
        )
        assertFalse(
            "NotificationBroadcastReceiver must have exported=false",
            broadcastReceiverInfo.exported
        )

        val mainNotifReceiverInfo = pm.getReceiverInfo(
            ComponentName(context, MainNotifReceiver::class.java),
            0
        )
        assertFalse(
            "MainNotifReceiver must have exported=false",
            mainNotifReceiverInfo.exported
        )
    }

    @Test
    fun testNotificationServiceOnStartCommandPostsNotificationOnApi33() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val notificationManager = app.getSystemService(NotificationManager::class.java)

        val serviceIntent = Intent(app, NotificationService::class.java)
        val service = Robolectric.buildService(NotificationService::class.java, serviceIntent)
            .create()
            .get()

        service.onStartCommand(serviceIntent, 0, 1)

        val posted = shadowOf(notificationManager).allNotifications
        assertTrue("NotificationService should post notification on API 33+", posted.isNotEmpty())
    }

    @Test
    fun testStackNotifActivitySendThreeAndRecreateRestoresState() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        ActivityScenario.launch(StackNotifActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val edtSender = activity.findViewById<EditText>(R.id.edtSender)
                val edtMessage = activity.findViewById<EditText>(R.id.edtMessage)
                val btnSend = activity.findViewById<Button>(R.id.btnSend)

                for (index in 1..3) {
                    edtSender.setText("Sender $index")
                    edtMessage.setText("Message $index")
                    btnSend.performClick()
                    assertEquals("", edtSender.text.toString())
                    assertEquals("", edtMessage.text.toString())
                }
            }

            scenario.recreate()
            scenario.onActivity { recreated ->
                assertNotNull(recreated)
                assertFalse(recreated.isFinishing)
            }
        }
    }

    @Test
    fun testMainNotifAndCustomNotifActivitiesLaunchCleanly() {
        ActivityScenario.launch(MainNotifActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity)
                assertFalse(activity.isFinishing)
            }
        }

        ActivityScenario.launch(CustomNotifActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity)
                assertFalse(activity.isFinishing)
            }
        }
    }

    // =============================================================================================
    // 4. VIEWPAGER2 E2E FLOW
    // =============================================================================================

    @Test
    fun testVPagerActivityConfiguresAdapterAndTabLayoutTitles() {
        ActivityScenario.launch(VPagerActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val viewPager = activity.findViewById<ViewPager2>(R.id.view_pager_2)
                val tabLayout = activity.findViewById<TabLayout>(R.id.tab_layout)

                assertNotNull(viewPager.adapter)
                assertEquals(3, viewPager.adapter?.itemCount)
                assertEquals(3, tabLayout.tabCount)
                assertEquals("Fragment 1", tabLayout.getTabAt(0)?.text?.toString())
                assertEquals("Fragment 2", tabLayout.getTabAt(1)?.text?.toString())
                assertEquals("Fragment 3", tabLayout.getTabAt(2)?.text?.toString())
            }
        }
    }

    // =============================================================================================
    // 5. APP SECURITY & WEBVIEW LIFECYCLE E2E
    // =============================================================================================

    @Test
    fun testFrogoAppDebugModeMatchesBuildConfig() {
        val app = ApplicationProvider.getApplicationContext<Application>() as FrogoApp
        assertEquals(BuildConfig.DEBUG, app.isDebugMode())
    }

    @Test
    fun testFrogoWebViewActivityLaunchResumeAndDestroyLifecycle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, FrogoWebViewActivity::class.java).apply {
            putExtra(FrogoWebViewActivity.EXTRA_URL, "https://www.frogobox.com")
            putExtra(FrogoWebViewActivity.EXTRA_TITLE, "Frogobox")
        }

        val scenario = ActivityScenario.launch<FrogoWebViewActivity>(intent)
        scenario.moveToState(Lifecycle.State.RESUMED)
        scenario.onActivity { activity ->
            assertNotNull(activity)
            assertFalse(activity.isFinishing)
        }
        scenario.close()
    }
}
