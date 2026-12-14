package com.frogobox.sdk.ext

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.TextView
import androidx.core.content.ContextCompat


/**
 * Created by faisalamir on 18/04/22
 * FrogoSDK
 * -----------------------------------------
 * Name     : Muhammad Faisal Amir
 * E-mail   : faisalamircs@gmail.com
 * GitHub   : github.com/amirisback
 * -----------------------------------------
 * Copyright (C) 2022 Frogobox Media Inc.      
 * All rights reserved
 *
 */

// -------------------------------------------------------------------------------------------------

fun TextView.toText(): String {
    return this.text.toString()
}

fun TextView.copyToClipboard() {
    val cm = ContextCompat.getSystemService(this.context, ClipboardManager::class.java) ?: return
    cm.setPrimaryClip(
        ClipData(
            "text",
            arrayOf("text/plain"),
            ClipData.Item(this.text)
        )
    )
}