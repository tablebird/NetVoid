package com.tb.netvoid.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.preference.PreferenceManager
import com.tb.netvoid.Constants
import com.tb.netvoid.R
import com.tb.netvoid.activity.MainActivity
import com.tb.netvoid.run.VpnRunnable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@SuppressLint("VpnServicePolicy")
class GateVpnService : VpnService() {

    companion object {
        val TAG = GateVpnService::class.simpleName
        const val NOTIFICATION_ID = 0xff
        val isServiceRunning = AtomicBoolean(false)
    }

    var vpnInterface: ParcelFileDescriptor? = null

    var executorService: ExecutorService? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        setupVpn()
        startRun()
        isServiceRunning.set(true)
        sendStateBroadcast()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (Constants.VPN_STOP_ACTION == action) {
            stopVpn()
            stopForeground()
            stopSelf()
            return START_NOT_STICKY
        }
        if (vpnInterface == null) {
            return START_NOT_STICKY
        }
        startNotification()
        return START_STICKY
    }

    private fun sendStateBroadcast() {
        val broadcastIntent = Intent(Constants.ACTION_VPN_STATE_CHANGED).apply {
            putExtra(Constants.EXTRA_VPN_STATE, isServiceRunning.get())
            setPackage(baseContext.packageName)
        }
        sendBroadcast(broadcastIntent)
    }

    fun startNotification() {
        val mainIntent = Intent(this, MainActivity::class.java)
        val pendingIntent =
            PendingIntent.getActivity(this, 0, mainIntent, PendingIntent.FLAG_IMMUTABLE)
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val importanceHigh = NotificationManager.IMPORTANCE_HIGH
        var notification: NotificationCompat.Builder
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val id = "gate_channel"
            val name = "gate"
            val desc = "vpn is running"
            val channel = NotificationChannel(id, name, importanceHigh)
            channel.description = desc
            channel.enableLights(true)
            channel.lightColor = Color.Red.toArgb()
            manager.createNotificationChannel(channel)
            notification = NotificationCompat.Builder(this, id)
        } else {
            notification = NotificationCompat.Builder(this)
        }
        notification.setAutoCancel(true)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setTicker(getString(R.string.notification_ticker))
            .setContentTitle(getString(R.string.notification_content_title))
            .setContentText(getString(R.string.notification_content_text))
            .setWhen(System.currentTimeMillis())
            .setContentIntent(pendingIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification.build(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification.build())
        }
    }

    fun setupVpn() {
        if (vpnInterface == null) {
            val builder = Builder()
            val preferences =
                PreferenceManager.getDefaultSharedPreferences(baseContext)
            preferences.getString(
                Constants.Preference.KEY_ADDRESS,
                Constants.VPN_ADDRESS
            )?.split("\n")?.forEach { address ->
                val cidr = address.split(Constants.INET_CIDR_SEPARATOR, limit = 2)
                builder.addAddress(cidr[0], cidr[1].toInt())
            }
            preferences.getString(
                Constants.Preference.KEY_ROUTES,
                Constants.VPN_ROUTE
            )?.split("\n")?.forEach { route ->
                val cidr = route.split(Constants.INET_CIDR_SEPARATOR, limit = 2)
                builder.addRoute(cidr[0], cidr[1].toInt())
            }
            preferences.getString(
                Constants.Preference.KEY_DNS_SERVERS,
                Constants.VPN_DNS
            )?.split("\n")?.forEach { dns ->
                builder.addDnsServer(dns)
            }
            val mode = preferences.getString(
                Constants.Preference.KEY_APPLICATION_MODE,
                Constants.APPLICATION_MODE_DISALLOWED
            )
            val isDisallowed = Constants.APPLICATION_MODE_DISALLOWED == mode
            if (preferences.getBoolean(Constants.Preference.KEY_APPLICATION_SELF, true)) {
                if (isDisallowed) {
                    builder.addDisallowedApplication(packageName)
                } else {
                    builder.addAllowedApplication(packageName)
                }
            }
            val packages = preferences.getStringSet(
                Constants.Preference.KEY_APPLICATION_PACKAGES,
                emptySet<String>()
            )
            if (!packages.isNullOrEmpty()) {
                for (string in packages) {
                    if (isDisallowed) {
                        builder.addDisallowedApplication(string)
                    } else {
                        builder.addAllowedApplication(string)
                    }
                }
            }

            vpnInterface = builder.establish()
        }
    }

    fun startRun() {
        executorService = Executors.newFixedThreadPool(1)
        executorService?.run {
            submit(VpnRunnable(vpnInterface!!.fileDescriptor))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
        isServiceRunning.set(false)
        sendStateBroadcast()

        // Shutdown the executor service which is running the VPN thread
        executorService?.shutdownNow()
        executorService = null

        stopVpn()

        // Stop the foreground service and remove the notification
        stopForeground()
    }

    private fun stopVpn() {
        // Close the VPN interface
        try {
            vpnInterface?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to close VPN interface", e)
        }
        vpnInterface = null
    }

    private fun stopForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }


}