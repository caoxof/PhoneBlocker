package com.pixle9.phoneblocker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.preference.PreferenceManager
import com.pixle9.phoneblocker.data.AppDatabase
import com.pixle9.phoneblocker.data.BlockAction
import com.pixle9.phoneblocker.data.BlockLog
import com.pixle9.phoneblocker.util.ContactsHelper
import com.pixle9.phoneblocker.util.RulesMatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Backup call-blocking receiver for cases where CallScreeningService role is not held.
 * Listens for PHONE_STATE_CHANGED and calls TelecomManager.endCall() on rule matches.
 * Requires ANSWER_PHONE_CALLS (API 28+) and READ_CALL_LOG (for number on API 29+).
 */
class IncomingCallReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "PhoneBlocker"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        if (state != TelephonyManager.EXTRA_STATE_RINGING) return

        @Suppress("DEPRECATION")
        val rawNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: ""
        val phoneNumber = rawNumber.replace(" ", "").replace("-", "")
        Log.d(TAG, "IncomingCallReceiver: ringing, number='$phoneNumber'")

        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        if (!prefs.getBoolean("master_enabled", true)) {
            Log.d(TAG, "IncomingCallReceiver: master switch off, skipping")
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val rules = db.blockRuleDao().getEnabledRules()
                val callerName = ContactsHelper.lookupContactName(context, phoneNumber)
                val inContacts = callerName != null

                val match = RulesMatcher.findMatch(rules, phoneNumber, inContacts)
                Log.d(TAG, "IncomingCallReceiver: matched rule=${match?.name ?: "none"}")

                if (match != null && match.blockAction != BlockAction.SILENCE) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val telecom = context.getSystemService(TelecomManager::class.java)
                        @Suppress("DEPRECATION")
                        telecom?.endCall()
                        Log.d(TAG, "IncomingCallReceiver: endCall() invoked, action=${match.blockAction}")
                    }

                    db.blockLogDao().insert(
                        BlockLog(
                            phoneNumber = phoneNumber.ifEmpty { "未知号码" },
                            blockAction = match.blockAction,
                            matchedRuleName = match.name,
                            callerName = callerName
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "IncomingCallReceiver error", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
