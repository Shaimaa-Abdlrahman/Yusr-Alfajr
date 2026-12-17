package com.yusr.alfajr

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val kind = i.getStringExtra("kind") ?: return
        if (kind == "refresh") {
            val r = goAsync()
            Thread { Scheduler.reschedule(c); r.finish() }.start()
            return
        }
        val p = Scheduler.prefs(c)
        if (kind == "hourly" && !p.getBoolean("hourly", true)) return
        if (kind != "hourly" && !p.getBoolean("alerts", true)) return
        c.startForegroundService(Intent(c, AlertService::class.java).putExtras(i))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val r = goAsync()
        Thread { Scheduler.reschedule(c); r.finish() }.start()
    }
}
