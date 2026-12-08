package com.one066.smsnotify.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.one066.smsnotify.SmsNotifyApp

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val app = context.applicationContext as? SmsNotifyApp ?: return
            app.container.diagnosticLogger.log("Boot", "收到系统自启广播: $action")
        }
    }
}
