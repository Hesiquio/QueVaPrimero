package com.quevaprimero.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.quevaprimero.app.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context).getSnapshot()
                if (prefs.reminderEnabled) {
                    ReminderWorker.scheduleDaily(context, prefs.reminderHour, prefs.reminderMinute)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
