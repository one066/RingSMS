package com.one066.smsnotify.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PowerSettingsNew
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.one066.smsnotify.domain.channel.ChannelDispatchResult
import com.one066.smsnotify.domain.model.ChannelType
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.ui.components.GlassDepthCard
import com.one066.smsnotify.ui.components.SectionHeader
import com.one066.smsnotify.ui.components.StatusPill
import com.one066.smsnotify.ui.theme.AppThemePreset
import com.one066.smsnotify.ui.theme.LocalAppThemePreset
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    channels: List<NotificationChannelConfig>,
    selectedTheme: AppThemePreset,
    hideLockScreenDetails: Boolean,
    hasSmsPermission: Boolean,
    hasNotificationPermission: Boolean,
    diagnosticStats: Pair<Int, Long>,
    onGetDiagnosticLog: () -> String,
    onClearDiagnosticLogs: () -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onToggleHideLockScreenDetails: (Boolean) -> Unit,
    onRequestPermissions: () -> Unit,
    onSaveChannel: (NotificationChannelConfig) -> Unit,
    onDeleteChannel: (NotificationChannelConfig) -> Unit,
    onToggleChannel: (Long, Boolean) -> Unit,
    onTestChannel: (NotificationChannelConfig, (ChannelDispatchResult) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val powerManager = context.getSystemService(PowerManager::class.java)
    var ignoringBattery by remember {
        mutableStateOf(powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false)
    }
    val keepAlivePrefs = remember(context) {
        context.getSharedPreferences("keep_alive_checklist", Context.MODE_PRIVATE)
    }
    var autoStartConfirmed by remember {
        mutableStateOf(keepAlivePrefs.getBoolean("auto_start_confirmed", false))
    }
    var miuiPermConfirmed by remember {
        mutableStateOf(keepAlivePrefs.getBoolean("miui_perm_confirmed", false))
    }

    DisposableEffect(lifecycleOwner, powerManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                ignoringBattery = powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editingChannel by remember { mutableStateOf<NotificationChannelConfig?>(null) }
    var showThemeGallery by remember { mutableStateOf(false) }
    var showKeepAliveSheet by remember { mutableStateOf(false) }
    var showLogPreview by remember { mutableStateOf(false) }
    var logStats by remember(diagnosticStats) { mutableStateOf(diagnosticStats) }

    val basePermissionsReady = hasSmsPermission && hasNotificationPermission
    val keepAliveDoneCount = listOf(
        basePermissionsReady,
        ignoringBattery,
        autoStartConfirmed,
        miuiPermConfirmed
    ).count { it }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "外观主题 · 通知渠道 · 权限与日志",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SectionHeader(title = "外观与主题")
            }

            item {
                ThemePickerCard(
                    selectedTheme = selectedTheme,
                    onOpenGallery = { showThemeGallery = true }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = "远程通知渠道",
                    subtitle = if (channels.isEmpty()) null else "已配置 ${channels.size} 个渠道",
                    trailing = {
                        FilledTonalButton(
                            onClick = {
                                editingChannel = NotificationChannelConfig(
                                    name = "钉钉通知",
                                    type = ChannelType.DINGTALK
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("添加", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
            }

            if (channels.isEmpty()) {
                item {
                    GlassDepthCard(
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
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
                                text = "支持钉钉群机器人（含 HmacSHA256 加签）、企业微信机器人、WxPusher 个人微信推送及自定义 Webhook。",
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
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(title = "权限与后台保活")
            }

            item {
                KeepAliveSummaryCard(
                    basePermissionsReady = basePermissionsReady,
                    ignoringBattery = ignoringBattery,
                    autoStartConfirmed = autoStartConfirmed,
                    miuiPermConfirmed = miuiPermConfirmed,
                    doneCount = keepAliveDoneCount,
                    onOpenChecklist = { showKeepAliveSheet = true }
                )
            }

            item {
                LockScreenPrivacyCard(
                    hideDetails = hideLockScreenDetails,
                    onToggle = onToggleHideLockScreenDetails
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(title = "排障诊断日志")
            }

            item {
                DiagnosticLogCard(
                    lineCount = logStats.first,
                    byteSize = logStats.second,
                    onOpen = { showLogPreview = true }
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
        key(initial.id, initial.type) {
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

    if (showKeepAliveSheet) {
        KeepAliveChecklistSheet(
            basePermissionsReady = basePermissionsReady,
            ignoringBattery = ignoringBattery,
            autoStartConfirmed = autoStartConfirmed,
            miuiPermConfirmed = miuiPermConfirmed,
            doneCount = keepAliveDoneCount,
            onRequestPermissions = onRequestPermissions,
            onRequestIgnoreBattery = {
                val intent = Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}")
                )
                runCatching { context.startActivity(intent) }
                    .onFailure { openAppDetailsSettings(context) }
            },
            onOpenAutoStart = { openAutoStartSettings(context) },
            onToggleAutoStartConfirmed = {
                autoStartConfirmed = !autoStartConfirmed
                keepAlivePrefs.edit().putBoolean("auto_start_confirmed", autoStartConfirmed).apply()
            },
            onOpenMiuiPerm = { openAppPermissionSettings(context) },
            onToggleMiuiPermConfirmed = {
                miuiPermConfirmed = !miuiPermConfirmed
                keepAlivePrefs.edit().putBoolean("miui_perm_confirmed", miuiPermConfirmed).apply()
            },
            onDismiss = { showKeepAliveSheet = false }
        )
    }

    if (showLogPreview) {
        val logText = remember(showLogPreview, logStats) { onGetDiagnosticLog().ifBlank { "暂无运行日志" } }
        DiagnosticLogSheet(
            lineCount = logStats.first,
            byteSize = logStats.second,
            logText = logText,
            onCopy = {
                if (logText == "暂无运行日志") {
                    scope.launch { snackbarHostState.showSnackbar("当前暂无运行日志") }
                } else {
                    val cm = context.getSystemService(ClipboardManager::class.java)
                    cm?.setPrimaryClip(ClipData.newPlainText("sms_notify_diagnostics", logText))
                    showLogPreview = false
                    scope.launch { snackbarHostState.showSnackbar("已复制脱敏运行日志到剪贴板") }
                }
            },
            onClear = {
                onClearDiagnosticLogs()
                logStats = 0 to 0L
                showLogPreview = false
                scope.launch { snackbarHostState.showSnackbar("已清空运行日志") }
            },
            onDismiss = { showLogPreview = false }
        )
    }
}

@Composable
private fun ChannelCard(
    channel: NotificationChannelConfig,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassDepthCard(
        glowColor = if (channel.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        elevation = if (channel.enabled) 10.dp else 4.dp,
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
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

    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<ChannelDispatchResult?>(null) }

    val draft = initial.copy(
        name = name.ifBlank { type.label },
        type = type,
        webhookUrl = webhookUrl,
        secretOrToken = secretOrToken,
        targetUid = targetUid
    )

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.85f).dp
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

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.85f).dp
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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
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
private fun LockScreenPrivacyCard(
    hideDetails: Boolean,
    onToggle: (Boolean) -> Unit
) {
    GlassDepthCard(
        elevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!hideDetails) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "锁屏隐藏短信详情",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hideDetails) {
                        "锁屏响铃与通知仅显示规则名称，解锁后查看详情"
                    } else {
                        "锁屏直接展示提醒内容（无模板时显示原短信）"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = hideDetails,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
private fun DiagnosticLogCard(
    lineCount: Int,
    byteSize: Long,
    onOpen: () -> Unit
) {
    val sizeKb = String.format("%.1f KB", byteSize / 1024.0)
    GlassDepthCard(
        elevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "排障诊断日志",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "已记录 $lineCount 条 · $sizeKb（自动脱敏）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = onOpen) {
                Text("查看")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiagnosticLogSheet(
    lineCount: Int,
    byteSize: Long,
    logText: String,
    onCopy: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val sizeKb = String.format("%.1f KB", byteSize / 1024.0)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "排障诊断日志",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "最多保留 300 条，已自动脱敏号码与密钥",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "$lineCount 条 · $sizeKb",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 360.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = logText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("清空")
                }
                Button(
                    onClick = onCopy,
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("复制全部")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeepAliveSummaryCard(
    basePermissionsReady: Boolean,
    ignoringBattery: Boolean,
    autoStartConfirmed: Boolean,
    miuiPermConfirmed: Boolean,
    doneCount: Int,
    onOpenChecklist: () -> Unit
) {
    val allDone = doneCount == 4
    GlassDepthCard(
        elevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenChecklist)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (allDone) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (allDone) Icons.Rounded.CheckCircle else Icons.Rounded.Security,
                            contentDescription = null,
                            tint = if (allDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "保活自检清单",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(
                            text = if (allDone) "全部就绪" else "已完成 $doneCount/4",
                            containerColor = if (allDone) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            contentColor = if (allDone) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        )
                    }
                    Text(
                        text = if (allDone) {
                            "后台防杀与短信弹窗权限已配置完成"
                        } else {
                            "按向导一步步开启，锁屏或杀后台也能稳收短信"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { doneCount / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KeepAliveMiniChip("短信与通知", basePermissionsReady)
                KeepAliveMiniChip("电池无限制", ignoringBattery)
                KeepAliveMiniChip("允许自启动", autoStartConfirmed)
                KeepAliveMiniChip("通知短信与弹窗", miuiPermConfirmed)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(onClick = onOpenChecklist) {
                    Text(if (allDone) "查看自检清单" else "打开保活向导")
                }
            }
        }
    }
}

@Composable
private fun KeepAliveMiniChip(
    label: String,
    done: Boolean
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (done) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (done) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun KeepAliveChecklistSheet(
    basePermissionsReady: Boolean,
    ignoringBattery: Boolean,
    autoStartConfirmed: Boolean,
    miuiPermConfirmed: Boolean,
    doneCount: Int,
    onRequestPermissions: () -> Unit,
    onRequestIgnoreBattery: () -> Unit,
    onOpenAutoStart: () -> Unit,
    onToggleAutoStartConfirmed: () -> Unit,
    onOpenMiuiPerm: () -> Unit,
    onToggleMiuiPermConfirmed: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val nextPendingStep = when {
        !basePermissionsReady -> 1
        !ignoringBattery -> 2
        !autoStartConfirmed -> 3
        !miuiPermConfirmed -> 4
        else -> 0
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "后台保活自检向导",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "按顺序开启这 4 项，锁屏或划掉后台也能稳收短信",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "$doneCount / 4",
                    containerColor = if (doneCount == 4) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    contentColor = if (doneCount == 4) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }

            LinearProgressIndicator(
                progress = { doneCount / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            KeepAliveStepCard(
                step = 1,
                icon = Icons.Rounded.Security,
                title = "短信与通知权限",
                description = "系统可自动检测。用于接收短信广播并弹出强提醒通知。",
                done = basePermissionsReady,
                highlighted = nextPendingStep == 1,
                autoDetected = true,
                primaryActionLabel = if (basePermissionsReady) "已就绪" else "去授权",
                onPrimaryAction = onRequestPermissions
            )

            KeepAliveStepCard(
                step = 2,
                icon = Icons.Rounded.BatteryChargingFull,
                title = "忽略电池优化（无限制）",
                description = "系统可自动检测。弹窗点击「允许」，或在省电策略中选「无限制」。",
                done = ignoringBattery,
                highlighted = nextPendingStep == 2,
                autoDetected = true,
                primaryActionLabel = if (ignoringBattery) "已开启" else "去开启",
                onPrimaryAction = onRequestIgnoreBattery
            )

            KeepAliveStepCard(
                step = 3,
                icon = Icons.Rounded.PowerSettingsNew,
                title = "允许自启动（必开）",
                description = "将直达本应用的「应用信息」页，直接打开里面的「自启动」开关即可（不用去总表里翻）。",
                done = autoStartConfirmed,
                highlighted = nextPendingStep == 3,
                autoDetected = false,
                primaryActionLabel = "打开应用信息",
                onPrimaryAction = onOpenAutoStart,
                manualConfirmed = autoStartConfirmed,
                onToggleManualConfirm = onToggleAutoStartConfirmed
            )

            KeepAliveStepCard(
                step = 4,
                icon = Icons.Rounded.PhoneAndroid,
                title = "通知类短信与锁屏弹窗",
                description = "小米/澎湃默认拦截验证码和通知短信。进入权限页后，只需开启下方这 3 项：",
                keywords = listOf("通知类短信", "锁屏显示", "后台弹出界面"),
                done = miuiPermConfirmed,
                highlighted = nextPendingStep == 4,
                autoDetected = false,
                primaryActionLabel = "去设置",
                onPrimaryAction = onOpenMiuiPerm,
                manualConfirmed = miuiPermConfirmed,
                onToggleManualConfirm = onToggleMiuiPermConfirmed
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (doneCount == 4) "全部完成" else "先这样，稍后继续")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeepAliveStepCard(
    step: Int,
    icon: ImageVector,
    title: String,
    description: String,
    done: Boolean,
    highlighted: Boolean,
    autoDetected: Boolean,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    keywords: List<String> = emptyList(),
    manualConfirmed: Boolean = false,
    onToggleManualConfirm: (() -> Unit)? = null
) {
    val borderColor = when {
        highlighted -> MaterialTheme.colorScheme.primary
        done -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }
    val containerColor = when {
        highlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        done -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(if (highlighted) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (done) {
                        MaterialTheme.colorScheme.primary
                    } else if (highlighted) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (done) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = step.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (done || highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (autoDetected) {
                    StatusPill(
                        text = if (done) "已开启" else "待开启",
                        containerColor = if (done) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (done) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (keywords.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    keywords.forEach { keyword ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = keyword,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!autoDetected && onToggleManualConfirm != null) {
                    OutlinedButton(
                        onClick = onToggleManualConfirm,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (manualConfirmed) "已确认开启 ✓" else "我已开启")
                    }
                }
                if (autoDetected && done) {
                    Spacer(Modifier.weight(1f))
                } else {
                    FilledTonalButton(
                        onClick = onPrimaryAction,
                        modifier = if (!autoDetected) Modifier.weight(1f) else Modifier.fillMaxWidth()
                    ) {
                        Text(primaryActionLabel)
                    }
                }
            }
        }
    }
}

private fun openAutoStartSettings(context: android.content.Context) {
    // 澎湃 OS 全局自启动总表会隐藏调试/非商店应用，直接跳转本应用「应用信息」页即可看到自启动开关
    openAppDetailsSettings(context)
}

private fun openAppPermissionSettings(context: android.content.Context) {
    val miuiPermIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
        setClassName(
            "com.miui.securitycenter",
            "com.miui.permcenter.permissions.PermissionsEditorActivity"
        )
        putExtra("extra_pkgname", context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(miuiPermIntent)
    }.onFailure {
        openAppDetailsSettings(context)
    }
}

private fun openAppDetailsSettings(context: android.content.Context) {
    val detailsIntent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(detailsIntent) }
}
