package com.frogobox.sdk.ext

import android.app.Application
import android.os.Looper
import android.webkit.WebView
import androidx.test.core.app.ApplicationProvider
import com.frogobox.sdk.widget.webview.WebViewCallback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class FrogoWebViewExtTest {

    private class RecordingWebViewCallback : WebViewCallback {
        var showProgressCount = 0
        var hideProgressCount = 0
        var finishCount = 0
        var failedCount = 0

        override fun onShowProgress() {
            showProgressCount++
        }

        override fun onHideProgress() {
            hideProgressCount++
        }

        override fun onFinish() {
            finishCount++
        }

        override fun onFailed() {
            failedCount++
        }
    }

    @Test
    fun testPrewarmWebView_executesSafely() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        prewarmWebView(app)

        // Drain the main looper idle handlers
        shadowOf(Looper.getMainLooper()).idle()
        assertNotNull(app)
    }

    @Test
    fun testPrewarmWebViewExt_extensionExecutesSafely() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.prewarmWebViewExt()

        shadowOf(Looper.getMainLooper()).idle()
        assertNotNull(app)
    }

    @Test
    fun testLoadUrlFrogoExtRejectsCleartextHttpByDefault() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val webView = WebView(app)
        val callback = RecordingWebViewCallback()

        webView.loadUrlFrogoExt(
            url = "http://example.com",
            callback = callback,
            allowCleartext = false
        )

        assertEquals(1, callback.showProgressCount)
        assertEquals(1, callback.hideProgressCount)
        assertEquals(1, callback.failedCount)
        assertEquals(0, callback.finishCount)
    }

    @Test
    fun testLoadUrlFrogoExtRejectsHtmlPayloadViaOnFailed() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val webView = WebView(app)
        val callback = RecordingWebViewCallback()

        webView.loadUrlFrogoExt(
            url = "</html>",
            callback = callback
        )

        assertEquals(1, callback.showProgressCount)
        assertEquals(1, callback.hideProgressCount)
        assertEquals(1, callback.failedCount)
        assertEquals(0, callback.finishCount)
    }

    @Test
    fun testLoadUrlFrogoExtAcceptsHttpsAndOptInCleartext() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val httpsWebView = WebView(app)
        val httpsCallback = RecordingWebViewCallback()

        httpsWebView.loadUrlFrogoExt(
            url = "https://www.frogobox.com",
            callback = httpsCallback
        )
        assertEquals(1, httpsCallback.showProgressCount)
        assertEquals(0, httpsCallback.failedCount)
        assertFalse(httpsWebView.settings.allowFileAccess)
        assertFalse(httpsWebView.settings.allowContentAccess)

        val httpWebView = WebView(app)
        val httpCallback = RecordingWebViewCallback()
        httpWebView.loadUrlFrogoExt(
            url = "http://example.com",
            callback = httpCallback,
            allowCleartext = true
        )
        assertEquals(1, httpCallback.showProgressCount)
        assertEquals(0, httpCallback.failedCount)
        assertTrue(httpWebView.settings.javaScriptEnabled)
    }
}
