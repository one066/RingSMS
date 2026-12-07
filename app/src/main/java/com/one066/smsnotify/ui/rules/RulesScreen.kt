package com.one066.smsnotify.ui.rules

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.one066.smsnotify.domain.model.AudioStreamType
import com.one066.smsnotify.domain.model.SmsRule
import com.one066.smsnotify.service.PlaybackState
import com.one066.smsnotify.ui.components.BreathingSonarOrb
import com.one066.smsnotify.ui.components.GlassDepthCard
import com.one066.smsnotify.ui.components.StatusPill
import com.one066.smsnotify.ui.theme.LocalAppThemePreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RulesScreen(
    rules: List<SmsRule>,
    channelCount: Int,
    isServiceEnabled: Boolean,
    playbackState: PlaybackState,
    hasSmsPermission: Boolean,
    hasNotificationPermission: Boolean,
    onRequestPermissions: () -> Unit,
    onToggleService: (Boolean) -> Unit,
    onToggleRule: (Long, Boolean) -> Unit,
    onEditRule: (Long) -> Unit,
    onCreateRule: () -> Unit,
    onStopPlayback: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "短信强提醒",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "RingSMS · 智能识别 · 多渠道通知",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FloatingActionButton(
                        onClick = onCreateRule,
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "新建规则")
                    }
                }
            }

            item {
                AnimatedVisibility(visible = playbackState.isPlaying) {
                    NowPlayingCard(
                        playbackState = playbackState,
                        onStop = onStopPlayback
                    )
                }
            }

            item {
                AuroraGuardianHeroCard(
                    isEnabled = isServiceEnabled,
                    activeRuleCount = rules.count { it.enabled },
                    channelCount = channelCount,
                    hasAllPermissions = hasSmsPermission && hasNotificationPermission,
                    onToggle = onToggleService,
                    onFixPermissions = onRequestPermissions
                )
            }

            if (rules.isEmpty()) {
                item {
                    EmptyRulesCard(onCreateRule = onCreateRule)
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "监听规则",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${rules.count { it.enabled }} / ${rules.size} 已启用",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(rules, key = { it.id }) { rule ->
                    RuleCard(
                        rule = rule,
                        onToggle = { enabled -> onToggleRule(rule.id, enabled) },
                        onClick = { onEditRule(rule.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuroraGuardianHeroCard(
    isEnabled: Boolean,
    activeRuleCount: Int,
    channelCount: Int,
    hasAllPermissions: Boolean,
    onToggle: (Boolean) -> Unit,
    onFixPermissions: () -> Unit
) {
    val preset = LocalAppThemePreset.current
    val shape = MaterialTheme.shapes.extraLarge
    val gradientBrush = if (isEnabled && hasAllPermissions) {
        Brush.linearGradient(
            colors = listOf(
                preset.startColor,
                preset.endColor
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                MaterialTheme.colorScheme.surfaceContainer
            )
        )
    }

    val activeState = isEnabled && hasAllPermissions
    val heroInk = if (preset.isLightGradient) Color(0xFF0F172A) else Color.White
    val heroPillBg = if (preset.isLightGradient) Color(0xFF0F172A).copy(alpha = 0.12f) else Color.White.copy(alpha = 0.18f)
    val titleColor = if (activeState) heroInk else MaterialTheme.colorScheme.onSurface
    val subColor = if (activeState) heroInk.copy(alpha = 0.80f) else MaterialTheme.colorScheme.onSurfaceVariant
    val shadowColor = if (activeState) preset.endColor.copy(alpha = 0.36f) else Color.Black.copy(alpha = 0.12f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (activeState) 18.dp else 6.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(gradientBrush)
            .padding(22.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val orbHaloBrush = if (activeState) {
                    if (preset.isLightGradient) {
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.26f),
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    }
                } else {
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Transparent)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(orbHaloBrush)
                ) {
                    BreathingSonarOrb(
                        active = activeState,
                        color = when {
                            !activeState -> MaterialTheme.colorScheme.outline
                            preset.isLightGradient -> Color(0xFF15803D)
                            else -> Color(0xFF4ADE80)
                        }
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnabled) "正在守护短信" else "守护已暂停",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Text(
                        text = if (activeState) "实时正则匹配与提醒就绪" else "开启开关并授权后生效",
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor
                    )
                }
                Switch(
                    checked = isEnabled,
                    onCheckedChange = onToggle
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = "$activeRuleCount 条规则生效",
                    containerColor = if (activeState) heroPillBg else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (activeState) heroInk else MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = Icons.Rounded.NotificationsActive
                )
                StatusPill(
                    text = "$channelCount 个远程渠道",
                    containerColor = if (activeState) heroPillBg else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (activeState) heroInk else MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.Rounded.Hub
                )
            }

            if (!hasAllPermissions) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "需授予短信与通知权限",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onFixPermissions,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("立即授权", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingCard(
    playbackState: PlaybackState,
    onStop: () -> Unit
) {
    GlassDepthCard(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        glowColor = MaterialTheme.colorScheme.error,
        elevation = 14.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "正在响铃 · ${playbackState.ruleName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "${playbackState.sender} · ${playbackState.audioTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("停止")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RuleCard(
    rule: SmsRule,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val preset = LocalAppThemePreset.current
    val timeFormatter = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
    val stripeBrush = if (rule.enabled) {
        Brush.verticalGradient(listOf(preset.startColor, preset.endColor))
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.colorScheme.outlineVariant
            )
        )
    }

    GlassDepthCard(
        glowColor = if (rule.enabled) preset.endColor else MaterialTheme.colorScheme.outline,
        elevation = if (rule.enabled) 10.dp else 4.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = stripeBrush,
                        size = Size(5.dp.toPx(), size.height)
                    )
                }
                .padding(start = 21.dp, end = 16.dp, top = 18.dp, bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (rule.playAudio) {
                            StatusPill(
                                text = rule.audioTitle,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                icon = Icons.Rounded.MusicNote
                            )
                            StatusPill(
                                text = if (rule.audioStreamType == AudioStreamType.ALARM) "闹钟通道" else "媒体通道",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                icon = Icons.Rounded.VolumeUp
                            )
                        }
                        if (rule.channelIds.isNotEmpty()) {
                            StatusPill(
                                text = "${rule.channelIds.size} 个远程推送",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                icon = Icons.Rounded.Hub
                            )
                        }
                        if (rule.cooldownSeconds > 0) {
                            val cooldownLabel = if (rule.cooldownSeconds >= 60 && rule.cooldownSeconds % 60 == 0) {
                                "${rule.cooldownSeconds / 60}分钟内不重复响"
                            } else {
                                "${rule.cooldownSeconds}秒内不重复响"
                            }
                            StatusPill(
                                text = cooldownLabel,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                icon = Icons.Rounded.Schedule
                            )
                        }
                    }
                }
                Switch(
                    checked = rule.enabled,
                    onCheckedChange = onToggle
                )
            }

            val summaryText = buildString {
                if (rule.variableNames.isNotEmpty()) {
                    append("自动提取：")
                    append(rule.variableNames.joinToString("、"))
                } else if (rule.bodyPattern.isNotBlank() && rule.senderPattern.isNotBlank()) {
                    append("按指定发信号码 + 短信内容识别")
                } else if (rule.bodyPattern.isNotBlank()) {
                    append("按短信内容智能识别")
                } else if (rule.senderPattern.isNotBlank()) {
                    append("按指定发信号码识别")
                }
            }

            if (summaryText.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (rule.lastTriggeredAt > 0L) {
                        "上次命中：${timeFormatter.format(Date(rule.lastTriggeredAt))}"
                    } else {
                        "尚未触发"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "点击编辑",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun RegexBadge(label: String, pattern: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(7.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = pattern,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyRulesCard(onCreateRule: () -> Unit) {
    GlassDepthCard(
        elevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BreathingSonarOrb(
                active = true,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "还没有监听规则",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "添加一条正则规则，命中短信时即可触发本地音乐提醒或推送到钉钉/微信。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            FilledTonalButton(onClick = onCreateRule) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("创建第一条规则")
            }
        }
    }
}
