package com.one066.smsnotify.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.one066.smsnotify.domain.engine.AiAppTarget
import com.one066.smsnotify.domain.engine.AiGeneratedRule
import com.one066.smsnotify.domain.engine.AiPromptHelper
import com.one066.smsnotify.domain.engine.RegexMatcher
import com.one066.smsnotify.domain.engine.TemplateRenderer
import com.one066.smsnotify.domain.model.AudioStreamType
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.domain.model.SmsRule
import com.one066.smsnotify.ui.components.GlassDepthCard
import com.one066.smsnotify.ui.theme.LocalAppThemePreset
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RuleEditorScreen(
    ruleId: Long?,
    availableChannels: List<NotificationChannelConfig>,
    loadRule: suspend (Long) -> SmsRule?,
    onSave: (SmsRule) -> Unit,
    onDelete: (SmsRule) -> Unit,
    onTriggerTest: (SmsRule, IncomingSms, List<String>, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var existingRule by remember { mutableStateOf<SmsRule?>(null) }
    var name by remember { mutableStateOf("") }
    var senderPattern by remember { mutableStateOf("") }
    var bodyPattern by remember { mutableStateOf("") }
    var excludePattern by remember { mutableStateOf("") }
    var ignoreCase by remember { mutableStateOf(true) }
    var stopOnMatch by remember { mutableStateOf(true) }
    var cooldownSeconds by remember { mutableIntStateOf(30) }
    var playAudio by remember { mutableStateOf(true) }
    var audioUri by remember { mutableStateOf("") }
    var audioTitle by remember { mutableStateOf("系统默认闹钟铃声") }
    var loopAudio by remember { mutableStateOf(true) }
    var streamType by remember { mutableStateOf(AudioStreamType.ALARM) }
    var alertTemplate by remember { mutableStateOf("") }
    var variableNames by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedChannelIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showAdvancedRegex by remember { mutableStateOf(false) }

    var testSender by remember { mutableStateOf("10690000") }
    var testBody by remember { mutableStateOf("【告警】服务器节点 CPU 99%，订单号 #A1024") }
    var showAiAssistant by remember { mutableStateOf(ruleId == null || ruleId == 0L) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var sendTestResult by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val applyAiRule: (AiGeneratedRule, String?, String?) -> Unit = { aiRule, sampleSender, sampleBody ->
        if (aiRule.name.isNotBlank() && name.isBlank()) {
            name = aiRule.name
        }
        senderPattern = aiRule.senderPattern
        bodyPattern = aiRule.bodyPattern
        excludePattern = aiRule.excludePattern
        if (aiRule.variableNames.isNotEmpty()) {
            variableNames = aiRule.variableNames
        }
        if (aiRule.alertTemplate.isNotBlank()) {
            alertTemplate = aiRule.alertTemplate
        }
        if (!sampleSender.isNullOrBlank()) testSender = sampleSender
        if (!sampleBody.isNullOrBlank()) testBody = sampleBody
        scope.launch {
            snackbarHostState.showSnackbar("已自动填好识别规则，可在下方「效果试测」查看结果")
        }
    }

    LaunchedEffect(ruleId) {
        if (ruleId != null && ruleId > 0) {
            loadRule(ruleId)?.let { rule ->
                existingRule = rule
                name = rule.name
                senderPattern = rule.senderPattern
                bodyPattern = rule.bodyPattern
                excludePattern = rule.excludePattern
                ignoreCase = rule.ignoreCase
                stopOnMatch = rule.stopOnMatch
                cooldownSeconds = rule.cooldownSeconds
                playAudio = rule.playAudio
                audioUri = rule.audioUri
                audioTitle = rule.audioTitle
                loopAudio = rule.loopAudio
                streamType = rule.audioStreamType
                alertTemplate = rule.alertTemplate
                variableNames = rule.variableNames
                selectedChannelIds = rule.channelIds.toSet()
            }
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            audioUri = uri.toString()
            audioTitle = queryDisplayName(context, uri) ?: "已选本地音频"
        }
    }

    val draftRule = SmsRule(
        id = existingRule?.id ?: 0L,
        name = name.ifBlank { "未命名规则" },
        enabled = existingRule?.enabled ?: true,
        senderPattern = senderPattern,
        bodyPattern = bodyPattern,
        excludePattern = excludePattern,
        ignoreCase = ignoreCase,
        stopOnMatch = stopOnMatch,
        priority = existingRule?.priority ?: 0,
        cooldownSeconds = cooldownSeconds,
        playAudio = playAudio,
        audioUri = audioUri,
        audioTitle = audioTitle,
        loopAudio = loopAudio,
        audioStreamType = streamType,
        alertTemplate = alertTemplate,
        variableNames = variableNames,
        channelIds = selectedChannelIds.toList(),
        createdAt = existingRule?.createdAt ?: System.currentTimeMillis(),
        lastTriggeredAt = existingRule?.lastTriggeredAt ?: 0L
    )

    val matchResult = remember(
        senderPattern,
        bodyPattern,
        excludePattern,
        ignoreCase,
        testSender,
        testBody
    ) {
        RegexMatcher.evaluate(draftRule, IncomingSms(testSender, testBody))
    }

    val canSave = (senderPattern.isNotBlank() || bodyPattern.isNotBlank()) &&
        matchResult.errorMessage == null

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (ruleId != null && ruleId > 0) "编辑规则" else "新建规则") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        enabled = canSave,
                        onClick = { onSave(draftRule) }
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("保存")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassDepthCard(
                elevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "✨ AI 智能生成规则",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "不会写复杂规则？用大白话让 AI 帮你生成",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(onClick = { showAiAssistant = true }) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("打开助手")
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("规则名称") },
                placeholder = { Text("例如：违停提醒 / 银行大额支出") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Collapsible Advanced Regex Section
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdvancedRegex = !showAdvancedRegex },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "高级识别规则（AI 已自动生成）",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (bodyPattern.isNotBlank() || senderPattern.isNotBlank()) {
                                    "已配置识别规则，一般无需手动修改"
                                } else {
                                    "点击展开手动填写，或使用上方 AI 助手"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (showAdvancedRegex) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedRegex) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = senderPattern,
                                onValueChange = { senderPattern = it },
                                label = { Text("限定发件号码（选填，留空不限号码）") },
                                placeholder = { Text("例如：12123 或 ^1069.*") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bodyPattern,
                                onValueChange = { bodyPattern = it },
                                label = { Text("识别内容规则（正向匹配）") },
                                placeholder = { Text("由 AI 自动生成，或填写关键词") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = excludePattern,
                                onValueChange = { excludePattern = it },
                                label = { Text("包含这些词时不提醒（选填）") },
                                placeholder = { Text("例如：测试|已驶离|广告") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("忽略英文大小写", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = ignoreCase, onCheckedChange = { ignoreCase = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("命中后不再匹配其他规则", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = stopOnMatch, onCheckedChange = { stopOnMatch = it })
                            }

                            Text("防连续轰炸间隔（同一规则多久内不重复响）", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0 to "不限制", 10 to "10秒", 30 to "30秒", 60 to "1分钟", 300 to "5分钟")
                                    .forEach { (sec, label) ->
                                        FilterChip(
                                            selected = cooldownSeconds == sec,
                                            onClick = { cooldownSeconds = sec },
                                            label = { Text(label) }
                                        )
                                    }
                            }
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "本地音乐提醒",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(checked = playAudio, onCheckedChange = { playAudio = it })
                    }
                    if (playAudio) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AudioFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = audioTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("选择本地音乐")
                        }
                        if (audioUri.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    audioUri = ""
                                    audioTitle = "系统默认闹钟铃声"
                                }
                            ) {
                                Text("恢复默认铃声")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("循环播放直到手动停止", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = loopAudio, onCheckedChange = { loopAudio = it })
                    }

                    Text("音频输出通道", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AudioStreamType.entries.forEach { type ->
                            FilterChip(
                                selected = streamType == type,
                                onClick = { streamType = type },
                                label = { Text(type.label) }
                            )
                        }
                    }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "远程通知渠道",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (availableChannels.isEmpty()) {
                        Text(
                            text = "尚未配置远程渠道，可前往底部「渠道」Tab 添加钉钉、微信或 Webhook。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            availableChannels.forEach { channel ->
                                val selected = channel.id in selectedChannelIds
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedChannelIds = if (selected) {
                                            selectedChannelIds - channel.id
                                        } else {
                                            selectedChannelIds + channel.id
                                        }
                                    },
                                    label = { Text("${channel.name} (${channel.type.label})") }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = alertTemplate,
                        onValueChange = { alertTemplate = it },
                        label = { Text("提醒通知文案（选填，留空则显示原短信）") },
                        placeholder = { Text("点击下方标签可插入提取到的内容") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val varCount = maxOf(variableNames.size, matchResult.captureGroups.size)
                    if (varCount > 0) {
                        Text(
                            text = "点击插入提取的内容：",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (i in 0 until varCount) {
                                val label = variableNames.getOrNull(i)?.takeIf { it.isNotBlank() }
                                    ?: "提取内容${i + 1}"
                                val token = if (variableNames.getOrNull(i)?.isNotBlank() == true) {
                                    "{{$label}}"
                                } else {
                                    "{{group${i + 1}}}"
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            alertTemplate = if (alertTemplate.isBlank()) token
                                            else "$alertTemplate $token"
                                        }
                                ) {
                                    Text(
                                        text = "+ $label",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Independent Action Send Test (decoupled from regex matching)
            GlassDepthCard(
                elevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "提醒发送测试",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "不依赖识别结果，直接验证选好的音乐与远程渠道能否收到",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onTriggerTest(
                                draftRule,
                                IncomingSms(testSender, testBody),
                                matchResult.captureGroups
                            ) { result ->
                                sendTestResult = result
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("试响铃并发送测试提醒", fontWeight = FontWeight.SemiBold)
                    }
                    sendTestResult?.let { res ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = res,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Pure Recognition Test (never rings or sends)
            GlassDepthCard(
                glowColor = when {
                    matchResult.errorMessage != null -> MaterialTheme.colorScheme.error
                    matchResult.isMatch -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                },
                elevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "识别测试（不响铃）",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                testSender = "12123"
                                testBody = "【四川交警】温馨提示：车主您好，您的小型汽车川A00000于2026年1月1日10时00分在某某区示例路88号未按规定停放，请立即驶离。未及时驶离的，将依法予以处罚。受技术条件限制，若非本车违法，请忽略。谢谢配合"
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("填入违停示例", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    OutlinedTextField(
                        value = testSender,
                        onValueChange = { testSender = it },
                        label = { Text("测试号码") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = testBody,
                        onValueChange = { testBody = it },
                        label = { Text("测试短信正文") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val isError = matchResult.errorMessage != null
                    val isHit = matchResult.isMatch && !isError
                    val bannerBg = when {
                        isError || !isHit -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                    val bannerFg = when {
                        isError || !isHit -> MaterialTheme.colorScheme.onErrorContainer
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }
                    val bannerBorder = when {
                        isError || !isHit -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    }
                    val bannerIcon = when {
                        isError -> Icons.Rounded.ErrorOutline
                        isHit -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.Cancel
                    }
                    val bannerTitle = when {
                        isError -> "规则格式有误"
                        isHit -> "试测通过：会触发提醒"
                        else -> "试测未命中"
                    }
                    val bannerDesc = when {
                        isError -> matchResult.errorMessage.orEmpty()
                        isHit -> if (matchResult.captureGroups.isNotEmpty()) {
                            "已自动提取 ${matchResult.captureGroups.size} 项关键信息"
                        } else {
                            "这条短信会触发响铃与通知"
                        }
                        else -> matchResult.failureReason ?: "这条短信不会触发当前规则"
                    }

                    Surface(
                        color = bannerBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, bannerBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = bannerIcon,
                                contentDescription = null,
                                tint = bannerFg,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = bannerFg
                                )
                                Text(
                                    text = bannerDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bannerFg.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }

                    if (matchResult.bodyMatchRange != null) {
                        val range = matchResult.bodyMatchRange
                        val highlightColor = MaterialTheme.colorScheme.primaryContainer
                        val onHighlight = MaterialTheme.colorScheme.onPrimaryContainer
                        val annotated = buildAnnotatedString {
                            append(testBody.substring(0, range.first))
                            withStyle(
                                SpanStyle(
                                    background = highlightColor,
                                    color = onHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(testBody.substring(range.first, range.last + 1))
                            }
                            if (range.last + 1 < testBody.length) {
                                append(testBody.substring(range.last + 1))
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = annotated,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (matchResult.captureGroups.isNotEmpty()) {
                        val extractedSummary = matchResult.captureGroups
                            .mapIndexed { idx, value ->
                                val label = variableNames.getOrNull(idx)?.takeIf { it.isNotBlank() }
                                    ?: "提取${idx + 1}"
                                "$label：$value"
                            }
                            .joinToString("  ·  ")
                        Text(
                            text = extractedSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (alertTemplate.isNotBlank()) {
                            val rendered = TemplateRenderer.render(
                                template = alertTemplate,
                                ruleName = draftRule.name,
                                sms = IncomingSms(testSender, testBody),
                                groups = matchResult.captureGroups,
                                variableNames = variableNames
                            )
                            Text(
                                text = "通知预览：$rendered",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (existingRule != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("删除此规则", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDeleteConfirm && existingRule != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除规则") },
            text = { Text("确定要删除「${existingRule?.name}」吗？删除后将不再监听此类短信。") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        existingRule?.let(onDelete)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("确认删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showAiAssistant) {
        AiRegexAssistantSheet(
            initialSender = testSender,
            initialBody = testBody,
            onDismiss = { showAiAssistant = false },
            onApplyRule = { parsed, s, b ->
                applyAiRule(parsed, s, b)
                showAiAssistant = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AiRegexAssistantSheet(
    initialSender: String,
    initialBody: String,
    onDismiss: () -> Unit,
    onApplyRule: (AiGeneratedRule, String, String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var smsSender by remember { mutableStateOf(initialSender) }
    var smsBody by remember { mutableStateOf(initialBody) }
    var requirement by remember { mutableStateOf("提取关键信息（如车牌/金额/时间/地点），并排除测试或已恢复类短信") }
    var rawReply by remember { mutableStateOf("") }
    var statusTip by remember { mutableStateOf<String?>(null) }

    val promptText = remember(smsSender, smsBody, requirement) {
        AiPromptHelper.buildPrompt(
            smsBody = smsBody,
            sender = smsSender,
            requirement = requirement
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 20.dp)
            .fillMaxHeight(0.88f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 14.dp, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✨ AI 智能生成规则",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "不用自己写正则，按下面 3 步即可自动生成",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "关闭")
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step 1
                GlassDepthCard(
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepGuideHeader(
                            step = "1",
                            title = "粘贴短信，用大白话写需求"
                        )
                        OutlinedTextField(
                            value = smsBody,
                            onValueChange = { smsBody = it },
                            label = { Text("原短信内容") },
                            placeholder = { Text("把收到的短信直接粘贴到这里") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = requirement,
                            onValueChange = { requirement = it },
                            label = { Text("你想提醒/提取什么？") },
                            placeholder = { Text("例如：提取车牌、时间和地点，忽略测试短信") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = smsSender,
                            onValueChange = { smsSender = it },
                            label = { Text("发件人号码（选填）") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Step 2
                GlassDepthCard(
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StepGuideHeader(
                                step = "2",
                                title = "点选 AI（自动复制并跳转）"
                            )
                            TextButton(
                                onClick = {
                                    copyToClipboard(context, promptText)
                                    statusTip = "提示词已复制，去任意 AI 粘贴发送即可"
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("仅复制", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Text(
                            text = "点击下方按钮会自动复制调教好的提示词并打开对应 AI，粘贴发送即可：",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiAppTarget.entries.forEach { target ->
                                FilledTonalButton(
                                    onClick = {
                                        copyToClipboard(context, promptText)
                                        statusTip = "已复制提示词，正在打开 ${target.label}"
                                        launchAiAppOrWeb(context, target)
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(target.label, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // Step 3
                GlassDepthCard(
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepGuideHeader(
                            step = "3",
                            title = "复制 AI 回复回来，自动填表"
                        )
                        Text(
                            text = "把 AI 的回答整段复制回来（带其他文字也没关系），点下面按钮自动填好规则：",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = rawReply,
                            onValueChange = { rawReply = it },
                            label = { Text("或手动粘贴 AI 回答") },
                            minLines = 2,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                statusTip?.let { tip ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "我会写正则，跳过引导直接手动填写 →",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val preset = LocalAppThemePreset.current
            val ctaInk = if (preset.isLightGradient) Color(0xFF0F172A) else Color.White
            val gradientBrush = Brush.horizontalGradient(listOf(preset.startColor, preset.endColor))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (rawReply.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            AiPromptHelper.extractRuleJson(rawReply).fold(
                                onSuccess = { parsed -> onApplyRule(parsed, smsSender, smsBody) },
                                onFailure = { err -> statusTip = err.message }
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("解析上方内容")
                    }
                }

                Button(
                    onClick = {
                        val clip = readClipboardText(context)
                        rawReply = clip
                        AiPromptHelper.extractRuleJson(clip).fold(
                            onSuccess = { parsed -> onApplyRule(parsed, smsSender, smsBody) },
                            onFailure = { err -> statusTip = err.message }
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = ctaInk
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(gradientBrush)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPasteGo,
                        contentDescription = null,
                        tint = ctaInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "从剪贴板一键生成",
                        fontWeight = FontWeight.Bold,
                        color = ctaInk
                    )
                }
            }
        }
    }
}

@Composable
private fun StepGuideHeader(step: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun copyToClipboard(context: android.content.Context, text: String) {
    val cm = context.getSystemService(ClipboardManager::class.java) ?: return
    cm.setPrimaryClip(ClipData.newPlainText("sms_regex_prompt", text))
}

private fun readClipboardText(context: android.content.Context): String {
    val cm = context.getSystemService(ClipboardManager::class.java) ?: return ""
    val clip = cm.primaryClip ?: return ""
    if (clip.itemCount <= 0) return ""
    return clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
}

private fun launchAiAppOrWeb(context: android.content.Context, target: AiAppTarget) {
    val appIntent = context.packageManager.getLaunchIntentForPackage(target.packageName)
    if (appIntent != null) {
        appIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(appIntent)
        return
    }
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(target.fallbackUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(webIntent) }
}

private fun queryDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}
