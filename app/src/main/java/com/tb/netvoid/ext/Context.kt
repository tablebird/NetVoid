package com.tb.netvoid.ext

import android.content.Context
import android.content.Intent
import android.os.Build
import com.tb.netvoid.Constants
import com.tb.netvoid.service.GateVpnService

fun Context.startGateVpn() {
    val intent = Intent(this, GateVpnService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
}

fun Context.stopGateVpn() {
    val intent = Intent(this, GateVpnService::class.java)
    intent.action = Constants.VPN_STOP_ACTION
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
}