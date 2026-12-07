package com.one066.smsnotify.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.one066.smsnotify.SmsNotifyApp
import com.one066.smsnotify.domain.model.IncomingSms
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        // Merge multipart SMS by originating address
        val groupedBySender = linkedMapOf<String, StringBuilder>()
        var latestTimestamp = System.currentTimeMillis()

        for (sms in messages) {
            val sender = sms.displayOriginatingAddress ?: sms.originatingAddress ?: "未知号码"
            val bodyPart = sms.displayMessageBody ?: sms.messageBody ?: ""
            groupedBySender.getOrPut(sender) { StringBuilder() }.append(bodyPart)
            if (sms.timestampMillis > 0) {
                latestTimestamp = sms.timestampMillis
            }
        }

        val app = context.applicationContext as? SmsNotifyApp ?: return
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                for ((sender, bodyBuilder) in groupedBySender) {
                    app.container.actionDispatcher.processIncomingSms(
                        IncomingSms(
                            sender = sender,
                            body = bodyBuilder.toString(),
                            timestamp = latestTimestamp
                        )
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
