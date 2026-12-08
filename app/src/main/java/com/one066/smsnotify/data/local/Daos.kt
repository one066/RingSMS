package com.one066.smsnotify.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsRuleDao {
    @Query("SELECT COUNT(*) FROM sms_rules")
    suspend fun count(): Int

    @Query("SELECT * FROM sms_rules ORDER BY priority DESC, createdAt DESC")
    fun observeAll(): Flow<List<SmsRuleEntity>>

    @Query("SELECT * FROM sms_rules WHERE enabled = 1 ORDER BY priority DESC, createdAt DESC")
    suspend fun getEnabledRules(): List<SmsRuleEntity>

    @Query("SELECT * FROM sms_rules WHERE id = :id")
    suspend fun getById(id: Long): SmsRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: SmsRuleEntity): Long

    @Update
    suspend fun update(rule: SmsRuleEntity)

    @Delete
    suspend fun delete(rule: SmsRuleEntity)

    @Query("UPDATE sms_rules SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE sms_rules SET lastTriggeredAt = :timestamp WHERE id = :id")
    suspend fun updateLastTriggered(id: Long, timestamp: Long)
}

@Dao
interface NotificationChannelDao {
    @Query("SELECT * FROM notification_channels ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationChannelEntity>>

    @Query("SELECT * FROM notification_channels WHERE enabled = 1")
    suspend fun getEnabledChannels(): List<NotificationChannelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(channel: NotificationChannelEntity): Long

    @Delete
    suspend fun delete(channel: NotificationChannelEntity)

    @Query("UPDATE notification_channels SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)
}

@Dao
interface SmsLogDao {
    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC LIMIT 200")
    fun observeRecent(): Flow<List<SmsLogEntity>>

    @Insert
    suspend fun insert(log: SmsLogEntity): Long

    @Query("DELETE FROM sms_logs WHERE isTest = 1")
    suspend fun clearTestLogs()

    @Query("DELETE FROM sms_logs")
    suspend fun clearAll()
}
