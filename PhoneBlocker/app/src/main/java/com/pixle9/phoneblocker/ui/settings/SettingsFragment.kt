package com.pixle9.phoneblocker.ui.settings

import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.pixle9.phoneblocker.R

class SettingsFragment : PreferenceFragmentCompat() {

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // 无论结果如何都刷新状态显示
        updateRoleStatus()
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // ① 来电过滤默认应用 — 直接弹出系统角色授予对话框（Pixel/原生最可靠）
        findPreference<Preference>("open_call_screening")?.setOnPreferenceClickListener {
            requestScreeningRole()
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

    override fun onResume() {
        super.onResume()
        updateRoleStatus()
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = requireContext().getSystemService(RoleManager::class.java)
            if (rm == null) {
                tryStart(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                return
            }
            if (rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                Toast.makeText(requireContext(), "已是来电过滤应用", Toast.LENGTH_SHORT).show()
                updateRoleStatus()
                return
            }
            // 弹出系统角色授予对话框；个别机型不支持则降级到默认应用设置页
            try {
                roleRequestLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
            } catch (e: Exception) {
                tryStart(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            }
        } else {
            tryStart(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        }
    }

    private fun updateRoleStatus() {
        val pref = findPreference<Preference>("role_status") ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = requireContext().getSystemService(RoleManager::class.java)
            val held = rm?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
            pref.summary = if (held)
                "✅ 来电过滤已授权 — 拦截服务正在运行"
            else
                "❌ 未授权 — 请完成下方「① 设置为来电过滤应用」"
        } else {
            pref.summary = "Android 9 及以下，请手动在「默认应用」中设置来电过滤"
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
