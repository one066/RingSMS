package com.one066.smsnotify.service

import android.content.Context
import androidx.core.content.ContextCompat
import com.one066.smsnotify.data.local.AppDiagnosticLogger
import com.one066.smsnotify.data.local.SettingsStore
import com.one066.smsnotify.domain.channel.ChannelDispatchResult
import com.one066.smsnotify.domain.channel.NotificationChannelHandler
import com.one066.smsnotify.domain.engine.RegexMatchResult
import com.one066.smsnotify.domain.engine.TemplateRenderer
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.SmsRule
import kotlinx.coroutines.flow.first

class LocalAudioChannelHandler(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val diagnosticLogger: AppDiagnosticLogger
) : NotificationChannelHandler {

    override val id: String = "local_audio"
    override val displayName: String = "本地音乐提醒"

    override suspend fun dispatch(
        sms: IncomingSms,
        match: RegexMatchResult,
        rule: SmsRule
    ): ChannelDispatchResult {
        if (!rule.playAudio) {
            return ChannelDispatchResult(
                channelName = displayName,
                success = true,
                detail = "未开启响铃"
            )
        }

        val displayBody = if (rule.alertTemplate.isNotBlank()) {
            TemplateRenderer.render(
                template = rule.alertTemplate,
                ruleName = rule.name,
                sms = sms,
                groups = match.captureGroups,
                variableNames = rule.variableNames
            )
        } else {
            sms.body
        }

        val hideOnLockScreen = settingsStore.hideLockScreenDetails.first()
        val intent = AlarmPlaybackService.createStartIntent(
            context = context,
            rule = rule,
            sender = sms.sender,
            body = displayBody,
            hideOnLockScreen = hideOnLockScreen
        )
        ContextCompat.startForegroundService(context, intent)
        diagnosticLogger.log("Audio", "已启动本地响铃[${rule.audioTitle}] stream=${rule.audioStreamType}")
        return ChannelDispatchResult(
            channelName = "本地响铃",
            success = true,
            detail = "已响铃（${rule.audioTitle}）"
        )
    }
}
