package com.pixle9.phoneblocker.ui.rules

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pixle9.phoneblocker.data.AppDatabase
import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.service.PhoneCallScreeningService
import kotlinx.coroutines.launch

class RulesViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).blockRuleDao()

    val rules = dao.getAllRules()

    fun addRule(rule: BlockRule) = viewModelScope.launch {
        dao.insert(rule)
        PhoneCallScreeningService.invalidateCache()
    }

    fun deleteRule(rule: BlockRule) = viewModelScope.launch {
        dao.delete(rule)
        PhoneCallScreeningService.invalidateCache()
    }

    fun toggleRule(rule: BlockRule) = viewModelScope.launch {
        dao.setEnabled(rule.id, !rule.enabled)
        PhoneCallScreeningService.invalidateCache()
    }
}
