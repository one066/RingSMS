package com.one066.smsnotify.data.repository

import com.one066.smsnotify.data.local.NotificationChannelDao
import com.one066.smsnotify.data.local.NotificationChannelEntity
import com.one066.smsnotify.data.local.SmsLogDao
import com.one066.smsnotify.data.local.SmsLogEntity
import com.one066.smsnotify.data.local.SmsRuleDao
import com.one066.smsnotify.data.local.SmsRuleEntity
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.domain.model.SmsLog
import com.one066.smsnotify.domain.model.SmsRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SmsRepository(
    private val ruleDao: SmsRuleDao,
    private val channelDao: NotificationChannelDao,
    private val logDao: SmsLogDao
) {
    val rulesFlow: Flow<List<SmsRule>> = ruleDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val channelsFlow: Flow<List<NotificationChannelConfig>> = channelDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val logsFlow: Flow<List<SmsLog>> = logDao.observeRecent().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun getRuleCount(): Int = ruleDao.count()

    suspend fun getEnabledRules(): List<SmsRule> =
        ruleDao.getEnabledRules().map { it.toDomain() }

    suspend fun getRuleById(id: Long): SmsRule? =
        ruleDao.getById(id)?.toDomain()

    suspend fun saveRule(rule: SmsRule): Long =
        ruleDao.upsert(SmsRuleEntity.fromDomain(rule))

    suspend fun deleteRule(rule: SmsRule) {
        ruleDao.delete(SmsRuleEntity.fromDomain(rule))
    }

    suspend fun setRuleEnabled(id: Long, enabled: Boolean) {
        ruleDao.setEnabled(id, enabled)
    }

    suspend fun markRuleTriggered(id: Long, timestamp: Long = System.currentTimeMillis()) {
        ruleDao.updateLastTriggered(id, timestamp)
    }

    suspend fun getEnabledChannels(): List<NotificationChannelConfig> =
        channelDao.getEnabledChannels().map { it.toDomain() }

    suspend fun saveChannel(config: NotificationChannelConfig): Long =
        channelDao.upsert(NotificationChannelEntity.fromDomain(config))

    suspend fun deleteChannel(config: NotificationChannelConfig) {
        channelDao.delete(NotificationChannelEntity.fromDomain(config))
    }

    suspend fun setChannelEnabled(id: Long, enabled: Boolean) {
        channelDao.setEnabled(id, enabled)
    }

    suspend fun addLog(log: SmsLog): Long =
        logDao.insert(SmsLogEntity.fromDomain(log))

    suspend fun clearTestLogs() {
        logDao.clearTestLogs()
    }

    suspend fun clearLogs() {
        logDao.clearAll()
    }
}
