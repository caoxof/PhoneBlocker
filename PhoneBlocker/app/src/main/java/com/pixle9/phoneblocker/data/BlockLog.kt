package com.pixle9.phoneblocker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "block_logs")
data class BlockLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String,
    val blockedAt: Long = System.currentTimeMillis(),
    val blockAction: BlockAction,
    val matchedRuleName: String,
    val callerName: String? = null  // null = 陌生号码
)
