package com.frogobox.sdk.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import com.frogobox.sdk.databinding.ActivityFrogoWebViewBinding
import com.frogobox.sdk.ext.gone
import com.frogobox.sdk.ext.loadUrlFrogoExt
import com.frogobox.sdk.ext.visible
import com.frogobox.sdk.view.FrogoBindActivity
import com.frogobox.sdk.widget.webview.WebViewCallback

open class FrogoWebViewActivity : FrogoBindActivity<ActivityFrogoWebViewBinding>() {

    companion object {
        const val EXTRA_URL = "EXTRA_URL"
        const val EXTRA_TITLE = "EXTRA_TITLE"

        fun startActivityExt(context: Context, url: String, title: String) {
            val intent = Intent(context, FrogoWebViewActivity::class.java).apply {
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_TITLE, title)
                if (context !is android.app.Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }
    }

    private val url: String by lazy { intent.getStringExtra(EXTRA_URL) ?: "" }

    private val title: String by lazy { intent.getStringExtra(EXTRA_TITLE) ?: "" }

    override fun setupViewBinding(): ActivityFrogoWebViewBinding {
        return ActivityFrogoWebViewBinding.inflate(layoutInflater)
    }

    override fun onCreateExt(savedInstanceState: Bundle?) {
        setupDetailActivity(title)
        initView()
    }

    private fun initView() {
        binding.apply {
            webView.loadUrlFrogoExt(url = url, callback = object : WebViewCallback {
                override fun onShowProgress() {
                    progressBar.visible()
                }

                override fun onHideProgress() {
                    progressBar.gone()
                }

                override fun onFinish() {}

                override fun onFailed() {}

            })
        }
    }

    override fun onDestroy() {
        binding.webView.apply {
            stopLoading()
            loadUrl("about:blank")
            (parent as? ViewGroup)?.removeView(this)
            removeAllViews()
            destroy()
        }
        super.onDestroy()
    }

}