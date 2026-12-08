package com.one066.smsnotify.ui.alarm

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.one066.smsnotify.SmsNotifyApp
import com.one066.smsnotify.service.AlarmPlaybackService
import com.one066.smsnotify.ui.components.BreathingSonarOrb
import com.one066.smsnotify.ui.components.GlassDepthCard
import com.one066.smsnotify.ui.theme.AppThemePreset
import com.one066.smsnotify.ui.theme.AuroraPalette
import com.one066.smsnotify.ui.theme.SmsNotifyTheme

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enableLockScreenDisplay()

        val ruleName = intent.getStringExtra(AlarmPlaybackService.EXTRA_RULE_NAME) ?: "短信提醒"
        val rawSender = intent.getStringExtra(AlarmPlaybackService.EXTRA_SENDER) ?: ""
        val rawBody = intent.getStringExtra(AlarmPlaybackService.EXTRA_BODY) ?: ""
        val hideOnLockScreen = intent.getBooleanExtra(AlarmPlaybackService.EXTRA_HIDE_LOCK_DETAILS, true)
        val isLocked = getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true
        val shouldMask = hideOnLockScreen && isLocked
        val sender = if (shouldMask) "" else rawSender
        val body = if (shouldMask) "已开启锁屏隐私保护，请解锁后在「记录」中查看短信详情" else rawBody

        val settingsStore = (application as? SmsNotifyApp)?.container?.settingsStore

        setContent {
            val selectedTheme by (settingsStore?.selectedTheme?.collectAsStateWithLifecycle(
                initialValue = AppThemePreset.FRESH
            ) ?: androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(AppThemePreset.FRESH)
            })
            SmsNotifyTheme(preset = selectedTheme, darkTheme = true) {
                AlarmFullScreenContent(
                    preset = selectedTheme,
                    ruleName = ruleName,
                    sender = sender,
                    body = body,
                    onStop = {
                        startService(AlarmPlaybackService.createStopIntent(this))
                        finish()
                    }
                )
            }
        }
    }

    private fun enableLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            getSystemService(KeyguardManager::class.java)?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }
}

@Composable
private fun AlarmFullScreenContent(
    preset: AppThemePreset,
    ruleName: String,
    sender: String,
    body: String,
    onStop: () -> Unit
) {
    val nightBase = Color(0xFF0A0D12)
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            nightBase,
            lerp(nightBase, preset.containerDark, 0.72f),
            lerp(nightBase, preset.endColor, 0.36f)
        )
    )
    val accentColor = preset.primaryDark
    val cardColor = lerp(Color(0xFF11161D), preset.containerDark, 0.32f).copy(alpha = 0.92f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(24.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BreathingSonarOrb(
                active = true,
                color = accentColor,
                modifier = Modifier.size(132.dp)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = ruleName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            if (sender.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "来自 $sender",
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor
                )
            }
        }

        GlassDepthCard(
            containerColor = cardColor,
            glowColor = accentColor,
            elevation = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = body.ifBlank { "命中短信提醒规则" },
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(22.dp)
            )
        }

        Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(
                containerColor = AuroraPalette.Coral,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Icon(Icons.Rounded.Stop, contentDescription = null)
            Text(
                text = "  停止响铃",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
