package com.pixle9.phoneblocker.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface BlockLogDao {
    @Query("SELECT * FROM block_logs ORDER BY blockedAt DESC LIMIT 500")
    fun getRecentLogs(): LiveData<List<BlockLog>>

    @Insert
    suspend fun insert(log: BlockLog)

    @Query("DELETE FROM block_logs WHERE blockedAt < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("SELECT COUNT(*) FROM block_logs")
    fun getTotalBlockCount(): LiveData<Int>
}
