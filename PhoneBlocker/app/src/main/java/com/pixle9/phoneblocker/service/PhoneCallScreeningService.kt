package com.pixle9.phoneblocker.service

import android.content.SharedPreferences
import android.telecom.Call
import android.telecom.CallScreeningService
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

    override fun onScreenCall(callDetails: Call.Details) {
        val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        val masterEnabled = prefs.getBoolean("master_enabled", true)

        if (!masterEnabled) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val rawNumber = callDetails.handle?.schemeSpecificPart ?: ""
        val phoneNumber = rawNumber.replace(" ", "").replace("-", "")

        scope.launch {
            val db = AppDatabase.getInstance(applicationContext)
            val rules = db.blockRuleDao().getEnabledRules()
            val inContacts = ContactsHelper.isInContacts(applicationContext, phoneNumber)
            val callerName = if (inContacts) ContactsHelper.getContactName(applicationContext, phoneNumber) else null

            val match = findMatchingRule(rules, phoneNumber, inContacts)

            if (match != null) {
                val response = buildResponse(match.blockAction)
                respondToCall(callDetails, response)

                db.blockLogDao().insert(
                    BlockLog(
                        phoneNumber = phoneNumber.ifEmpty { "未知号码" },
                        blockAction = match.blockAction,
                        matchedRuleName = match.name,
                        callerName = callerName
                    )
                )
            } else {
                respondToCall(callDetails, CallResponse.Builder().build())
            }
        }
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
