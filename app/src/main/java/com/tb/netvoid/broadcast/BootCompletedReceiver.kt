package com.tb.netvoid.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.util.Log
import androidx.preference.PreferenceManager
import com.tb.netvoid.Constants
import com.tb.netvoid.ext.startGateVpn

class BootCompletedReceiver: BroadcastReceiver() {

    companion object {
        const val TAG = "BootCompletedReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.i(TAG, "onReceive ${intent?.action}")
        val prepare = VpnService.prepare(context)
        if (prepare != null) {
            return
        }

        val defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context!!)

        val boolean = defaultSharedPreferences.getBoolean(Constants.Preference.KEY_BOOT_STARTUP, false)

        if(!boolean) return

        context.startGateVpn()
    }
}