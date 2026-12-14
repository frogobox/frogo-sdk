package com.frogobox.sdk.ext

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions


/**
 * Created by faisalamir on 06/04/22
 * FrogoUI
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext?.findActivity()
    else -> null
}

fun ImageView.setImageExt(uri: Any?, placeHolder: Int? = null) {
    val act = context.findActivity()
    if (act != null && (act.isDestroyed || act.isFinishing)) {
        return
    }
    val isValidString = (uri as? String)?.isNotBlank() ?: true
    if (uri != null && isValidString) {
        var request = Glide.with(context).load(uri)
        if (placeHolder != null) {
            request = request.placeholder(placeHolder).error(placeHolder)
        }
        request.into(this)
    } else {
        if (placeHolder != null) {
            Glide.with(context)
                .load(placeHolder)
                .into(this)
        } else {
            Glide.with(context).clear(this)
        }
    }
}

fun ImageView.setImageCompressExt(
    uri: Any?,
    placeHolder: Int? = null,
    diskCacheStrategy: DiskCacheStrategy = DiskCacheStrategy.AUTOMATIC
) {
    val act = context.findActivity()
    if (act != null && (act.isDestroyed || act.isFinishing)) {
        return
    }
    val isValidString = (uri as? String)?.isNotBlank() ?: true
    if (uri != null && isValidString) {
        var option = RequestOptions().diskCacheStrategy(diskCacheStrategy)
        if (width > 0 && height > 0) {
            option = option.override(width, height)
        }

        var request = Glide.with(context)
            .asBitmap()
            .apply(option)
            .load(uri)

        if (placeHolder != null) {
            request = request.placeholder(placeHolder).error(placeHolder)
        }
        request.into(this)
    } else {
        if (placeHolder != null) {
            Glide.with(context)
                .load(placeHolder)
                .into(this)
        } else {
            Glide.with(context).clear(this)
        }
    }
}