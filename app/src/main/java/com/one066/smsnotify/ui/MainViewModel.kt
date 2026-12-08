package com.one066.smsnotify.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.one066.smsnotify.SmsNotifyApp
import com.one066.smsnotify.domain.channel.ChannelDispatchResult
import com.one066.smsnotify.domain.engine.RegexMatchResult
import com.one066.smsnotify.domain.model.IncomingSms
import com.one066.smsnotify.domain.model.NotificationChannelConfig
import com.one066.smsnotify.domain.model.SmsLog
import com.one066.smsnotify.domain.model.SmsRule
import com.one066.smsnotify.service.AlarmPlaybackService
import com.one066.smsnotify.service.PlaybackState
import com.one066.smsnotify.ui.theme.AppThemePreset
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SmsNotifyApp
    private val repository = app.container.repository
    private val settingsStore = app.container.settingsStore
    private val dispatcher = app.container.actionDispatcher
    private val localAudioHandler = app.container.localAudioHandler
    private val remoteSender = app.container.remoteChannelSender
    private val diagnosticLogger = app.container.diagnosticLogger

    val rules: StateFlow<List<SmsRule>> = repository.rulesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val channels: StateFlow<List<NotificationChannelConfig>> = repository.channelsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val logs: StateFlow<List<SmsLog>> = repository.logsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val isServiceEnabled: StateFlow<Boolean> = settingsStore.isServiceEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    val selectedTheme: StateFlow<AppThemePreset> = settingsStore.selectedTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppThemePreset.FRESH
    )

    val hideLockScreenDetails: StateFlow<Boolean> = settingsStore.hideLockScreenDetails.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    val playbackState: StateFlow<PlaybackState> = AlarmPlaybackService.playbackState

    fun setServiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setServiceEnabled(enabled)
        }
    }

    fun setSelectedTheme(preset: AppThemePreset) {
        viewModelScope.launch {
            settingsStore.setSelectedTheme(preset)
        }
    }

    fun setHideLockScreenDetails(hide: Boolean) {
        viewModelScope.launch {
            settingsStore.setHideLockScreenDetails(hide)
        }
    }

    fun toggleRule(ruleId: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.setRuleEnabled(ruleId, enabled)
        }
    }

    fun saveRule(rule: SmsRule, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.saveRule(rule)
            onSaved(savedId)
        }
    }

    fun deleteRule(rule: SmsRule) {
        viewModelScope.launch {
            repository.deleteRule(rule)
        }
    }

    suspend fun getRuleById(id: Long): SmsRule? = repository.getRuleById(id)

    fun saveChannel(config: NotificationChannelConfig) {
        viewModelScope.launch {
            repository.saveChannel(config)
        }
    }

    fun deleteChannel(config: NotificationChannelConfig) {
        viewModelScope.launch {
            repository.deleteChannel(config)
        }
    }

    fun toggleChannel(channelId: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.setChannelEnabled(channelId, enabled)
        }
    }

    fun testChannel(config: NotificationChannelConfig, onResult: (ChannelDispatchResult) -> Unit) {
        viewModelScope.launch {
            val result = remoteSender.sendTest(config)
            onResult(result)
        }
    }

    fun clearTestLogs() {
        viewModelScope.launch {
            repository.clearTestLogs()
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun simulateIncomingSms(sender: String, body: String) {
        viewModelScope.launch {
            dispatcher.processIncomingSms(
                sms = IncomingSms(sender = sender, body = body),
                bypassDeduplication = true
            )
        }
    }

    fun testDraftRule(
        rule: SmsRule,
        sms: IncomingSms,
        capturedGroups: List<String>,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            val effectiveGroups = if (capturedGroups.isNotEmpty()) {
                capturedGroups
            } else {
                rule.variableNames.mapIndexed { idx, name ->
                    "[示例${name.ifBlank { "变量${idx + 1}" }}]"
                }
            }
            val syntheticMatch = RegexMatchResult(
                isMatch = true,
                captureGroups = effectiveGroups
            )
            val audioRes = localAudioHandler.dispatch(sms, syntheticMatch, rule)
            val remoteRes = remoteSender.dispatch(sms, syntheticMatch, rule)
            val activeResults = listOf(audioRes, remoteRes)
                .filter { it.detail != "未开启响铃" && it.detail != "未绑定远程渠道" }
            val summary = activeResults
                .joinToString("；") { "${it.channelName}：${it.detail}" }
                .ifBlank { "请先开启本地响铃或绑定至少一个远程渠道" }

            if (activeResults.isNotEmpty()) {
                repository.addLog(
                    SmsLog(
                        ruleId = rule.id,
                        ruleName = rule.name.ifBlank { "未命名规则" },
                        sender = sms.sender,
                        body = sms.body,
                        matchedGroups = effectiveGroups.joinToString(" | "),
                        actionSummary = summary,
                        success = activeResults.all { it.success },
                        isTest = true
                    )
                )
            }
            onResult(summary)
        }
    }

    fun stopPlayback() {
        app.startService(AlarmPlaybackService.createStopIntent(app))
    }

    fun getDiagnosticLogText(): String = diagnosticLogger.readAll()

    fun getDiagnosticStats(): Pair<Int, Long> = diagnosticLogger.getStats()

    fun clearDiagnosticLogs() {
        diagnosticLogger.clear()
    }
}
