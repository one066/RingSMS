package com.one066.smsnotify

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.one066.smsnotify.ui.components.DockItem
import com.one066.smsnotify.ui.components.FloatingNavDock
import com.one066.smsnotify.ui.editor.RuleEditorScreen
import com.one066.smsnotify.ui.logs.LogsScreen
import com.one066.smsnotify.ui.rules.RulesScreen
import com.one066.smsnotify.ui.settings.SettingsScreen
import com.one066.smsnotify.ui.theme.SmsNotifyTheme

class MainActivity : ComponentActivity() {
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
            add(Manifest.permission.READ_SMS)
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
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val dockItems = remember {
        listOf(
            DockItem(Routes.RULES, "规则", Icons.AutoMirrored.Rounded.Rule),
            DockItem(Routes.LOGS, "记录", Icons.Rounded.History),
            DockItem(Routes.SETTINGS, "渠道", Icons.Rounded.Tune)
        )
    }
    val showDock = dockItems.any { it.route == currentRoute }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.RULES,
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
                    onClearLogs = viewModel::clearLogs
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    channels = channels,
                    selectedTheme = selectedTheme,
                    hasSmsPermission = hasSmsPermission,
                    hasNotificationPermission = hasNotificationPermission,
                    diagnosticStats = viewModel.getDiagnosticStats(),
                    onGetDiagnosticLog = viewModel::getDiagnosticLogText,
                    onClearDiagnosticLogs = viewModel::clearDiagnosticLogs,
                    onSelectTheme = viewModel::setSelectedTheme,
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
                    onDelete = { rule ->
                        viewModel.deleteRule(rule)
                        navController.popBackStack()
                    },
                    onTriggerTest = viewModel::testDraftRule,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showDock) {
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
