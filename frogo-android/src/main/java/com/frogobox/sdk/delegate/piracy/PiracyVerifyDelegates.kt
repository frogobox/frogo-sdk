package com.frogobox.sdk.delegate.piracy

/**
 * Created by faisalamir on 01/07/22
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


interface PiracyVerifyDelegates {

    fun readSignature()

    fun showApkSignatures()

    fun verifySignature(callback: PiracyCallback? = null)

    fun verifySignature(signingCertificates: List<String>, callback: PiracyCallback? = null) {
        verifySignature(callback)
    }

    fun verifyInstallerId(callback: PiracyCallback? = null)

    fun verifyUnauthorizedApps(callback: PiracyCallback? = null)

    fun verifyUnauthorizedApps(
        preferencesName: String,
        preferenceName: String,
        callback: PiracyCallback? = null
    ) {
        verifyUnauthorizedApps(callback)
    }

    fun verifyStores(callback: PiracyCallback? = null)

    fun verifyDebug(callback: PiracyCallback? = null)

    fun verifyEmulator(callback: PiracyCallback? = null)

}