package com.virtualphone.utils

import android.util.Log

object Logger {

    private const val PREFIX = "OS-ck"
    private const val ENABLE_DEBUG = true

    fun d(tag: String, message: String) {
        if (ENABLE_DEBUG) {
            Log.d("$PREFIX/$tag", message)
        }
    }

    fun i(tag: String, message: String) {
        Log.i("$PREFIX/$tag", message)
    }

    fun w(tag: String, message: String) {
        Log.w("$PREFIX/$tag", message)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e("$PREFIX/$tag", message, throwable)
        } else {
            Log.e("$PREFIX/$tag", message)
        }
    }
}
