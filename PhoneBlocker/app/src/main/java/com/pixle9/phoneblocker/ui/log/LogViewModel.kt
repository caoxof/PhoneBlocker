package com.pixle9.phoneblocker.ui.log

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pixle9.phoneblocker.data.AppDatabase
import kotlinx.coroutines.launch

class LogViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).blockLogDao()

    val logs = dao.getRecentLogs()
    val totalCount = dao.getTotalBlockCount()

    fun clearOldLogs() = viewModelScope.launch {
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        dao.deleteOlderThan(thirtyDaysAgo)
    }
}
