package com.frogobox.sdk.piracychecker.activities

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LicenseActivityTest {

    @Test
    fun testLaunchWithNoColorExtrasDoesNotThrowResourcesNotFoundException() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, LicenseActivity::class.java).apply {
            putExtra("content", "Sample license terms")
        }

        ActivityScenario.launch<LicenseActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity)
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun testLaunchWithEmptyIntentDoesNotCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, LicenseActivity::class.java)

        ActivityScenario.launch<LicenseActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity)
            }
        }
    }
}
