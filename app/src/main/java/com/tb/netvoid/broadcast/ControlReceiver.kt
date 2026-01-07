package com.tb.netvoid.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.util.Log
import androidx.preference.PreferenceManager
import com.tb.netvoid.Constants
import com.tb.netvoid.ext.getExtraToBoolean
import com.tb.netvoid.ext.startGateVpn
import com.tb.netvoid.ext.stopGateVpn
import com.tb.netvoid.utils.InetAddressUtils

class ControlReceiver: BroadcastReceiver() {

    companion object {
        const val TAG = "ControlReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "onReceive intent: ${intent.action}")
        if (intent.action == Constants.ACTION_CONTROL) {
            val command = intent.getStringExtra(Constants.ACTION_CONTROL_COMMAND)
            when (command) {
                Constants.Command.START -> {
                    val prepare = VpnService.prepare(context)
                    if (prepare != null) {
                        Log.w(TAG, "Authorization required")
                        return
                    }
                    context.startGateVpn()
                }
                Constants.Command.STOP -> {
                    context.stopGateVpn()
                }
                Constants.Command.SET_PREFERENCE -> {
                    val preferences =
                        PreferenceManager.getDefaultSharedPreferences(context).edit()
                    if (intent.hasExtra(Constants.Preference.KEY_BOOT_STARTUP)) {
                        val booleanExtra =
                            intent.getExtraToBoolean(Constants.Preference.KEY_BOOT_STARTUP, false)
                        preferences.putBoolean(Constants.Preference.KEY_BOOT_STARTUP, booleanExtra)
                    }
                    if (intent.hasExtra(Constants.Preference.KEY_ADDRESS)) {
                        val stringExtra = intent.getStringExtra(Constants.Preference.KEY_ADDRESS)
                        stringExtra?.also { address ->
                            val find = address.split("\n").find { !InetAddressUtils.isValidCidrApi(it) }
                            if (find == null) {
                                preferences.putString(Constants.Preference.KEY_ADDRESS, address)
                            }
                        }
                    }
                    if (intent.hasExtra(Constants.Preference.KEY_ROUTES)) {
                        val stringExtra = intent.getStringExtra(Constants.Preference.KEY_ROUTES)
                        stringExtra?.also { routes ->
                            val find = routes.split("\n").find { !InetAddressUtils.isValidCidrApi(it) }
                            if (find == null) {
                                preferences.putString(Constants.Preference.KEY_ROUTES, routes)
                            }
                        }
                    }
                    if (intent.hasExtra(Constants.Preference.KEY_DNS_SERVERS)) {
                        val stringExtra = intent.getStringExtra(Constants.Preference.KEY_DNS_SERVERS)
                        stringExtra?.also { dnsServers ->
                            val find = dnsServers.split("\n").find { !InetAddressUtils.isValidAddressApi(it) }
                            if (find == null) {
                                preferences.putString(Constants.Preference.KEY_DNS_SERVERS, dnsServers)
                            }
                        }
                    }

                    if (intent.hasExtra(Constants.Preference.KEY_APPLICATION_MODE)) {
                        val stringExtra = intent.getStringExtra(Constants.Preference.KEY_APPLICATION_MODE)
                        if (stringExtra == Constants.APPLICATION_MODE_DISALLOWED || stringExtra == Constants.APPLICATION_MODE_ALLOWED) {
                            preferences.putString(Constants.Preference.KEY_APPLICATION_MODE, stringExtra)
                        }
                    }

                    if (intent.hasExtra(Constants.Preference.KEY_APPLICATION_SELF)) {
                        val booleanExtra =
                            intent.getExtraToBoolean(Constants.Preference.KEY_APPLICATION_SELF, true)
                        preferences.putBoolean(Constants.Preference.KEY_APPLICATION_SELF, booleanExtra)
                    }

                    if (intent.hasExtra(Constants.Preference.KEY_APPLICATION_PACKAGES)) {
                        val stringExtra = intent.getStringExtra(Constants.Preference.KEY_APPLICATION_PACKAGES)
                        preferences.putString(Constants.Preference.KEY_APPLICATION_PACKAGES, stringExtra)
                    }

                    preferences.commit()
                }
            }
        }
    }
}