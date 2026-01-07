package com.tb.netvoid.activity

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.tb.netvoid.helper.ByteStatisticsHelper
import com.tb.netvoid.Constants
import com.tb.netvoid.R
import com.tb.netvoid.ext.startGateVpn
import com.tb.netvoid.ext.stopGateVpn
import com.tb.netvoid.helper.PacketLogHelper
import com.tb.netvoid.service.GateVpnService
import com.tb.netvoid.utils.ByteFormatUtils

class MainActivity : AppCompatActivity() {

    companion object {
        const val TAG = "MainActivity"
    }

    var startStopButton: Button? = null
    var statByteText: TextView? = null
    var logText: TextView? = null
    lateinit var resultLauncher: ActivityResultLauncher<Intent>

    private val mVpnStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Constants.ACTION_VPN_STATE_CHANGED) {
                startStopButton?.isEnabled = true
                refreshStartStopButton()
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        startStopButton = findViewById(R.id.start_stop)
        startStopButton?.setOnClickListener {
            switchService()
        }

        statByteText = findViewById(R.id.stat_byte_text)

        logText = findViewById(R.id.packed_log_text)

        resultLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    startService()
                }
            }


        registerVpnStateChange()
        Handler(Looper.getMainLooper()).post(UpdateRunnable())
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun registerVpnStateChange() {
        val filter = IntentFilter(Constants.ACTION_VPN_STATE_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(mVpnStateReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(mVpnStateReceiver, filter)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_activity_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(mVpnStateReceiver)
    }

    fun switchService() {
        if (GateVpnService.isServiceRunning.get()) {
            stopService()
        } else {
            val prepare = VpnService.prepare(this)

            if (prepare != null) {
                resultLauncher.launch(prepare)
            } else {
                startService()
            }
        }
    }


    override fun onResume() {
        super.onResume()
        refreshStartStopButton()
    }

    fun startService() {
        startStopButton?.isEnabled = false
        startGateVpn()
    }

    fun stopService() {
        startStopButton?.isEnabled = false
        stopGateVpn()
    }

    fun refreshStartStopButton() {
        if (GateVpnService.isServiceRunning.get()) {
            startStopButton?.setText(R.string.stop_vpn)
        } else {
            startStopButton?.setText(R.string.start_vpn)
        }
    }

    inner class UpdateRunnable : Runnable {
        override fun run() {
            val upByte = ByteStatisticsHelper.getUpByte()
            statByteText?.text =
                getString(R.string.stat_byte_format, ByteFormatUtils.parseByte(upByte))

            PacketLogHelper.getPackets().map { it.toString() }.toList()
                .joinToString(separator = "\n").also { logText?.text = it }

            Handler(Looper.getMainLooper()).postDelayed(this, 100)
        }

    }
}