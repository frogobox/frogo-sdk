package com.frogobox.sdk.piracychecker.utils

import android.Manifest
import android.app.Application
import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.frogobox.sdk.piracychecker.enums.InstallerID
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
class LibraryUtilsSecurityTest {

    @Test
    fun testVerifyInstallerIdFailsWhenNoInstallerSet() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Without setting any installer, verifyInstallerId should return false
        // because the installer package name will be null.
        val isVerified = context.verifyInstallerId(listOf(InstallerID.GOOGLE_PLAY))
        assertFalse("Should fail to verify when no installer is set", isVerified)
    }

    @Test
    fun testVerifyInstallerIdFailsForEmptyList() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // An empty list of valid installer IDs should fail
        val isVerified = context.verifyInstallerId(emptyList())
        assertFalse("Should fail when no valid installer IDs are provided", isVerified)
    }

    @Test
    fun testIsInEmulatorDetectsEmulatorAndPhysicalDevice() {
        val originalProduct = Build.PRODUCT
        val originalManufacturer = Build.MANUFACTURER
        val originalBrand = Build.BRAND
        val originalDevice = Build.DEVICE
        val originalModel = Build.MODEL
        val originalHardware = Build.HARDWARE
        val originalFingerprint = Build.FINGERPRINT

        try {
            ReflectionHelpers.setStaticField(Build::class.java, "PRODUCT", "sdk_gphone64_x86_64")
            ReflectionHelpers.setStaticField(Build::class.java, "MANUFACTURER", "Genymotion")
            ReflectionHelpers.setStaticField(Build::class.java, "BRAND", "generic")
            ReflectionHelpers.setStaticField(Build::class.java, "DEVICE", "generic_x86_64")
            ReflectionHelpers.setStaticField(Build::class.java, "MODEL", "Android SDK built for x86_64")
            ReflectionHelpers.setStaticField(Build::class.java, "HARDWARE", "goldfish")
            ReflectionHelpers.setStaticField(Build::class.java, "FINGERPRINT", "generic/sdk/generic")
            assertTrue("Should detect emulator when >3 Build fields match", isInEmulator(deepCheck = false))

            ReflectionHelpers.setStaticField(Build::class.java, "PRODUCT", "panther")
            ReflectionHelpers.setStaticField(Build::class.java, "MANUFACTURER", "Google")
            ReflectionHelpers.setStaticField(Build::class.java, "BRAND", "google")
            ReflectionHelpers.setStaticField(Build::class.java, "DEVICE", "panther")
            ReflectionHelpers.setStaticField(Build::class.java, "MODEL", "Pixel 7")
            ReflectionHelpers.setStaticField(Build::class.java, "HARDWARE", "tensor")
            ReflectionHelpers.setStaticField(Build::class.java, "FINGERPRINT", "google/panther/panther:14/UQ1A")
            assertFalse("Should return false for physical device Build fields", isInEmulator(deepCheck = false))
        } finally {
            ReflectionHelpers.setStaticField(Build::class.java, "PRODUCT", originalProduct)
            ReflectionHelpers.setStaticField(Build::class.java, "MANUFACTURER", originalManufacturer)
            ReflectionHelpers.setStaticField(Build::class.java, "BRAND", originalBrand)
            ReflectionHelpers.setStaticField(Build::class.java, "DEVICE", originalDevice)
            ReflectionHelpers.setStaticField(Build::class.java, "MODEL", originalModel)
            ReflectionHelpers.setStaticField(Build::class.java, "HARDWARE", originalHardware)
            ReflectionHelpers.setStaticField(Build::class.java, "FINGERPRINT", originalFingerprint)
        }
    }

    @Test
    fun testIsInEmulatorDeepCheckEvaluatesConsistentlyWithShallowCheck() {
        val shallow = isInEmulator(deepCheck = false)
        val deep = isInEmulator(deepCheck = true)
        assertTrue("deepCheck should evaluate without crashing and preserve true state", !shallow || deep)
    }

    @Test
    fun testVerifySigningCertificatesWithEmptyArrayReturnsFalse() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertFalse(
            "Empty certificate array must never verify",
            context.verifySigningCertificates(emptyArray())
        )
    }

    @Test
    fun testVerifySigningCertificatesWithWrongSignature() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Provide a fake signature that will never match the test app's actual signature.
        val fakeSignatures = arrayOf("FAKE_SIGNATURE_BASE64==")
        val isVerified = context.verifySigningCertificates(fakeSignatures)
        assertFalse("Should fail to verify with a fake/wrong APK signature", isVerified)
    }

    @Test
    @Config(sdk = [33])
    fun testHasPermissionsReturnsFalseWhenDeniedAndTrueWhenGranted_API33() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val hasPermissionsMethod = Class.forName("com.frogobox.sdk.piracychecker.utils.LibraryUtilsKt")
            .getDeclaredMethod("hasPermissions", Context::class.java)
            .apply { isAccessible = true }

        shadowOf(app).denyPermissions(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO
        )
        assertFalse(
            "hasPermissions should return false when media permissions are denied",
            hasPermissionsMethod.invoke(null, app) as Boolean
        )

        shadowOf(app).grantPermissions(Manifest.permission.READ_MEDIA_IMAGES)
        assertTrue(
            "hasPermissions should return true when READ_MEDIA_IMAGES is granted",
            hasPermissionsMethod.invoke(null, app) as Boolean
        )
    }

    @Test
    @Config(sdk = [28])
    fun testHasPermissionsReturnsFalseWhenDenied_API28() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val hasPermissionsMethod = Class.forName("com.frogobox.sdk.piracychecker.utils.LibraryUtilsKt")
            .getDeclaredMethod("hasPermissions", Context::class.java)
            .apply { isAccessible = true }

        shadowOf(app).denyPermissions(Manifest.permission.READ_EXTERNAL_STORAGE)
        assertFalse(
            "hasPermissions should return false when READ_EXTERNAL_STORAGE is denied",
            hasPermissionsMethod.invoke(null, app) as Boolean
        )
    }

    @Test
    fun testGetPirateAppReturnsNullWhenNoPirateAppsInstalled() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // In a clean Robolectric environment, no pirate apps are installed.
        val pirateApp = context.getPirateApp(
            lpf = true,
            stores = true,
            folders = true,
            apks = true,
            extraApps = arrayListOf()
        )
        assertNull("Should not detect any pirate app in a clean environment", pirateApp)
    }
}
