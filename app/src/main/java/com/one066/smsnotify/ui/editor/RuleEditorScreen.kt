package com.one066.smsnotify.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.one066.smsnotify.domain.engine.AiAppTarget
import com.one066.smsnotify.domain.engine.AiGeneratedRule
import com.one066.smsnotify.domain.engine.AiPromptHelper
import com.one066.smsnotify.domain.engine.RegexMatcher
import com.one066.smsnotify.domain.engine.TemplateRenderer
import com.one066.smsnotify.domain.model.AudioStreamType
import com.one066.smsnotify.domain.model.ChannelType
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.domain.model.SmsRule
import com.one066.smsnotify.ui.components.GlassDepthCard
import com.one066.smsnotify.ui.theme.LocalAppThemePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RuleEditorScreen(
    ruleId: Long?,
    availableChannels: List<NotificationChannelConfig>,
    loadRule: suspend (Long) -> SmsRule?,
    onSave: (SmsRule) -> Unit,
    onAutoSave: (SmsRule, (Long) -> Unit) -> Unit,
    onDelete: (SmsRule) -> Unit,
    onTriggerTest: (SmsRule, IncomingSms, List<String>, (String) -> Unit) -> Unit,
    onNavigateToChannels: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var existingRule by remember { mutableStateOf<SmsRule?>(null) }
    var currentRuleId by remember { mutableLongStateOf(ruleId ?: 0L) }
    var isLoaded by remember { mutableStateOf(ruleId == null || ruleId <= 0L) }
    var lastSavedRule by remember { mutableStateOf<SmsRule?>(null) }
    var autoSavedTick by remember { mutableIntStateOf(0) }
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
    var showAlertHelp by remember { mutableStateOf(false) }
    var showAlertEditor by remember { mutableStateOf(false) }
    var showLoopHelp by remember { mutableStateOf(false) }
    var showRecognitionTest by remember { mutableStateOf(false) }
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
                currentRuleId = rule.id
                lastSavedRule = rule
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
                if (rule.name.contains("违停")) {
                    testSender = "12123"
                    testBody = "【四川交警】温馨提示：车主您好，您的小型汽车川A00000于2026年1月1日10时00分在某某区示例路88号未按规定停放，请立即驶离。未及时驶离的，将依法予以处罚。受技术条件限制，若非本车违法，请忽略。谢谢配合"
                }
            }
            isLoaded = true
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

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data ?: return@rememberLauncherForActivityResult
        val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        if (pickedUri != null) {
            audioUri = pickedUri.toString()
            audioTitle = runCatching {
                RingtoneManager.getRingtone(context, pickedUri)?.getTitle(context)
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: "系统闹钟铃声"
        }
    }

    val draftRule = SmsRule(
        id = currentRuleId,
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

    LaunchedEffect(draftRule, canSave, isLoaded, currentRuleId) {
        if (isLoaded && currentRuleId > 0L && canSave && draftRule != lastSavedRule) {
            delay(350)
            onAutoSave(draftRule) { savedId ->
                currentRuleId = savedId
                lastSavedRule = draftRule.copy(id = savedId)
                autoSavedTick++
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (currentRuleId > 0) "编辑规则" else "新建规则") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (currentRuleId > 0) {
                        Text(
                            text = if (canSave) "✓ 已自动保存" else "规则有误",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canSave) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    } else {
                        TextButton(
                            enabled = canSave,
                            onClick = { onSave(draftRule) }
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("保存")
                        }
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

            GlassDepthCard(
                elevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "规则名称",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = {
                            Text(
                                text = "例如：违停提醒 / 银行大额支出",
                                style = MaterialTheme.typography.titleMedium
                            )
                        },
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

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

            GlassDepthCard(
                elevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        val openRingtonePicker = {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "选择闹钟铃声或本地音乐")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                val existing = if (audioUri.isNotBlank()) Uri.parse(audioUri)
                                else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
                            }
                            ringtonePickerLauncher.launch(intent)
                        }

                        // Row 1: Single clickable ringtone selector
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = openRingtonePicker)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AudioFile,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "当前铃声",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = audioTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (audioUri.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            audioUri = ""
                                            audioTitle = "系统默认闹钟铃声"
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("恢复", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(
                                    text = "更换",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Row 2: Loop toggle with ? help icon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("循环播放直到手动停止", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(4.dp))
                                IconButton(
                                    onClick = { showLoopHelp = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = "循环播放说明",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Switch(checked = loopAudio, onCheckedChange = { loopAudio = it })
                        }

                        // Row 3: Segmented Pill for Audio Channel
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "音频输出通道",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(
                                        AudioStreamType.ALARM to "闹钟 · 突破静音",
                                        AudioStreamType.MEDIA to "媒体 · 随音量"
                                    ).forEach { (type, label) ->
                                        val selected = streamType == type
                                        Surface(
                                            color = if (selected) MaterialTheme.colorScheme.surfaceContainerLow
                                            else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp),
                                            shadowElevation = if (selected) 3.dp else 0.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { streamType = type }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notification Copy Card (display-only preview card; tap to open edit sheet)
            GlassDepthCard(
                elevation = 8.dp,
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
                            Text(
                                text = "通知文案",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { showAlertHelp = true },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = "通知文案说明",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showAlertEditor = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "编辑",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showAlertEditor = true }
                    ) {
                        Text(
                            text = alertTemplate.ifBlank { "未自定义（命中后直接显示原短信内容，点击可编辑）" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (alertTemplate.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Remote Channels Card (clean clickable rows matching Local Music)
            GlassDepthCard(
                elevation = 8.dp,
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
                        Text(
                            text = "远程通知渠道",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (availableChannels.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "已选 ${selectedChannelIds.size} 个",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "+ 管理",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onNavigateToChannels)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (availableChannels.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onNavigateToChannels)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "暂未配置远程渠道",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "支持钉钉、企业微信、WxPusher 与 Webhook",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "去添加",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        availableChannels.forEach { channel ->
                            val selected = channel.id in selectedChannelIds
                            val channelIcon = when (channel.type) {
                                ChannelType.DINGTALK -> Icons.Rounded.NotificationsActive
                                ChannelType.WECOM -> Icons.Rounded.Forum
                                ChannelType.WXPUSHER -> Icons.Rounded.ChatBubbleOutline
                                ChannelType.WEBHOOK -> Icons.Rounded.Code
                            }
                            Surface(
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = if (selected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        selectedChannelIds = if (selected) {
                                            selectedChannelIds - channel.id
                                        } else {
                                            selectedChannelIds + channel.id
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = channelIcon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = channel.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!channel.name.equals(channel.type.label, ignoreCase = true)) {
                                            Text(
                                                text = channel.type.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.CheckCircle
                                        else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(20.dp)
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

            // Pure Recognition Test (collapsed by default, expand when testing)
            GlassDepthCard(
                glowColor = if (!showRecognitionTest) {
                    MaterialTheme.colorScheme.outline
                } else when {
                    matchResult.errorMessage != null -> MaterialTheme.colorScheme.error
                    matchResult.isMatch -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                },
                elevation = if (showRecognitionTest) 10.dp else 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRecognitionTest = !showRecognitionTest },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "识别测试（不响铃）",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (showRecognitionTest) {
                                        "输入短信即可验证能否匹配并提取内容"
                                    } else {
                                        "默认收起 · 点击展开测试短信匹配"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showRecognitionTest) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = showRecognitionTest) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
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

    if (showLoopHelp) {
        AlertDialog(
            onDismissRequest = { showLoopHelp = false },
            title = { Text("循环播放说明") },
            text = {
                Text(
                    text = "• 开启：铃声会像闹钟一样持续循环播放，直到你在通知栏或锁屏界面点击「停止响铃」，适合半夜告警或挪车提醒。\n\n• 关闭：铃声完整播放 1 遍后会自动停止，适合普通提醒。",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(onClick = { showLoopHelp = false }) {
                    Text("知道了")
                }
            }
        )
    }

    if (showAlertEditor) {
        AlertTemplateEditorSheet(
            initialTemplate = alertTemplate,
            variableNames = variableNames,
            capturedCount = matchResult.captureGroups.size,
            onDismiss = { showAlertEditor = false },
            onConfirm = { updated ->
                alertTemplate = updated
                showAlertEditor = false
            }
        )
    }

    if (showAlertHelp) {
        AlertDialog(
            onDismissRequest = { showAlertHelp = false },
            title = { Text("什么是提醒通知文案？") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "当短信命中规则时，这里的内容会显示在手机通知栏、锁屏响铃页，以及远程渠道的「整理后的提醒内容」中。",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• 如果留空：通知里会直接显示原短信全部内容；\n• 如果想精简重点：把鼠标/光标放到输入框里，点击下方的「+ 车牌号」「+ 违停地点」等标签，它们会在收到短信时自动替换成真实提取到的内容。",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "示例：车牌 {{车牌号}} 在 {{违停地点}} 违停，快去挪车！",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showAlertHelp = false }) {
                    Text("我知道了")
                }
            }
        )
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
private fun AlertTemplateEditorSheet(
    initialTemplate: String,
    variableNames: List<String>,
    capturedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(initialTemplate) { mutableStateOf(initialTemplate) }
    val varCount = maxOf(variableNames.size, capturedCount)

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.78f).dp
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = { WindowInsets(0) },
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "编辑通知文案",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "留空则直接显示原短信；点击下方标签可插入提取变量",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "关闭")
                }
            }

            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("例如：车牌 {{车牌号}} 在 {{违停地点}} 违停，快去挪车！") },
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Text(
                text = if (varCount > 0) "点击插入从规则正则提取的变量：" else "通用变量（提示：由正则括号 (...) 提取的变量也会显示在这里）：",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                draft = if (draft.isBlank()) token else "$draft $token"
                            }
                    ) {
                        Text(
                            text = "+ $label",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                listOf("{{sender}}" to "发信号码", "{{body}}" to "短信原文").forEach { (token, label) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                draft = if (draft.isBlank()) token else "$draft $token"
                            }
                    ) {
                        Text(
                            text = "+ $label",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (draft.isNotBlank()) {
                    OutlinedButton(
                        onClick = { draft = "" },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp)
                    ) {
                        Text("清空")
                    }
                }
                Button(
                    onClick = { onConfirm(draft) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                ) {
                    Text("确定", fontWeight = FontWeight.Bold)
                }
            }
        }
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

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.86f).dp
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = { WindowInsets(0) },
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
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
