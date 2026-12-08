package com.one066.smsnotify.domain.model

enum class AudioStreamType(val label: String) {
    ALARM("闹钟通道（可突破静音）"),
    MEDIA("媒体通道（跟随媒体音量）")
}

enum class ChannelType(val label: String, val shortDesc: String) {
    DINGTALK("钉钉群机器人", "Webhook + 可选 HmacSHA256 加签"),
    WECOM("企业微信机器人", "微信内直接接收，Webhook 直连"),
    WXPUSHER("WxPusher 微信推送", "个人微信/公众号接收，填 AppToken + UID"),
    WEBHOOK("自定义 Webhook", "通用 HTTP POST JSON 模板，可接自建服务")
}

data class NotificationChannelConfig(
    val id: Long = 0,
    val name: String,
    val type: ChannelType,
    val enabled: Boolean = true,
    val webhookUrl: String = "",
    val secretOrToken: String = "",
    val targetUid: String = "",
    val messageTemplate: String = "【短信提醒】规则：{{rule}}\n发件人：{{sender}}\n内容：{{alert}}\n时间：{{time}}",
    val createdAt: Long = System.currentTimeMillis()
)

data class SmsRule(
    val id: Long = 0,
    val name: String,
    val enabled: Boolean = true,
    val senderPattern: String = "",
    val bodyPattern: String = "",
    val excludePattern: String = "",
    val ignoreCase: Boolean = true,
    val stopOnMatch: Boolean = true,
    val priority: Int = 0,
    val cooldownSeconds: Int = 30,
    val playAudio: Boolean = true,
    val audioUri: String = "",
    val audioTitle: String = "系统默认闹钟铃声",
    val loopAudio: Boolean = true,
    val audioStreamType: AudioStreamType = AudioStreamType.ALARM,
    val alertTemplate: String = "",
    val variableNames: List<String> = emptyList(),
    val channelIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastTriggeredAt: Long = 0L
)

data class IncomingSms(
    val sender: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SmsLog(
    val id: Long = 0,
    val ruleId: Long,
    val ruleName: String,
    val sender: String,
    val body: String,
    val matchedGroups: String = "",
    val actionSummary: String,
    val success: Boolean = true,
    val isTest: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
