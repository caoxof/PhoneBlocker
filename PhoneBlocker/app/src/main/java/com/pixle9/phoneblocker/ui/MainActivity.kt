package com.pixle9.phoneblocker.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.pixle9.phoneblocker.R
import com.pixle9.phoneblocker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_CALL_LOG
    )

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.filterValues { !it }.keys
        if (denied.isNotEmpty()) {
            Toast.makeText(this, "部分权限被拒绝，拦截功能可能受限", Toast.LENGTH_LONG).show()
        }
    }

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "来电过滤服务已授权，拦截功能生效", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "未授权来电过滤角色，请前往「设置→默认应用→来电过滤」手动选择「电话拦截」", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 强制浅色模式：未适配深色主题，避免 DayNight 导致颜色错乱
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNav.setupWithNavController(navController)

        // 三个一级页面均为顶层目的地，标题随页签切换，不显示返回箭头
        val appBarConfig = AppBarConfiguration(
            setOf(R.id.rulesFragment, R.id.logFragment, R.id.settingsFragment)
        )
        binding.toolbar.setupWithNavController(navController, appBarConfig)

        checkAndRequestPermissions()
        checkScreeningServiceStatus()
    }

    private fun checkAndRequestPermissions() {
        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun checkScreeningServiceStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // API 29+: use RoleManager to request ROLE_CALL_SCREENING via system dialog
            val roleManager = getSystemService(RoleManager::class.java) ?: return
            if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                roleRequestLauncher.launch(intent)
            }
        } else {
            // API 26-28: no RoleManager, guide user to settings manually
            val telecom = getSystemService(TelecomManager::class.java) ?: return
            if (telecom.defaultDialerPackage != packageName) {
                Toast.makeText(
                    this,
                    "请到「设置 > 应用 > 默认应用 > 来电过滤」选择「电话拦截」",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
