package com.one066.smsnotify.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.one066.smsnotify.domain.model.AudioStreamType
import com.one066.smsnotify.domain.model.ChannelType
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.domain.model.SmsLog
import com.one066.smsnotify.domain.model.SmsRule

@Entity(tableName = "sms_rules")
data class SmsRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val enabled: Boolean,
    val senderPattern: String,
    val bodyPattern: String,
    val excludePattern: String,
    val ignoreCase: Boolean,
    val stopOnMatch: Boolean,
    val priority: Int,
    val cooldownSeconds: Int,
    val playAudio: Boolean = true,
    val audioUri: String,
    val audioTitle: String,
    val loopAudio: Boolean,
    val audioStreamType: String,
    val alertTemplate: String = "",
    val variableNamesCsv: String = "",
    val channelIdsCsv: String = "",
    val createdAt: Long,
    val lastTriggeredAt: Long
) {
    fun toDomain() = SmsRule(
        id = id,
        name = name,
        enabled = enabled,
        senderPattern = senderPattern,
        bodyPattern = bodyPattern,
        excludePattern = excludePattern,
        ignoreCase = ignoreCase,
        stopOnMatch = stopOnMatch,
        priority = priority,
        cooldownSeconds = cooldownSeconds,
        playAudio = playAudio,
        audioUri = audioUri,
        audioTitle = audioTitle,
        loopAudio = loopAudio,
        audioStreamType = runCatching { AudioStreamType.valueOf(audioStreamType) }
            .getOrDefault(AudioStreamType.ALARM),
        alertTemplate = alertTemplate,
        variableNames = variableNamesCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        channelIds = channelIdsCsv.split(",")
            .mapNotNull { it.trim().toLongOrNull() },
        createdAt = createdAt,
        lastTriggeredAt = lastTriggeredAt
    )

    companion object {
        fun fromDomain(rule: SmsRule) = SmsRuleEntity(
            id = rule.id,
            name = rule.name,
            enabled = rule.enabled,
            senderPattern = rule.senderPattern,
            bodyPattern = rule.bodyPattern,
            excludePattern = rule.excludePattern,
            ignoreCase = rule.ignoreCase,
            stopOnMatch = rule.stopOnMatch,
            priority = rule.priority,
            cooldownSeconds = rule.cooldownSeconds,
            playAudio = rule.playAudio,
            audioUri = rule.audioUri,
            audioTitle = rule.audioTitle,
            loopAudio = rule.loopAudio,
            audioStreamType = rule.audioStreamType.name,
            alertTemplate = rule.alertTemplate,
            variableNamesCsv = rule.variableNames.joinToString(","),
            channelIdsCsv = rule.channelIds.joinToString(","),
            createdAt = rule.createdAt,
            lastTriggeredAt = rule.lastTriggeredAt
        )
    }
}

@Entity(tableName = "notification_channels")
data class NotificationChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val enabled: Boolean,
    val webhookUrl: String,
    val secretOrToken: String,
    val targetUid: String,
    val messageTemplate: String,
    val createdAt: Long
) {
    fun toDomain() = NotificationChannelConfig(
        id = id,
        name = name,
        type = runCatching { ChannelType.valueOf(type) }.getOrDefault(ChannelType.WEBHOOK),
        enabled = enabled,
        webhookUrl = webhookUrl,
        secretOrToken = secretOrToken,
        targetUid = targetUid,
        messageTemplate = messageTemplate,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(config: NotificationChannelConfig) = NotificationChannelEntity(
            id = config.id,
            name = config.name,
            type = config.type.name,
            enabled = config.enabled,
            webhookUrl = config.webhookUrl,
            secretOrToken = config.secretOrToken,
            targetUid = config.targetUid,
            messageTemplate = config.messageTemplate,
            createdAt = config.createdAt
        )
    }
}

@Entity(tableName = "sms_logs")
data class SmsLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleId: Long,
    val ruleName: String,
    val sender: String,
    val body: String,
    val matchedGroups: String,
    val actionSummary: String,
    val success: Boolean,
    val isTest: Boolean = false,
    val timestamp: Long
) {
    fun toDomain() = SmsLog(
        id = id,
        ruleId = ruleId,
        ruleName = ruleName,
        sender = sender,
        body = body,
        matchedGroups = matchedGroups,
        actionSummary = actionSummary,
        success = success,
        isTest = isTest,
        timestamp = timestamp
    )

    companion object {
        fun fromDomain(log: SmsLog) = SmsLogEntity(
            id = log.id,
            ruleId = log.ruleId,
            ruleName = log.ruleName,
            sender = log.sender,
            body = log.body,
            matchedGroups = log.matchedGroups,
            actionSummary = log.actionSummary,
            success = log.success,
            isTest = log.isTest,
            timestamp = log.timestamp
        )
    }
}
