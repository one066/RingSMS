package com.one066.smsnotify.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes as PlatformAudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.one066.smsnotify.R
import com.one066.smsnotify.SmsNotifyApp
import com.one066.smsnotify.domain.model.AudioStreamType
import com.one066.smsnotify.domain.model.SmsRule
import com.one066.smsnotify.ui.alarm.AlarmActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackState(
    val isPlaying: Boolean = false,
    val ruleName: String = "",
    val sender: String = "",
    val body: String = "",
    val audioTitle: String = ""
)

class AlarmPlaybackService : Service() {

    private var player: ExoPlayer? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlayback()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val ruleName = intent.getStringExtra(EXTRA_RULE_NAME).orEmpty()
                val sender = intent.getStringExtra(EXTRA_SENDER).orEmpty()
                val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
                val audioUriStr = intent.getStringExtra(EXTRA_AUDIO_URI).orEmpty()
                val audioTitle = intent.getStringExtra(EXTRA_AUDIO_TITLE).orEmpty()
                val loopAudio = intent.getBooleanExtra(EXTRA_LOOP_AUDIO, true)
                val streamTypeName = intent.getStringExtra(EXTRA_STREAM_TYPE)
                    ?: AudioStreamType.ALARM.name
                val streamType = runCatching { AudioStreamType.valueOf(streamTypeName) }
                    .getOrDefault(AudioStreamType.ALARM)
                val hideOnLockScreen = intent.getBooleanExtra(EXTRA_HIDE_LOCK_DETAILS, true)

                val notification = buildNotification(ruleName, sender, body, hideOnLockScreen)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }

                startPlayback(
                    ruleName = ruleName,
                    sender = sender,
                    body = body,
                    audioUriStr = audioUriStr,
                    audioTitle = audioTitle,
                    loopAudio = loopAudio,
                    streamType = streamType
                )
            }
        }
        return START_NOT_STICKY
    }

    private fun startPlayback(
        ruleName: String,
        sender: String,
        body: String,
        audioUriStr: String,
        audioTitle: String,
        loopAudio: Boolean,
        streamType: AudioStreamType
    ) {
        releasePlayer()
        val logger = (applicationContext as? SmsNotifyApp)?.container?.diagnosticLogger

        val targetUri: Uri = if (audioUriStr.isNotBlank()) {
            Uri.parse(audioUriStr)
        } else {
            resolveDefaultAlarmUri()
        }

        logger?.log("Audio", "准备播放 uri=$targetUri stream=$streamType loop=$loopAudio")

        // Use platform MediaPlayer directly for system ringtone/settings URIs,
        // and fallback to MediaPlayer if ExoPlayer fails on any custom URI.
        if (audioUriStr.isBlank() || targetUri.authority == "settings") {
            if (playWithMediaPlayer(targetUri, loopAudio, streamType, logger)) {
                _playbackState.value = PlaybackState(
                    isPlaying = true,
                    ruleName = ruleName,
                    sender = sender,
                    body = body,
                    audioTitle = audioTitle
                )
                return
            }
        }

        val usage = when (streamType) {
            AudioStreamType.ALARM -> C.USAGE_ALARM
            AudioStreamType.MEDIA -> C.USAGE_MEDIA
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exoPlayer = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(audioAttributes, false)
            repeatMode = if (loopAudio) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED && !loopAudio) {
                        stopPlayback()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    logger?.log("Audio", "ExoPlayer 播放失败(${error.errorCodeName})，切换 MediaPlayer 兜底")
                    player?.release()
                    player = null
                    val fallbackUri = resolveDefaultAlarmUri()
                    if (!playWithMediaPlayer(targetUri, loopAudio, streamType, logger)) {
                        playWithMediaPlayer(fallbackUri, loopAudio, streamType, logger)
                    }
                }
            })
            setMediaItem(MediaItem.fromUri(targetUri))
            prepare()
            play()
        }

        player = exoPlayer
        _playbackState.value = PlaybackState(
            isPlaying = true,
            ruleName = ruleName,
            sender = sender,
            body = body,
            audioTitle = audioTitle
        )
    }

    private fun resolveDefaultAlarmUri(): Uri {
        val candidates = listOf(
            RingtoneManager.TYPE_ALARM,
            RingtoneManager.TYPE_RINGTONE,
            RingtoneManager.TYPE_NOTIFICATION
        )
        for (type in candidates) {
            val actual = runCatching {
                RingtoneManager.getActualDefaultRingtoneUri(this, type)
            }.getOrNull()
            if (actual != null) return actual
        }
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    }

    private fun playWithMediaPlayer(
        uri: Uri,
        loopAudio: Boolean,
        streamType: AudioStreamType,
        logger: com.one066.smsnotify.data.local.AppDiagnosticLogger?
    ): Boolean {
        return runCatching {
            val platformUsage = when (streamType) {
                AudioStreamType.ALARM -> PlatformAudioAttributes.USAGE_ALARM
                AudioStreamType.MEDIA -> PlatformAudioAttributes.USAGE_MEDIA
            }
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    PlatformAudioAttributes.Builder()
                        .setUsage(platformUsage)
                        .setContentType(PlatformAudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmPlaybackService, uri)
                isLooping = loopAudio
                setOnCompletionListener {
                    if (!loopAudio) stopPlayback()
                }
                setOnErrorListener { _, what, extra ->
                    logger?.log("Audio", "MediaPlayer 错误 what=$what extra=$extra")
                    false
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            true
        }.getOrElse { err ->
            logger?.log("Audio", "MediaPlayer 启动失败: ${err.message}")
            false
        }
    }

    private fun stopPlayback() {
        releasePlayer()
        _playbackState.value = PlaybackState(isPlaying = false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releasePlayer() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        releasePlayer()
        _playbackState.value = PlaybackState(isPlaying = false)
        super.onDestroy()
    }

    private fun buildNotification(
        ruleName: String,
        sender: String,
        body: String,
        hideOnLockScreen: Boolean
    ): Notification {
        val stopIntent = Intent(this, AlarmPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1001,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmActivityIntent = Intent(this, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_RULE_NAME, ruleName)
            putExtra(EXTRA_SENDER, sender)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_HIDE_LOCK_DETAILS, hideOnLockScreen)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            1002,
            alarmActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, SmsNotifyApp.CHANNEL_ALARM_ID)
            .setSmallIcon(R.drawable.ic_notification_music)
            .setContentTitle("短信强提醒：$ruleName")
            .setContentText("$sender: $body")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$sender\n$body"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(
                R.drawable.ic_notification_music,
                "停止响铃",
                stopPendingIntent
            )

        if (hideOnLockScreen) {
            val publicNotification = NotificationCompat.Builder(this, SmsNotifyApp.CHANNEL_ALARM_ID)
                .setSmallIcon(R.drawable.ic_notification_music)
                .setContentTitle("短信强提醒：$ruleName")
                .setContentText("收到匹配短信，解锁后查看详情")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .addAction(
                    R.drawable.ic_notification_music,
                    "停止响铃",
                    stopPendingIntent
                )
                .build()
            builder.setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(publicNotification)
        } else {
            builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        }

        return builder.build()
    }

    companion object {
        private const val NOTIFICATION_ID = 2001
        const val ACTION_START = "com.one066.smsnotify.action.START_ALARM"
        const val ACTION_STOP = "com.one066.smsnotify.action.STOP_ALARM"

        const val EXTRA_RULE_NAME = "extra_rule_name"
        const val EXTRA_SENDER = "extra_sender"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_AUDIO_URI = "extra_audio_uri"
        const val EXTRA_AUDIO_TITLE = "extra_audio_title"
        const val EXTRA_LOOP_AUDIO = "extra_loop_audio"
        const val EXTRA_STREAM_TYPE = "extra_stream_type"
        const val EXTRA_HIDE_LOCK_DETAILS = "extra_hide_lock_details"

        private val _playbackState = MutableStateFlow(PlaybackState())
        val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

        fun createStartIntent(
            context: Context,
            rule: SmsRule,
            sender: String,
            body: String,
            hideOnLockScreen: Boolean = true
        ): Intent = Intent(context, AlarmPlaybackService::class.java).apply {
            action = ACTION_START
            putExtra(EXTRA_RULE_NAME, rule.name)
            putExtra(EXTRA_SENDER, sender)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_AUDIO_URI, rule.audioUri)
            putExtra(EXTRA_AUDIO_TITLE, rule.audioTitle)
            putExtra(EXTRA_LOOP_AUDIO, rule.loopAudio)
            putExtra(EXTRA_STREAM_TYPE, rule.audioStreamType.name)
            putExtra(EXTRA_HIDE_LOCK_DETAILS, hideOnLockScreen)
        }

        fun createStopIntent(context: Context): Intent =
            Intent(context, AlarmPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
    }
}
