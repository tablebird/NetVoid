package com.tb.netvoid.utils

import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader

object PingUtils {
    fun runPing(host: String) {
        try {
            // -c 4: 发送 4 个包
            // -i 0.2: 间隔 0.2 秒
            val process = Runtime.getRuntime().exec("/system/bin/ping -c 4 $host")
            val reader = BufferedReader(InputStreamReader(process.getInputStream()))
            var line: String?
            while ((reader.readLine().also { line = it }) != null) {
                Log.d("Ping", line!!)
            }
            process.waitFor()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
