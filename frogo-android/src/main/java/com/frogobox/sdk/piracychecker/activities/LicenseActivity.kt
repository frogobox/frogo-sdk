package com.frogobox.sdk.piracychecker.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.ColorRes
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.frogobox.sdk.R

class LicenseActivity : AppCompatActivity() {
    private var description: String? = null
    
    @ColorRes
    private var colorPrimary: Int = 0
    
    @ColorRes
    private var colorPrimaryDark: Int = 0
    private var withLightStatusBar: Boolean = false
    
    @LayoutRes
    private var layoutXML: Int = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_license)
        findViewById<View>(android.R.id.content)?.let { contentView ->
            val initialLeft = contentView.paddingLeft
            val initialTop = contentView.paddingTop
            val initialRight = contentView.paddingRight
            val initialBottom = contentView.paddingBottom
            ViewCompat.setOnApplyWindowInsetsListener(contentView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(
                    initialLeft + systemBars.left,
                    initialTop + systemBars.top,
                    initialRight + systemBars.right,
                    initialBottom + systemBars.bottom
                )
                insets
            }
        }
        getIntentData()
        setActivityStyle()
        setActivityData()
    }
    
    private fun getIntentData() {
        description = intent?.getStringExtra("content").orEmpty()
        colorPrimary = intent?.getIntExtra("colorPrimary", R.color.colorPrimary)
            ?: R.color.colorPrimary
        colorPrimaryDark = intent?.getIntExtra("colorPrimaryDark", R.color.colorPrimaryDark)
            ?: R.color.colorPrimaryDark
        withLightStatusBar = intent?.getBooleanExtra("withLightStatusBar", false) ?: false
        layoutXML = intent?.getIntExtra("layoutXML", -1) ?: -1
    }
    
    
    private fun setActivityStyle() {
        val toolbar = findViewById<View>(R.id.toolbar) as? Toolbar
        toolbar?.setBackgroundColor(ContextCompat.getColor(this, colorPrimary))
        setSupportActionBar(toolbar)
        supportActionBar?.title = getAppName()

        window.setupLightStatusBar(withLightStatusBar)
    }
    
    private fun setActivityData() {
        val frameLayout = findViewById<FrameLayout?>(R.id.mainContainer)
        
        val factory = LayoutInflater.from(this)
        val inflateView: View? = if (layoutXML == -1) {
            factory.inflate(R.layout.activity_license_default, frameLayout, false).also { view ->
                val activityDescription = view.findViewById<TextView?>(R.id.piracy_checker_description)
                activityDescription?.text = description
            }
        } else {
            factory.inflate(layoutXML, frameLayout, false)
        }
        
        inflateView?.let { frameLayout?.addView(it) }
    }
}