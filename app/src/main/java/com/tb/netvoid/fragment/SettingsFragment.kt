package com.tb.netvoid.fragment

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.EditTextPreference
import androidx.preference.MultiSelectListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.tb.netvoid.Constants
import com.tb.netvoid.R
import com.tb.netvoid.utils.InetAddressUtils

class SettingsFragment: PreferenceFragmentCompat() {

    lateinit var bootStartupResultLauncher: ActivityResultLauncher<Intent>

    lateinit var bootStartUpPreference: SwitchPreferenceCompat


    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bootStartUpPreference = findPreference(Constants.Preference.KEY_BOOT_STARTUP)!!

        bootStartupResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            bootStartUpPreference.isEnabled = true
            bootStartUpPreference.isChecked = result.resultCode == RESULT_OK
        }

        findPreference<EditTextPreference>(Constants.Preference.KEY_ROUTES)
            ?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, newValue ->
            for (item in newValue.toString().split("\n")) {
                val isIpValid = InetAddressUtils.isValidCidrApi(item)
                if (!isIpValid) {
                    Toast.makeText(requireContext(),
                        R.string.please_input_cidr, Toast.LENGTH_SHORT).show()
                    return@OnPreferenceChangeListener false
                }
            }

            return@OnPreferenceChangeListener true
        }
        findPreference<EditTextPreference>(Constants.Preference.KEY_ADDRESS)
            ?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, newValue ->
            for (item in newValue.toString().split("\n")) {
                val isIpValid = InetAddressUtils.isValidCidrApi(item)
                if (!isIpValid) {
                    Toast.makeText(requireContext(),
                        R.string.please_input_cidr, Toast.LENGTH_SHORT).show()
                    return@OnPreferenceChangeListener false
                }
            }
            return@OnPreferenceChangeListener true
        }
        findPreference<EditTextPreference>(Constants.Preference.KEY_DNS_SERVERS)
            ?.onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, newValue ->
            for (item in newValue.toString().split("\n")) {
                val isIpValid = InetAddressUtils.isValidAddressApi(item)
                if (!isIpValid) {
                    Toast.makeText(requireContext(),
                        R.string.please_input_address, Toast.LENGTH_SHORT).show()
                    return@OnPreferenceChangeListener false
                }
            }
            return@OnPreferenceChangeListener true
        }
        val packageManager = requireContext().packageManager
        val installedPackages = packageManager.getInstalledPackages(PackageManager.GET_META_DATA)
        val packageNameList = installedPackages.map { it.packageName }.filter { it != requireContext().packageName }.toTypedArray()
        findPreference<MultiSelectListPreference>(Constants.Preference.KEY_APPLICATION_PACKAGES)?.run {
            entries = packageNameList
            entryValues = packageNameList
            summaryProvider = Preference.SummaryProvider<MultiSelectListPreference> { preference ->
                val values = preference.values
                if (values.isEmpty()) {
                    return@SummaryProvider getString(R.string.none)
                }
                return@SummaryProvider values.joinToString()
            }
        }
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        val key = preference.key
        if (key == Constants.Preference.KEY_BOOT_STARTUP) {
            val bootStartupPreference = preference as SwitchPreferenceCompat
            val bootStartup = bootStartupPreference.isChecked
            if (!bootStartup) {
                return false
            }
            val prepare = VpnService.prepare(requireContext())
            if (prepare != null) {
                bootStartupPreference.isEnabled = false
                bootStartupResultLauncher.launch(prepare)
                return true
            }
        }
        return super.onPreferenceTreeClick(preference)
    }
}