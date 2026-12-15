package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InvictoDao {

    @Query("SELECT * FROM shield_config WHERE id = 1")
    fun observeConfig(): Flow<ShieldConfigEntity?>

    @Query("SELECT * FROM shield_config WHERE id = 1")
    suspend fun getConfigOnce(): ShieldConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: ShieldConfigEntity)

    @Query("SELECT * FROM day_records ORDER BY epochDay DESC")
    fun observeAllDayRecords(): Flow<List<DayRecordEntity>>

    @Query("SELECT * FROM day_records WHERE epochDay = :epochDay")
    suspend fun getDayRecord(epochDay: Long): DayRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayRecord(record: DayRecordEntity)

    @Query("DELETE FROM day_records WHERE epochDay = :epochDay")
    suspend fun deleteDayRecord(epochDay: Long)

    @Query("SELECT * FROM blocked_rules ORDER BY createdAt DESC")
    fun observeBlockedRules(): Flow<List<BlockedRuleEntity>>

    @Query("UPDATE blocked_rules SET isEnabled = :enabled WHERE id = :id")
    suspend fun setRuleEnabled(id: Long, enabled: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: BlockedRuleEntity)

    @Query("DELETE FROM blocked_rules WHERE id = :id")
    suspend fun deleteRuleById(id: Long)

    @Query("SELECT * FROM blocked_attempts ORDER BY timestamp DESC LIMIT 50")
    fun observeRecentAttempts(): Flow<List<BlockedAttemptEntity>>

    @Query("SELECT COUNT(*) FROM blocked_attempts")
    fun observeTotalAttemptsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_attempts WHERE timestamp >= :sinceMillis")
    fun observeAttemptsSince(sinceMillis: Long): Flow<Int>

    @Insert
    suspend fun insertAttempt(attempt: BlockedAttemptEntity)

    @Query("DELETE FROM blocked_attempts")
    suspend fun clearAttempts()
}
