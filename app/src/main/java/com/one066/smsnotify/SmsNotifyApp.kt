package com.one066.smsnotify

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.one066.smsnotify.data.local.AppDatabase
import com.one066.smsnotify.data.local.AppDiagnosticLogger
import com.one066.smsnotify.data.local.SettingsStore
import com.one066.smsnotify.data.repository.SmsRepository
import com.one066.smsnotify.domain.model.AudioStreamType
import com.one066.smsnotify.domain.model.SmsRule
import com.one066.smsnotify.service.ActionDispatcher
import com.one066.smsnotify.service.LocalAudioChannelHandler
import com.one066.smsnotify.service.RemoteChannelSender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)
    val diagnosticLogger = AppDiagnosticLogger(context)
    val repository = SmsRepository(database.ruleDao(), database.channelDao(), database.logDao())
    val settingsStore = SettingsStore(context)
    val remoteChannelSender = RemoteChannelSender(repository, diagnosticLogger)
    val localAudioHandler = LocalAudioChannelHandler(context, settingsStore, diagnosticLogger)
    val actionDispatcher = ActionDispatcher(
        repository = repository,
        settingsStore = settingsStore,
        diagnosticLogger = diagnosticLogger,
        channels = listOf(
            localAudioHandler,
            remoteChannelSender
        )
    )
}

class SmsNotifyApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()
        seedBuiltinRulesIfNeeded()
    }

    private fun seedBuiltinRulesIfNeeded() {
        appScope.launch {
            val newTemplate = "违停警告！车牌 {{车牌号}} 于 {{违停时间}} 在【{{违停地点}}】违停，请立即驶离！（来源：{{交警来源}}）"
            val existingRules = container.repository.getEnabledRules()
            val legacyParking = existingRules.firstOrNull {
                it.name == "违停贴单警告" && it.alertTemplate.contains("{{group2}}")
            }
            if (legacyParking != null) {
                container.repository.saveRule(
                    legacyParking.copy(
                        variableNames = listOf("交警来源", "车牌号", "违停时间", "违停地点"),
                        alertTemplate = newTemplate
                    )
                )
            }

            val isEmpty = container.repository.getRuleCount() == 0
            if (isEmpty || !container.settingsStore.hasSeededBuiltinV1.first()) {
                container.repository.saveRule(
                    SmsRule(
                        name = "违停贴单警告",
                        enabled = true,
                        senderPattern = "",
                        bodyPattern = "【([^】]*交警[^】]*)】.*?([川京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏宁琼][A-Z][A-Z0-9xX*]{4,6})于(\\d{4}年\\d{1,2}月\\d{1,2}日\\d{1,2}时\\d{1,2}分)在(.+?)(?:未按规定停放|违停|违法停车).*?(?:驶离|处罚)",
                        excludePattern = "",
                        ignoreCase = true,
                        stopOnMatch = true,
                        priority = 100,
                        cooldownSeconds = 60,
                        playAudio = true,
                        audioTitle = "系统默认闹钟铃声",
                        loopAudio = true,
                        audioStreamType = AudioStreamType.ALARM,
                        variableNames = listOf("交警来源", "车牌号", "违停时间", "违停地点"),
                        alertTemplate = newTemplate
                    )
                )
                container.settingsStore.markSeededBuiltinV1()
            }
        }
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java) ?: return

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM_ID,
            "短信强提醒响铃",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "当短信命中正则规则并播放音乐时显示"
            setSound(null, null) // Audio is handled by ExoPlayer directly
            enableVibration(true)
        }

        manager.createNotificationChannel(alarmChannel)
    }

    companion object {
        const val CHANNEL_ALARM_ID = "sms_alarm_channel"
    }
}
