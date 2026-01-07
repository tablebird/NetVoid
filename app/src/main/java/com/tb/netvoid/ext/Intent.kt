package com.tb.netvoid.ext

import android.content.Intent

fun Intent.getExtraToBoolean(key: String, default: Boolean) : Boolean {
    extras?.also {
        val value = it.get(key) ?: return default
        if (value is Boolean) {
            return value
        }
        if (value is String) {
            val lowercase = value.lowercase()
            if ("true" == lowercase) {
                return true
            } else if ("false" == lowercase) {
                return false
            }
        }
        if (value is Number) {
            if (value == 0) {
                return false
            } else if (value == 1) {
                return true
            }
        }
    }
    return default
}