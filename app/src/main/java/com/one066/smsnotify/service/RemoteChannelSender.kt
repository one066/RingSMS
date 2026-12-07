package com.one066.smsnotify.service

import android.util.Base64
import com.one066.smsnotify.data.local.AppDiagnosticLogger
import com.one066.smsnotify.data.repository.SmsRepository
import com.one066.smsnotify.domain.channel.ChannelDispatchResult
import com.one066.smsnotify.domain.channel.NotificationChannelHandler
import com.one066.smsnotify.domain.engine.RegexMatchResult
import com.one066.smsnotify.domain.engine.TemplateRenderer
import com.one066.smsnotify.domain.model.ChannelType
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.domain.model.SmsRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class RemoteChannelSender(
    private val repository: SmsRepository,
    private val diagnosticLogger: AppDiagnosticLogger
) : NotificationChannelHandler {

    override val id: String = "remote_channels"
    override val displayName: String = "远程通知渠道"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val timeFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    override suspend fun dispatch(
        sms: IncomingSms,
        match: RegexMatchResult,
        rule: SmsRule
    ): ChannelDispatchResult {
        if (rule.channelIds.isEmpty()) {
            return ChannelDispatchResult(
                channelName = displayName,
                success = true,
                detail = "未绑定远程渠道"
            )
        }

        val targetIds = rule.channelIds.toSet()
        val channels = repository.getEnabledChannels().filter { it.id in targetIds }
        if (channels.isEmpty()) {
            return ChannelDispatchResult(
                channelName = displayName,
                success = true,
                detail = "绑定的远程渠道未启用"
            )
        }

        val results = channels.map { channel ->
            sendToChannel(channel, sms, match, rule)
        }

        val allOk = results.all { it.success }
        val summary = results.joinToString(" | ") { "${it.channelName}: ${it.detail}" }
        return ChannelDispatchResult(
            channelName = displayName,
            success = allOk,
            detail = summary
        )
    }

    suspend fun sendTest(channel: NotificationChannelConfig): ChannelDispatchResult {
        val sampleSms = IncomingSms(
            sender = "10690000",
            body = "【短信强提醒 RingSMS】这是一条渠道连通性测试消息。"
        )
        val sampleMatch = RegexMatchResult(
            isMatch = true,
            captureGroups = listOf("测试捕获组1")
        )
        val sampleRule = SmsRule(name = "渠道测试")
        return sendToChannel(channel, sampleSms, sampleMatch, sampleRule)
    }

    private suspend fun sendToChannel(
        channel: NotificationChannelConfig,
        sms: IncomingSms,
        match: RegexMatchResult,
        rule: SmsRule
    ): ChannelDispatchResult = withContext(Dispatchers.IO) {
        val ruleName = rule.name
        val alertText = if (rule.alertTemplate.isNotBlank()) {
            TemplateRenderer.render(
                template = rule.alertTemplate,
                ruleName = ruleName,
                sms = sms,
                groups = match.captureGroups,
                variableNames = rule.variableNames
            )
        } else {
            ""
        }
        runCatching {
            val renderedText = TemplateRenderer.render(
                template = channel.messageTemplate,
                ruleName = ruleName,
                sms = sms,
                groups = match.captureGroups,
                variableNames = rule.variableNames,
                alertText = alertText,
                escapeForJson = false
            )

            val (targetUrl, payloadJson) = when (channel.type) {
                ChannelType.DINGTALK -> {
                    val url = signDingTalkUrl(channel.webhookUrl.trim(), channel.secretOrToken.trim())
                    val body = buildJsonObject {
                        put("msgtype", "text")
                        put("text", buildJsonObject {
                            put("content", renderedText)
                        })
                    }.toString()
                    url to body
                }

                ChannelType.WECOM -> {
                    val body = buildJsonObject {
                        put("msgtype", "text")
                        put("text", buildJsonObject {
                            put("content", renderedText)
                        })
                    }.toString()
                    channel.webhookUrl.trim() to body
                }

                ChannelType.WXPUSHER -> {
                    val url = channel.webhookUrl.trim().ifBlank {
                        "https://wxpusher.zjiecode.com/api/send/message"
                    }
                    val uids = channel.targetUid.split(",", ";", " ")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                    val body = buildJsonObject {
                        put("appToken", channel.secretOrToken.trim())
                        put("content", renderedText)
                        put("summary", "[$ruleName] ${sms.sender}")
                        put("contentType", 1)
                        put("uids", JsonArray(uids.map { JsonPrimitive(it) }))
                    }.toString()
                    url to body
                }

                ChannelType.WEBHOOK -> {
                    val trimmedTemplate = channel.messageTemplate.trim()
                    val body = if (trimmedTemplate.startsWith("{")) {
                        TemplateRenderer.render(
                            template = trimmedTemplate,
                            ruleName = ruleName,
                            sms = sms,
                            groups = match.captureGroups,
                            variableNames = rule.variableNames,
                            alertText = alertText,
                            escapeForJson = true
                        )
                    } else {
                        buildJsonObject {
                            put("rule", ruleName)
                            put("sender", sms.sender)
                            put("body", sms.body)
                            put("alert", alertText.ifBlank { sms.body })
                            put("time", TemplateRenderer.formatTime(sms.timestamp))
                            put("message", renderedText)
                            put("groups", JsonArray(match.captureGroups.map { JsonPrimitive(it) }))
                        }.toString()
                    }
                    channel.webhookUrl.trim() to body
                }
            }

            if (targetUrl.isBlank()) {
                return@withContext ChannelDispatchResult(channel.name, false, "URL 不能为空")
            }

            val requestBuilder = Request.Builder()
                .url(targetUrl)
                .post(payloadJson.toRequestBody(jsonMediaType))

            if (channel.type == ChannelType.WEBHOOK && channel.secretOrToken.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer ${channel.secretOrToken.trim()}")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                val respBody = response.body?.string().orEmpty().take(120)
                diagnosticLogger.log("Remote", "渠道[${channel.name}] type=${channel.type} code=${response.code}")
                if (response.isSuccessful) {
                    ChannelDispatchResult(
                        channelName = channel.name,
                        success = true,
                        detail = "已送达"
                    )
                } else {
                    ChannelDispatchResult(
                        channelName = channel.name,
                        success = false,
                        detail = "发送失败（状态码 ${response.code}，请检查地址或密钥）"
                    )
                }
            }
        }.getOrElse { err ->
            diagnosticLogger.log("Remote", "渠道[${channel.name}] 异常: ${err.message}")
            ChannelDispatchResult(
                channelName = channel.name,
                success = false,
                detail = "网络异常：${err.message ?: "请检查网络"}"
            )
        }
    }

    private fun signDingTalkUrl(baseUrl: String, secret: String): String {
        if (secret.isBlank() || baseUrl.isBlank()) return baseUrl
        val timestamp = System.currentTimeMillis()
        val stringToSign = "$timestamp\n$secret"
        val mac = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        }
        val signBytes = mac.doFinal(stringToSign.toByteArray(Charsets.UTF_8))
        val signBase64 = Base64.encodeToString(signBytes, Base64.NO_WRAP)
        val encodedSign = URLEncoder.encode(signBase64, "UTF-8")
        val separator = if ('?' in baseUrl) "&" else "?"
        return "$baseUrl${separator}timestamp=$timestamp&sign=$encodedSign"
    }
}
