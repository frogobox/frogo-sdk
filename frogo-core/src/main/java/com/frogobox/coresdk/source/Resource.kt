package com.frogobox.coresdk.source

import com.google.errorprone.annotations.Keep

/**
 * Created by Faisal Amir on 10/12/22
 * -----------------------------------------
 * E-mail   : faisalamircs@gmail.com
 * GitHub   : github.com/amirisback
 * -----------------------------------------
 * Copyright (C) Frogobox ID / amirisback
 * All rights reserved
 */


sealed class Resource<out T> {
    data class Success<out T>(val result: T) : Resource<T>()
    data class Error<out T>(val code: Int? = 500, val message: String? = "") : Resource<T>()
    class Loading<out T> : Resource<T>() {
        override fun equals(other: Any?): Boolean = other is Loading<*>
        override fun hashCode(): Int = Loading::class.java.hashCode()
        override fun toString(): String = "Loading()"
    }
}

sealed class ResourceState {
    class Success : ResourceState() {
        override fun equals(other: Any?): Boolean = other is Success
        override fun hashCode(): Int = Success::class.java.hashCode()
        override fun toString(): String = "Success()"
    }

    data class Error(val code: Int? = 500, val message: String? = "") : ResourceState()

    class Loading : ResourceState() {
        override fun equals(other: Any?): Boolean = other is Loading
        override fun hashCode(): Int = Loading::class.java.hashCode()
        override fun toString(): String = "Loading()"
    }
}

sealed class DownloadResource {
    @Keep
    data class Success(val localPath: String) : DownloadResource()

    @Keep
    data class Loading(val progress: Int? = 0) : DownloadResource()

    @Keep
    data class Error(val message: String) : DownloadResource()
}