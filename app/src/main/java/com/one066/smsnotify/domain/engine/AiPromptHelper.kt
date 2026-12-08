package com.one066.smsnotify.domain.engine

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiGeneratedRule(
    val name: String = "",
    val senderPattern: String = "",
    val bodyPattern: String = "",
    val excludePattern: String = "",
    val variableNames: List<String> = emptyList(),
    val alertTemplate: String = ""
)

enum class AiAppTarget(
    val label: String,
    val packageName: String,
    val fallbackUrl: String
) {
    DOUBAO("豆包", "com.larus.nova", "https://www.doubao.com/chat/"),
    YUANBAO("元宝", "com.tencent.hunyuan.app.chat", "https://yuanbao.tencent.com/"),
    DEEPSEEK("DeepSeek", "com.deepseek.chat", "https://chat.deepseek.com/"),
    CHATGPT("ChatGPT", "com.openai.chatgpt", "https://chatgpt.com/"),
    GEMINI("Gemini", "com.google.android.apps.bard", "https://gemini.google.com/")
}

object AiPromptHelper {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun buildPrompt(
        smsBody: String,
        sender: String,
        requirement: String
    ): String {
        val senderLine = if (sender.isBlank()) "（未指定，如无需限制发件人则 senderPattern 留空）" else sender
        return """
请根据以下短信内容和需求，为 Android 应用（Kotlin Regex 引擎）编写正向匹配正则和反向排除正则，并严格只输出一个 ```json 代码块，不要输出额外解释。

【原短信】
发件人：$senderLine
正文：
${smsBody.trim()}

【我想要什么】
${requirement.trim()}

【正反向正则参考例子】
假设原短信为“【XX银行】尾号1234支出500.00元”，想匹配大额消费但排除测试或冲正短信：
- 正向正则（bodyPattern）：`尾号(\d{4}).*?支出([\d.]+)元`
- 反向排除正则（excludePattern）：`测试|冲正|已退回`
- 变量中文名（variableNames）：`["银行卡尾号", "消费金额"]`
- 通知模板（alertTemplate）：`尾号 {{银行卡尾号}} 消费 {{消费金额}} 元`

【语法与格式要求】
1. 必须兼容 Kotlin/Java 正则，不要在正则首尾加斜杠 `/.../`；
2. 提取变量请使用标准位置捕获组 `(...)`，不要用 Python 命名分组 `(?P<name>...)`；
3. `variableNames` 必须按顺序对应每个捕获组的中文名称，且 `alertTemplate` 中请直接使用 `{{变量中文名}}` 作为占位符；
4. 严格按以下 JSON 结构输出：
```json
{
  "name": "简短规则名称",
  "senderPattern": "发件人正则，不限则留空字符串",
  "bodyPattern": "正向匹配正文正则",
  "excludePattern": "反向排除正则，无需排除则留空字符串",
  "variableNames": ["变量1中文名", "变量2中文名"],
  "alertTemplate": "使用 {{变量1中文名}} {{变量2中文名}} 的通知文案"
}
```
        """.trimIndent()
    }

    /**
     * Smartly extracts the rule JSON object even if the copied LLM reply contains
     * surrounding prose, markdown fences, or curly braces inside regex quantifiers like \d{4}.
     */
    fun extractRuleJson(rawText: String): Result<AiGeneratedRule> {
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("剪贴板内容为空"))
        }

        val candidates = mutableListOf<String>()

        // 1. Prefer fenced code blocks first
        val fenceRegex = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE)
        fenceRegex.findAll(trimmed).forEach { match ->
            candidates.add(match.groupValues[1].trim())
        }

        // 2. Also scan top-level balanced {...} objects using string-aware brace counting
        candidates.addAll(extractBalancedJsonObjects(trimmed))

        for (candidate in candidates) {
            val parsed = runCatching { json.decodeFromString<AiGeneratedRule>(candidate) }.getOrNull()
            if (parsed != null && (parsed.bodyPattern.isNotBlank() || parsed.senderPattern.isNotBlank())) {
                return Result.success(parsed)
            }
        }

        return Result.failure(
            IllegalArgumentException("未能从文本中识别出有效的规则 JSON（需包含 bodyPattern 或 senderPattern）")
        )
    }

    private fun extractBalancedJsonObjects(text: String): List<String> {
        val results = mutableListOf<String>()
        var depth = 0
        var startIndex = -1
        var inString = false
        var escaped = false

        for (i in text.indices) {
            val ch = text[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inString) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (inString) continue

            if (ch == '{') {
                if (depth == 0) startIndex = i
                depth++
            } else if (ch == '}' && depth > 0) {
                depth--
                if (depth == 0 && startIndex >= 0) {
                    results.add(text.substring(startIndex, i + 1))
                    startIndex = -1
                }
            }
        }
        return results
    }
}
