package com.pixle9.phoneblocker.ui

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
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
import com.pixle9.phoneblocker.service.PhoneCallScreeningService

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
        val telecom = getSystemService(TelecomManager::class.java) ?: return
        val myComponent = ComponentName(this, PhoneCallScreeningService::class.java)
        val currentScreener = telecom.defaultDialerPackage
        // 提示用户在系统设置里授权此App为来电过滤服务
        // 不同厂商ROM路径略有不同，这里给出通用提示
        if (currentScreener != packageName) {
            Toast.makeText(
                this,
                "请到「设置 > 应用 > 默认应用 > 来电过滤」选择「电话拦截」",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
