package com.one066.smsnotify.data.local

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LogSanitizer {
    private val phoneRegex = Regex("(?<!\\d)(1[3-9]\\d)(\\d{4})(\\d{4})(?!\\d)")
    private val digitsRegex = Regex("(?<!\\d)\\d{4,8}(?!\\d)")
    private val plateRegex = Regex("([川京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏宁琼][A-Z])[A-Z0-9xX*]{4,6}")
    private val querySecretRegex = Regex("([?&](?:access_token|key|token|sign|secret)=)[^&\\s]+", RegexOption.IGNORE_CASE)
    private val tokenPrefixRegex = Regex("\\b(SEC|AT_|UID_|Bearer\\s+)[A-Za-z0-9_\\-+/=]+")

    fun sanitize(raw: String): String {
        var text = raw
        text = querySecretRegex.replace(text) { "${it.groupValues[1]}***" }
        text = tokenPrefixRegex.replace(text) { "${it.groupValues[1]}***" }
        text = plateRegex.replace(text) { "${it.groupValues[1]}*****" }
        text = phoneRegex.replace(text) { "${it.groupValues[1]}****${it.groupValues[3]}" }
        text = digitsRegex.replace(text, "****")
        return text
    }
}

class AppDiagnosticLogger(context: Context) {

    private val logFile = File(context.filesDir, "app_diagnostics.log")
    private val lock = Any()
    private val timeFormatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault())

    fun log(tag: String, message: String) {
        val ts = synchronized(timeFormatter) { timeFormatter.format(Date()) }
        val safeMsg = LogSanitizer.sanitize(message).replace("\n", " ")
        val line = "[$ts][$tag] $safeMsg"
        synchronized(lock) {
            runCatching {
                logFile.appendText(line + "\n")
                trimIfNeeded()
            }
        }
    }

    fun readAll(): String = synchronized(lock) {
        if (!logFile.exists()) return ""
        return runCatching { logFile.readText() }.getOrDefault("")
    }

    fun getStats(): Pair<Int, Long> = synchronized(lock) {
        if (!logFile.exists()) return 0 to 0L
        val lines = runCatching { logFile.readLines().count { it.isNotBlank() } }.getOrDefault(0)
        val bytes = logFile.length()
        lines to bytes
    }

    fun clear() {
        synchronized(lock) {
            runCatching {
                if (logFile.exists()) logFile.writeText("")
            }
        }
    }

    private fun trimIfNeeded() {
        if (!logFile.exists()) return
        val needsTrim = logFile.length() > MAX_FILE_BYTES
        val lines = logFile.readLines()
        if (needsTrim || lines.size > MAX_LINES) {
            val kept = lines.takeLast(KEEP_LINES_AFTER_TRIM)
            logFile.writeText(kept.joinToString("\n", postfix = "\n"))
        }
    }

    companion object {
        private const val MAX_LINES = 300
        private const val KEEP_LINES_AFTER_TRIM = 200
        private const val MAX_FILE_BYTES = 128 * 1024L
    }
}
