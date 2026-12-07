package com.one066.smsnotify.domain.engine

import com.one066.smsnotify.domain.model.IncomingSms
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TemplateRenderer {

    private val timeFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    fun formatTime(timestamp: Long): String = synchronized(timeFormatter) {
        timeFormatter.format(Date(timestamp))
    }

    fun render(
        template: String,
        ruleName: String,
        sms: IncomingSms,
        groups: List<String>,
        variableNames: List<String> = emptyList(),
        alertText: String = "",
        escapeForJson: Boolean = false
    ): String {
        fun clean(value: String): String = if (!escapeForJson) value else {
            value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
        }

        val resolvedAlert = alertText.ifBlank { sms.body }

        var result = template
            .replace("{{rule}}", clean(ruleName))
            .replace("{{sender}}", clean(sms.sender))
            .replace("{{body}}", clean(sms.body))
            .replace("{{time}}", clean(formatTime(sms.timestamp)))
            .replace("{{alert}}", clean(resolvedAlert))

        val maxCount = maxOf(groups.size, variableNames.size, 5)
        for (i in 0 until maxCount) {
            val groupVal = clean(groups.getOrNull(i).orEmpty())
            val varName = variableNames.getOrNull(i)?.trim().orEmpty()
            if (varName.isNotEmpty()) {
                result = result.replace("{{$varName}}", groupVal)
            }
            result = result.replace("{{group${i + 1}}}", groupVal)
        }
        return result
    }
}
