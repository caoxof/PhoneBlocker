package com.pixle9.phoneblocker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RuleType {
    UNKNOWN_CALLER,   // 非通讯录号码
    PREFIX,           // 特定号段前缀
    TIME_RANGE,       // 特定时段
    PREFIX_AND_TIME   // 号段+时段组合
}

enum class BlockAction {
    REJECT,           // 直接挂断
    SILENCE,          // 静音振铃（不挂断）
    SKIP_NOTIFICATION // 拒绝且不显示通知
}

@Entity(tableName = "block_rules")
data class BlockRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val enabled: Boolean = true,
    val ruleType: RuleType,
    val blockAction: BlockAction = BlockAction.REJECT,

    // 号段前缀规则（RuleType.PREFIX / PREFIX_AND_TIME）
    val numberPrefix: String? = null,

    // 时段规则（RuleType.TIME_RANGE / PREFIX_AND_TIME）
    // 格式: "HH:mm" 24小时制
    val timeStart: String? = null,  // 例: "22:00"
    val timeEnd: String? = null,    // 例: "08:00"

    val createdAt: Long = System.currentTimeMillis()
)
