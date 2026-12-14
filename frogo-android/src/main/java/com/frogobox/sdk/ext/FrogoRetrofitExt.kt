package com.frogobox.sdk.ext

import com.frogobox.coresdk.ext.doApiRequest as coreDoApiRequest
import com.frogobox.coresdk.response.FrogoDataResponse
import retrofit2.Call


/**
 * Created by faisalamir on 07/04/22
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

// Single Api Request
fun <T : Any> Call<T>.doApiRequest(callback: FrogoDataResponse<T>) {
    coreDoApiRequest(callback)
}