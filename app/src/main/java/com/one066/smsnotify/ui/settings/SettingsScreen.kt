package com.one066.smsnotify.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.one066.smsnotify.domain.channel.ChannelDispatchResult
import com.one066.smsnotify.domain.model.ChannelType
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.ui.components.GlassDepthCard
import com.one066.smsnotify.ui.components.StatusPill
import com.one066.smsnotify.ui.theme.AppThemePreset
import com.one066.smsnotify.ui.theme.LocalAppThemePreset
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    channels: List<NotificationChannelConfig>,
    selectedTheme: AppThemePreset,
    hasSmsPermission: Boolean,
    hasNotificationPermission: Boolean,
    diagnosticStats: Pair<Int, Long>,
    onGetDiagnosticLog: () -> String,
    onClearDiagnosticLogs: () -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onRequestPermissions: () -> Unit,
    onSaveChannel: (NotificationChannelConfig) -> Unit,
    onDeleteChannel: (NotificationChannelConfig) -> Unit,
    onToggleChannel: (Long, Boolean) -> Unit,
    onTestChannel: (NotificationChannelConfig, (ChannelDispatchResult) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val powerManager = context.getSystemService(PowerManager::class.java)
    val ignoringBattery = powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingChannel by remember { mutableStateOf<NotificationChannelConfig?>(null) }
    var showThemeGallery by remember { mutableStateOf(false) }
    var showLogPreview by remember { mutableStateOf(false) }
    var logStats by remember(diagnosticStats) { mutableStateOf(diagnosticStats) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "渠道与设置",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "钉钉 · 微信 · Webhook 与系统权限",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            editingChannel = NotificationChannelConfig(
                                name = "钉钉通知",
                                type = ChannelType.DINGTALK
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("添加渠道")
                    }
                }
            }

            if (channels.isEmpty()) {
                item {
                    GlassDepthCard(
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Hub,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "暂未配置远程渠道",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "支持钉钉群机器人（含 HmacSHA256 加签）、企业微信机器人、WxPusher 个人微信推送及自定义 Webhook。添加后可在规则编辑器中勾选绑定。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(channels, key = { it.id }) { channel ->
                    ChannelCard(
                        channel = channel,
                        onClick = { editingChannel = channel },
                        onToggle = { enabled -> onToggleChannel(channel.id, enabled) },
                        onTest = {
                            onTestChannel(channel) { result ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (result.success) "测试成功：${result.detail}"
                                        else "测试失败：${result.detail}"
                                    )
                                }
                            }
                        }
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "主题配色",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                ThemePickerCard(
                    selectedTheme = selectedTheme,
                    onOpenGallery = { showThemeGallery = true }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "权限与后台保活",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                SettingActionCard(
                    icon = Icons.Rounded.Security,
                    title = "短信与通知权限",
                    subtitle = if (hasSmsPermission && hasNotificationPermission) {
                        "已授予短信接收与通知权限"
                    } else {
                        "缺少关键权限，请点击右侧授权"
                    },
                    actionLabel = if (hasSmsPermission && hasNotificationPermission) "已就绪" else "去授权",
                    onAction = onRequestPermissions
                )
            }

            item {
                SettingActionCard(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "忽略电池优化",
                    subtitle = if (ignoringBattery) {
                        "已允许后台高优先级运行"
                    } else {
                        "建议关闭省电限制，防止国产系统杀后台漏接短信"
                    },
                    actionLabel = if (ignoringBattery) "已开启" else "去设置",
                    onAction = {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "运行日志（已自动脱敏）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                DiagnosticLogCard(
                    lineCount = logStats.first,
                    byteSize = logStats.second,
                    onCopy = {
                        val text = onGetDiagnosticLog()
                        if (text.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("当前暂无运行日志") }
                        } else {
                            val cm = context.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText("sms_notify_diagnostics", text))
                            scope.launch { snackbarHostState.showSnackbar("已复制脱敏运行日志到剪贴板") }
                        }
                    },
                    onPreview = { showLogPreview = true },
                    onClear = {
                        onClearDiagnosticLogs()
                        logStats = 0 to 0L
                        scope.launch { snackbarHostState.showSnackbar("已清空运行日志") }
                    }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp)
        )
    }

    editingChannel?.let { initial ->
        ChannelEditorSheet(
            initial = initial,
            onDismiss = { editingChannel = null },
            onSave = { updated ->
                onSaveChannel(updated)
                editingChannel = null
            },
            onDelete = if (initial.id > 0) {
                {
                    onDeleteChannel(initial)
                    editingChannel = null
                }
            } else null,
            onTest = onTestChannel
        )
    }

    if (showThemeGallery) {
        ThemeGallerySheet(
            selectedTheme = selectedTheme,
            onSelectTheme = { preset ->
                onSelectTheme(preset)
            },
            onDismiss = { showThemeGallery = false }
        )
    }

    if (showLogPreview) {
        val logText = remember(showLogPreview) { onGetDiagnosticLog().ifBlank { "暂无运行日志" } }
        AlertDialog(
            onDismissRequest = { showLogPreview = false },
            title = { Text("运行日志预览（已脱敏）") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = logText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cm = context.getSystemService(ClipboardManager::class.java)
                        cm?.setPrimaryClip(ClipData.newPlainText("sms_notify_diagnostics", logText))
                        showLogPreview = false
                        scope.launch { snackbarHostState.showSnackbar("已复制运行日志") }
                    }
                ) {
                    Text("复制全部")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogPreview = false }) {
                    Text("关闭")
                }
            }
        )
    }
}

@Composable
private fun ChannelCard(
    channel: NotificationChannelConfig,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onTest: () -> Unit
) {
    GlassDepthCard(
        glowColor = if (channel.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        elevation = if (channel.enabled) 10.dp else 4.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                StatusPill(
                    text = channel.type.label,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            IconButton(onClick = onTest) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "发送测试",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Switch(
                checked = channel.enabled,
                onCheckedChange = onToggle
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ChannelEditorSheet(
    initial: NotificationChannelConfig,
    onDismiss: () -> Unit,
    onSave: (NotificationChannelConfig) -> Unit,
    onDelete: (() -> Unit)?,
    onTest: (NotificationChannelConfig, (ChannelDispatchResult) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial.name) }
    var type by remember { mutableStateOf(initial.type) }
    var webhookUrl by remember { mutableStateOf(initial.webhookUrl) }
    var secretOrToken by remember { mutableStateOf(initial.secretOrToken) }
    var targetUid by remember { mutableStateOf(initial.targetUid) }
    var messageTemplate by remember { mutableStateOf(initial.messageTemplate) }

    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<ChannelDispatchResult?>(null) }

    val draft = initial.copy(
        name = name.ifBlank { type.label },
        type = type,
        webhookUrl = webhookUrl,
        secretOrToken = secretOrToken,
        targetUid = targetUid,
        messageTemplate = messageTemplate
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 20.dp)
            .fillMaxHeight(0.86f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 14.dp, top = 20.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (initial.id > 0) "编辑通知渠道" else "新建通知渠道",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "选择平台并配置参数，支持发送前在线测试",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "删除渠道",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 2x2 Visual Channel Type Cards
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChannelType.entries.chunked(2).forEach { rowTypes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowTypes.forEach { item ->
                                val selected = type == item
                                ChannelTypeCard(
                                    channelType = item,
                                    selected = selected,
                                    onClick = {
                                        type = item
                                        testResult = null
                                        if (initial.id == 0L) {
                                            name = item.label
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Form card
                GlassDepthCard(
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("渠道名称") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (type != ChannelType.WXPUSHER) {
                            OutlinedTextField(
                                value = webhookUrl,
                                onValueChange = { webhookUrl = it },
                                label = { Text("Webhook URL") },
                                placeholder = {
                                    Text(
                                        when (type) {
                                            ChannelType.DINGTALK -> "https://oapi.dingtalk.com/robot/send?access_token=..."
                                            ChannelType.WECOM -> "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=..."
                                            else -> "https://example.com/webhook"
                                        }
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        when (type) {
                            ChannelType.DINGTALK -> {
                                OutlinedTextField(
                                    value = secretOrToken,
                                    onValueChange = { secretOrToken = it },
                                    label = { Text("加签 Secret（可选，SEC 开头）") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ChannelType.WXPUSHER -> {
                                OutlinedTextField(
                                    value = secretOrToken,
                                    onValueChange = { secretOrToken = it },
                                    label = { Text("WxPusher AppToken (AT_...)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = targetUid,
                                    onValueChange = { targetUid = it },
                                    label = { Text("接收人 UID（多个用逗号分隔）") },
                                    placeholder = { Text("UID_xxx") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ChannelType.WEBHOOK -> {
                                OutlinedTextField(
                                    value = secretOrToken,
                                    onValueChange = { secretOrToken = it },
                                    label = { Text("Bearer Token（可选，放 Authorization 头）") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ChannelType.WECOM -> Unit
                        }
                    }
                }

                // Template & quick variable chips
                GlassDepthCard(
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "消息模板",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = messageTemplate,
                            onValueChange = { messageTemplate = it },
                            minLines = 3,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "点击插入变量：",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "{{alert}}" to "整理后的提醒内容",
                                "{{rule}}" to "规则名称",
                                "{{sender}}" to "发信号码",
                                "{{body}}" to "短信原文",
                                "{{time}}" to "触发时间"
                            ).forEach { (token, label) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            messageTemplate = if (messageTemplate.isBlank()) token
                                            else "$messageTemplate $token"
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

                // Inline test result banner
                AnimatedVisibility(visible = testResult != null) {
                    testResult?.let { res ->
                        Surface(
                            color = if (res.success) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (res.success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (res.success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (res.success) "测试成功：${res.detail}" else "测试失败：${res.detail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (res.success) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
            }

            // Sticky bottom action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    enabled = !isTesting,
                    onClick = {
                        isTesting = true
                        testResult = null
                        onTest(draft) { res ->
                            isTesting = false
                            testResult = res
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("发送测试")
                    }
                }

                val preset = LocalAppThemePreset.current
                val gradientBrush = Brush.horizontalGradient(
                    colors = listOf(preset.startColor, preset.endColor)
                )
                val ctaInk = if (preset.isLightGradient) Color(0xFF0F172A) else Color.White
                Button(
                    onClick = { onSave(draft) },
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
                    Text(
                        text = "保存渠道",
                        fontWeight = FontWeight.Bold,
                        color = ctaInk
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelTypeCard(
    channelType: ChannelType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (channelType) {
        ChannelType.DINGTALK -> Icons.Rounded.NotificationsActive
        ChannelType.WECOM -> Icons.Rounded.Forum
        ChannelType.WXPUSHER -> Icons.Rounded.ChatBubbleOutline
        ChannelType.WEBHOOK -> Icons.Rounded.Code
    }
    val preset = LocalAppThemePreset.current
    val border = if (selected) {
        BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(listOf(preset.startColor, preset.endColor))
        )
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(18.dp),
        border = border,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = channelType.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = channelType.shortDesc,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ThemePickerCard(
    selectedTheme: AppThemePreset,
    onOpenGallery: () -> Unit
) {
    GlassDepthCard(
        elevation = 8.dp,
        glowColor = selectedTheme.endColor,
        onClick = onOpenGallery,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(selectedTheme.startColor, selectedTheme.endColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = if (selectedTheme.isLightGradient) Color(0xFF0F172A) else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${selectedTheme.title} · ${selectedTheme.subtitle}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "共 ${AppThemePreset.entries.size} 款配色可选，点击展开色板",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(onClick = onOpenGallery) {
                Text("切换")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeGallerySheet(
    selectedTheme: AppThemePreset,
    onSelectTheme: (AppThemePreset) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 20.dp)
            .fillMaxHeight(0.86f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 14.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "主题工坊 (${AppThemePreset.entries.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "点击任意色卡立即切换全套配色",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "关闭")
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(AppThemePreset.entries) { preset ->
                    val isSelected = preset == selectedTheme
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(18.dp),
                        border = if (isSelected) {
                            BorderStroke(
                                1.5.dp,
                                Brush.linearGradient(listOf(preset.startColor, preset.endColor))
                            )
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectTheme(preset) }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(preset.startColor, preset.endColor)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "已选中",
                                        tint = if (preset.isLightGradient) Color(0xFF0F172A) else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
private fun DiagnosticLogCard(
    lineCount: Int,
    byteSize: Long,
    onCopy: () -> Unit,
    onPreview: () -> Unit,
    onClear: () -> Unit
) {
    val sizeKb = String.format("%.1f KB", byteSize / 1024.0)
    GlassDepthCard(
        elevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "排障诊断日志",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "已记录 $lineCount 条（$sizeKb）· 最多保留 300 条并自动脱敏号码与密钥",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onCopy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("复制日志")
                }
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier.weight(0.8f)
                ) {
                    Text("查看")
                }
                OutlinedButton(
                    onClick = onClear
                ) {
                    Text("清空")
                }
            }
        }
    }
}

@Composable
private fun SettingActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    GlassDepthCard(
        elevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}
