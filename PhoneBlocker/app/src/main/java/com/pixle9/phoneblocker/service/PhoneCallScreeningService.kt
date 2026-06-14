package com.pixle9.phoneblocker.service

import android.content.SharedPreferences
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import androidx.preference.PreferenceManager
import com.pixle9.phoneblocker.data.AppDatabase
import com.pixle9.phoneblocker.data.BlockAction
import com.pixle9.phoneblocker.data.BlockLog
import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.data.RuleType
import com.pixle9.phoneblocker.util.ContactsHelper
import com.pixle9.phoneblocker.util.TimeHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PhoneCallScreeningService : CallScreeningService() {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    companion object {
        private const val TAG = "PhoneBlocker"

        // 内存规则缓存：避免每通来电都查 DB，减少超时风险
        @Volatile private var cachedRules: List<BlockRule> = emptyList()
        @Volatile private var cacheTimestamp: Long = 0L
        private const val CACHE_TTL_MS = 60_000L

        /** 规则变更时由 RulesViewModel 调用，使缓存立即失效 */
        fun invalidateCache() {
            cacheTimestamp = 0L
            Log.d(TAG, "Rule cache invalidated")
        }
    }

    override fun onScreenCall(callDetails: Call.Details) {
        Log.d(TAG, "onScreenCall triggered: handle=${callDetails.handle}")

        val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        if (!prefs.getBoolean("master_enabled", true)) {
            Log.d(TAG, "Master switch off, allowing call")
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val rawNumber = callDetails.handle?.schemeSpecificPart ?: ""
        val phoneNumber = rawNumber.replace(" ", "").replace("-", "")
        Log.d(TAG, "Screening number: '$phoneNumber'")

        scope.launch {
            // try-finally 保证 respondToCall 必被调用，否则 Android 框架超时后放行
            var responded = false
            try {
                val rules = getOrRefreshRules()
                Log.d(TAG, "Rules loaded: ${rules.size}")

                val callerName = ContactsHelper.lookupContactName(applicationContext, phoneNumber)
                val inContacts = callerName != null
                Log.d(TAG, "inContacts=$inContacts, callerName=$callerName")

                val match = findMatchingRule(rules, phoneNumber, inContacts)
                Log.d(TAG, "Matched rule: ${match?.name ?: "none"}")

                if (match != null) {
                    respondToCall(callDetails, buildResponse(match.blockAction))
                    responded = true
                    Log.d(TAG, "Call blocked: action=${match.blockAction}")

                    AppDatabase.getInstance(applicationContext).blockLogDao().insert(
                        BlockLog(
                            phoneNumber = phoneNumber.ifEmpty { "未知号码" },
                            blockAction = match.blockAction,
                            matchedRuleName = match.name,
                            callerName = callerName
                        )
                    )
                } else {
                    respondToCall(callDetails, CallResponse.Builder().build())
                    responded = true
                    Log.d(TAG, "Call allowed")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in screening, allowing call", e)
            } finally {
                // 兜底：确保无论如何都回调，防止来电被永久卡住
                if (!responded) {
                    respondToCall(callDetails, CallResponse.Builder().build())
                }
            }
        }
    }

    private suspend fun getOrRefreshRules(): List<BlockRule> {
        val now = System.currentTimeMillis()
        if (now - cacheTimestamp > CACHE_TTL_MS || cachedRules.isEmpty()) {
            val fresh = AppDatabase.getInstance(applicationContext)
                .blockRuleDao()
                .getEnabledRules()
            cachedRules = fresh
            cacheTimestamp = now
            Log.d(TAG, "Cache refreshed: ${fresh.size} rules")
        }
        return cachedRules
    }

    private fun findMatchingRule(
        rules: List<BlockRule>,
        phoneNumber: String,
        inContacts: Boolean
    ): BlockRule? {
        for (rule in rules) {
            when (rule.ruleType) {
                RuleType.UNKNOWN_CALLER -> {
                    if (!inContacts) return rule
                }
                RuleType.PREFIX -> {
                    val prefix = rule.numberPrefix ?: continue
                    if (phoneNumber.startsWith(prefix)) return rule
                }
                RuleType.TIME_RANGE -> {
                    val start = rule.timeStart ?: continue
                    val end = rule.timeEnd ?: continue
                    if (!inContacts && TimeHelper.isNowInRange(start, end)) return rule
                }
                RuleType.PREFIX_AND_TIME -> {
                    val prefix = rule.numberPrefix ?: continue
                    val start = rule.timeStart ?: continue
                    val end = rule.timeEnd ?: continue
                    if (phoneNumber.startsWith(prefix) && TimeHelper.isNowInRange(start, end)) return rule
                }
            }
        }
        return null
    }

    private fun buildResponse(action: BlockAction): CallResponse {
        return when (action) {
            BlockAction.REJECT -> CallResponse.Builder()
                .setRejectCall(true)
                .setDisallowCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build()

            BlockAction.SILENCE -> CallResponse.Builder()
                .setRejectCall(false)
                .setDisallowCall(false)
                .setSilenceCall(true)
                .setSkipNotification(false)
                .build()

            BlockAction.SKIP_NOTIFICATION -> CallResponse.Builder()
                .setRejectCall(true)
                .setDisallowCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(true)
                .build()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
