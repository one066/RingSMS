package com.one066.smsnotify

import android.Manifest
import android.content.ComponentCallbacks2
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.one066.smsnotify.ui.MainViewModel
import com.one066.smsnotify.ui.components.DockIconType
import com.one066.smsnotify.ui.components.DockItem
import com.one066.smsnotify.ui.components.FloatingNavDock
import com.one066.smsnotify.ui.editor.RuleEditorScreen
import com.one066.smsnotify.ui.logs.LogsScreen
import com.one066.smsnotify.ui.rules.RulesScreen
import com.one066.smsnotify.ui.settings.SettingsScreen
import com.one066.smsnotify.ui.theme.SmsNotifyTheme

class MainActivity : ComponentActivity() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isInForeground = false
    private val releaseUiRunnable = Runnable {
        if (!isInForeground && !isFinishing && !isDestroyed) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
            SmsNotifyTheme(preset = selectedTheme) {
                SmsNotifyRoot(viewModel = viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        isInForeground = true
        mainHandler.removeCallbacks(releaseUiRunnable)
    }

    override fun onStop() {
        super.onStop()
        isInForeground = false
        if (!isChangingConfigurations && !isFinishing) {
            mainHandler.removeCallbacks(releaseUiRunnable)
            mainHandler.postDelayed(releaseUiRunnable, BACKGROUND_UI_RELEASE_DELAY_MS)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (!isInForeground && level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND && !isFinishing && !isDestroyed) {
            mainHandler.removeCallbacks(releaseUiRunnable)
            finish()
        }
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(releaseUiRunnable)
        super.onDestroy()
    }

    private companion object {
        const val BACKGROUND_UI_RELEASE_DELAY_MS = 60_000L
    }
}

private object Routes {
    const val RULES = "rules"
    const val LOGS = "logs"
    const val SETTINGS = "settings"
}

@Composable
private fun SmsNotifyRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    var permissionTick by remember { mutableIntStateOf(0) }

    val hasSmsPermission = remember(permissionTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED
    }
    val hasNotificationPermission = remember(permissionTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionTick++
    }

    val requestNeededPermissions = {
        val perms = buildList {
            add(Manifest.permission.RECEIVE_SMS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val isServiceEnabled by viewModel.isServiceEnabled.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val hideLockScreenDetails by viewModel.hideLockScreenDetails.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val dockItems = remember {
        listOf(
            DockItem(
                route = Routes.RULES,
                label = "规则",
                iconType = DockIconType.BELL_WAVE
            ),
            DockItem(
                route = Routes.LOGS,
                label = "记录",
                iconType = DockIconType.PULSE_LOG
            ),
            DockItem(
                route = Routes.SETTINGS,
                label = "设置",
                iconType = DockIconType.SETTINGS_SLIDERS
            )
        )
    }
    val showDock = dockItems.any { it.route == currentRoute }

    fun tabOrder(route: String?): Int = when (route) {
        Routes.RULES -> 0
        Routes.LOGS -> 1
        Routes.SETTINGS -> 2
        else -> 3
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.RULES,
            enterTransition = {
                val from = tabOrder(initialState.destination.route)
                val to = tabOrder(targetState.destination.route)
                val dir = if (to >= from) 1 else -1
                slideInHorizontally(tween(240)) { it / 6 * dir } + fadeIn(tween(220))
            },
            exitTransition = {
                val from = tabOrder(initialState.destination.route)
                val to = tabOrder(targetState.destination.route)
                val dir = if (to >= from) -1 else 1
                slideOutHorizontally(tween(240)) { it / 8 * dir } + fadeOut(tween(180))
            },
            popEnterTransition = {
                slideInHorizontally(tween(240)) { -it / 6 } + fadeIn(tween(220))
            },
            popExitTransition = {
                slideOutHorizontally(tween(240)) { it / 6 } + fadeOut(tween(180))
            },
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.RULES) {
                RulesScreen(
                    rules = rules,
                    channelCount = channels.count { it.enabled },
                    isServiceEnabled = isServiceEnabled,
                    playbackState = playbackState,
                    hasSmsPermission = hasSmsPermission,
                    hasNotificationPermission = hasNotificationPermission,
                    onRequestPermissions = requestNeededPermissions,
                    onToggleService = viewModel::setServiceEnabled,
                    onToggleRule = viewModel::toggleRule,
                    onEditRule = { id -> navController.navigate("editor/$id") },
                    onCreateRule = { navController.navigate("editor/0") },
                    onStopPlayback = viewModel::stopPlayback
                )
            }

            composable(Routes.LOGS) {
                LogsScreen(
                    logs = logs,
                    onClearTestLogs = viewModel::clearTestLogs,
                    onClearAllLogs = viewModel::clearLogs
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    channels = channels,
                    selectedTheme = selectedTheme,
                    hideLockScreenDetails = hideLockScreenDetails,
                    hasSmsPermission = hasSmsPermission,
                    hasNotificationPermission = hasNotificationPermission,
                    diagnosticStats = viewModel.getDiagnosticStats(),
                    onGetDiagnosticLog = viewModel::getDiagnosticLogText,
                    onClearDiagnosticLogs = viewModel::clearDiagnosticLogs,
                    onSelectTheme = viewModel::setSelectedTheme,
                    onToggleHideLockScreenDetails = viewModel::setHideLockScreenDetails,
                    onRequestPermissions = requestNeededPermissions,
                    onSaveChannel = viewModel::saveChannel,
                    onDeleteChannel = viewModel::deleteChannel,
                    onToggleChannel = viewModel::toggleChannel,
                    onTestChannel = viewModel::testChannel
                )
            }

            composable(
                route = "editor/{ruleId}",
                arguments = listOf(navArgument("ruleId") { type = NavType.LongType })
            ) { backStackEntry ->
                val ruleId = backStackEntry.arguments?.getLong("ruleId") ?: 0L
                RuleEditorScreen(
                    ruleId = ruleId,
                    availableChannels = channels,
                    loadRule = viewModel::getRuleById,
                    onSave = { rule ->
                        viewModel.saveRule(rule) {
                            navController.popBackStack()
                        }
                    },
                    onAutoSave = { rule, onSavedId ->
                        viewModel.saveRule(rule, onSavedId)
                    },
                    onDelete = { rule ->
                        viewModel.deleteRule(rule)
                        navController.popBackStack()
                    },
                    onTriggerTest = viewModel::testDraftRule,
                    onNavigateToChannels = {
                        navController.navigate(Routes.SETTINGS)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showDock) {
            val scrimColor = MaterialTheme.colorScheme.background
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(128.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                scrimColor.copy(alpha = 0.78f),
                                scrimColor.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            FloatingNavDock(
                items = dockItems,
                selectedRoute = currentRoute,
                onSelect = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.RULES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
