package com.one066.smsnotify.domain.engine

import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.SmsRule
import java.util.concurrent.ConcurrentHashMap

data class RegexMatchResult(
    val isMatch: Boolean,
    val senderMatchRange: IntRange? = null,
    val bodyMatchRange: IntRange? = null,
    val captureGroups: List<String> = emptyList(),
    val errorMessage: String? = null,
    val failureReason: String? = null
)

object RegexMatcher {

    fun evaluate(rule: SmsRule, sms: IncomingSms): RegexMatchResult {
        if (rule.senderPattern.isBlank() && rule.bodyPattern.isBlank()) {
            return RegexMatchResult(isMatch = false, errorMessage = "发件人和正文正则不能同时为空")
        }

        val options = if (rule.ignoreCase) setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        else setOf(RegexOption.DOT_MATCHES_ALL)

        return try {
            var senderRange: IntRange? = null
            if (rule.senderPattern.isNotBlank()) {
                val senderRegex = Regex(rule.senderPattern, options)
                val senderMatch = senderRegex.find(sms.sender)
                    ?: return RegexMatchResult(isMatch = false, failureReason = "发件人正则未匹配到号码「${sms.sender}」")
                senderRange = senderMatch.range
            }

            if (rule.excludePattern.isNotBlank()) {
                val excludeRegex = Regex(rule.excludePattern, options)
                if (excludeRegex.containsMatchIn(sms.body)) {
                    return RegexMatchResult(isMatch = false, failureReason = "命中了排除正则，该短信已被忽略")
                }
            }

            var bodyRange: IntRange? = null
            var groups: List<String> = emptyList()
            if (rule.bodyPattern.isNotBlank()) {
                val bodyRegex = Regex(rule.bodyPattern, options)
                val bodyMatch = bodyRegex.find(sms.body)
                    ?: return RegexMatchResult(isMatch = false, failureReason = "正文正则未在测试短信中找到匹配片段")
                bodyRange = bodyMatch.range
                groups = bodyMatch.groupValues.drop(1)
            }

            RegexMatchResult(
                isMatch = true,
                senderMatchRange = senderRange,
                bodyMatchRange = bodyRange,
                captureGroups = groups
            )
        } catch (e: Exception) {
            RegexMatchResult(
                isMatch = false,
                errorMessage = e.message ?: "正则表达式语法错误"
            )
        }
    }

    fun isCooldownActive(rule: SmsRule, now: Long = System.currentTimeMillis()): Boolean {
        if (rule.cooldownSeconds <= 0 || rule.lastTriggeredAt <= 0L) return false
        return (now - rule.lastTriggeredAt) < rule.cooldownSeconds * 1000L
    }
}

/**
 * Prevents duplicate triggers if multiple receivers (e.g. SMS_RECEIVED + NotificationListener)
 * deliver the same SMS within a short window.
 */
object SmsDeduplicator {
    private const val WINDOW_MS = 5_000L
    private val recentHashes = ConcurrentHashMap<Int, Long>()

    fun isDuplicate(sms: IncomingSms): Boolean {
        val now = System.currentTimeMillis()
        recentHashes.entries.removeIf { now - it.value > WINDOW_MS }
        val key = "${sms.sender}|${sms.body}".hashCode()
        val previous = recentHashes.putIfAbsent(key, now)
        return previous != null && (now - previous) <= WINDOW_MS
    }
}
