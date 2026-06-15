package com.pixle9.phoneblocker.util

import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.data.RuleType

object RulesMatcher {
    fun findMatch(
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
}
