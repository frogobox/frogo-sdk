package com.frogobox.appsdk.main

import android.os.Bundle
import android.widget.Toast
import com.frogobox.BuildConfig
import com.frogobox.R
import com.frogobox.appsdk.log.LogActivity
import com.frogobox.appsdk.notification.simple.MainNotifActivity
import com.frogobox.appsdk.piracy.KotlinActivity
import com.frogobox.appsdk.piracy.PiracyMainActivity
import com.frogobox.appsdk.viewpager.VPagerActivity
import com.frogobox.databinding.ActivityMainFrogoSdkBinding
import com.frogobox.sdk.ext.startActivityExt
import com.frogobox.sdk.ui.FrogoAboutUsActivity
import com.frogobox.sdk.ui.FrogoWebViewActivity

class MainSDKActivity : CoreMainActivity<ActivityMainFrogoSdkBinding>() {

    override fun setupViewBinding(): ActivityMainFrogoSdkBinding {
        return ActivityMainFrogoSdkBinding.inflate(layoutInflater)
    }

    override fun setupViewModel() {
    }

    override fun onCreateExt(savedInstanceState: Bundle?) {
        super.onCreateExt(savedInstanceState)
        setupHideSystemUI()
        binding.apply {

            btnMenuLog.setOnClickListener {
                startActivityExt<LogActivity>()
            }

            btnMenuNotif.setOnClickListener {
                startActivityExt<MainNotifActivity>()
            }

            btnMenuJavaActivity.setOnClickListener {
                startActivityExt<MainJavaActivity>()
            }

            btnMenuViewPager2.setOnClickListener {
                startActivityExt<VPagerActivity>()
            }

            btnError.setOnClickListener {
                if (BuildConfig.DEBUG) {
                    throw RuntimeException("I'm a cool exception and I crashed the main thread!")
                } else {
                    Toast.makeText(
                        this@MainSDKActivity,
                        R.string.debug_only_feature,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            btnWebviewFrogobox.setOnClickListener {
                FrogoWebViewActivity.startActivityExt(
                    this@MainSDKActivity,
                    "https://frogobox.github.io",
                    "Frogobox"
                )
            }

            btnWebviewAmirisback.setOnClickListener {
                FrogoWebViewActivity.startActivityExt(
                    this@MainSDKActivity,
                    "https://amirisback.github.io",
                    "Faisal Amir"
                )
            }

            btnAboutUs.setOnClickListener {
                startActivityExt<FrogoAboutUsActivity>()
            }

            btnPiracyKotlin.setOnClickListener {
                startActivityExt<KotlinActivity>()
            }

            btnPiracyMain.setOnClickListener {
                startActivityExt<PiracyMainActivity>()
            }

        }
    }

}