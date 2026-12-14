package com.frogobox.appsdk.notification.stack

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/*
 * Created by Faisal Amir on 27/12/2020
 * Notification Source Code
 * -----------------------------------------
 * Name     : Muhammad Faisal Amir
 * E-mail   : faisalamircs@gmail.com
 * GitHub   : github.com/amirisback
 * -----------------------------------------
 * Copyright (C) 2020 FrogoBox Inc.      
 * All rights reserved
 *
 */
@Parcelize
data class NotificationItem(
    var id: Int,
    var sender: String?,
    var message: String?,
) : Parcelable