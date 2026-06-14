package com.pixle9.phoneblocker.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.pixle9.phoneblocker.R

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // ① 来电过滤默认应用
        findPreference<Preference>("open_call_screening")?.setOnPreferenceClickListener {
            tryStart(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            true
        }

        // ② 应用权限
        findPreference<Preference>("open_app_permissions")?.setOnPreferenceClickListener {
            tryStart(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", requireContext().packageName, null)
            })
            true
        }

        // ③ 自启动 — 各厂商页面不同，跳到应用详情让用户自行找
        findPreference<Preference>("open_autostart")?.setOnPreferenceClickListener {
            // 尝试 MIUI 自启动专属页面，失败则跳应用详情
            val miuiIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                putExtra("extra_pkgname", requireContext().packageName)
            }
            if (!tryStart(miuiIntent)) {
                tryStart(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                })
            }
            true
        }

        // ④ 电池优化
        findPreference<Preference>("open_battery")?.setOnPreferenceClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                tryStart(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                })
            }
            true
        }

        // ⑤ 最近任务（无法直接跳转，提示用户手动操作）
        findPreference<Preference>("open_notification")?.setOnPreferenceClickListener {
            true
        }
    }

    private fun tryStart(intent: Intent): Boolean {
        return try {
            startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
