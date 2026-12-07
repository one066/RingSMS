package com.one066.smsnotify.service

import com.one066.smsnotify.data.local.AppDiagnosticLogger
import com.one066.smsnotify.data.local.SettingsStore
import com.one066.smsnotify.data.repository.SmsRepository
import com.one066.smsnotify.domain.channel.NotificationChannelHandler
import com.one066.smsnotify.domain.engine.RegexMatcher
import com.one066.smsnotify.domain.engine.SmsDeduplicator
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.SmsLog
import kotlinx.coroutines.flow.first

class ActionDispatcher(
    private val repository: SmsRepository,
    private val settingsStore: SettingsStore,
    private val diagnosticLogger: AppDiagnosticLogger,
    private val channels: List<NotificationChannelHandler>
) {
    suspend fun processIncomingSms(sms: IncomingSms, bypassDeduplication: Boolean = false) {
        if (!settingsStore.isServiceEnabled.first()) {
            diagnosticLogger.log("Dispatcher", "监听总开关已关闭，跳过短信 sender=${sms.sender}")
            return
        }
        if (!bypassDeduplication && SmsDeduplicator.isDuplicate(sms)) {
            diagnosticLogger.log("Dispatcher", "5秒内重复短信已去重 sender=${sms.sender}")
            return
        }

        val enabledRules = repository.getEnabledRules()
        diagnosticLogger.log("Dispatcher", "收到短信 sender=${sms.sender} len=${sms.body.length}，待匹配规则数=${enabledRules.size}")
        val now = System.currentTimeMillis()

        for (rule in enabledRules) {
            if (RegexMatcher.isCooldownActive(rule, now)) {
                diagnosticLogger.log("Rule", "规则[${rule.name}]处于防重复冷却中，跳过")
                continue
            }

            val matchResult = RegexMatcher.evaluate(rule, sms)
            if (!matchResult.isMatch) continue

            diagnosticLogger.log("Rule", "命中规则[${rule.name}] 提取变量数=${matchResult.captureGroups.size}")

            val results = channels.map { handler ->
                runCatching { handler.dispatch(sms, matchResult, rule) }
                    .getOrElse { err ->
                        com.one066.smsnotify.domain.channel.ChannelDispatchResult(
                            channelName = handler.displayName,
                            success = false,
                            detail = err.message ?: "执行失败"
                        )
                    }
            }

            repository.markRuleTriggered(rule.id, now)
            repository.addLog(
                SmsLog(
                    ruleId = rule.id,
                    ruleName = rule.name,
                    sender = sms.sender,
                    body = sms.body,
                    matchedGroups = matchResult.captureGroups.joinToString(" | "),
                    actionSummary = results.joinToString("; ") { "${it.channelName}: ${it.detail}" },
                    success = results.all { it.success },
                    timestamp = now
                )
            )

            if (rule.stopOnMatch) break
        }
    }
}
