package com.one066.smsnotify.domain.channel

import com.one066.smsnotify.domain.engine.RegexMatchResult
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.SmsRule

data class ChannelDispatchResult(
    val channelName: String,
    val success: Boolean,
    val detail: String
)

/**
 * Extension point for notification channels (Local Audio, DingTalk, WeChat, Webhook, etc.).
 */
interface NotificationChannelHandler {
    val id: String
    val displayName: String

    suspend fun dispatch(
        sms: IncomingSms,
        match: RegexMatchResult,
        rule: SmsRule
    ): ChannelDispatchResult
}
