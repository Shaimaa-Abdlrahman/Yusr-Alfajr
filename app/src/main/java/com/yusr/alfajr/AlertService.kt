package com.yusr.alfajr

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator

class AlertService : Service() {
    private var mp: MediaPlayer? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, flags: Int, startId: Int): Int {
        val kind = i?.getStringExtra("kind") ?: "hourly"
        val name = i?.getStringExtra("name") ?: ""
        val msg = Scheduler.prefs(this).getString("msg", "") ?: ""
        val title = when (kind) {
            "adhan" -> "أذان $name"
            "iqama" -> "إقامة $name"
            else -> msg
        }
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("alerts", "الأذان والتنبيهات", NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("kind", kind).putExtra("name", name),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(this, "alerts")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(open, true)
            .setContentIntent(open)
            .build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)

        val pattern = if (kind == "hourly") longArrayOf(0, 400, 150, 400, 150, 700) else longArrayOf(0, 500, 200, 500)
        getSystemService(Vibrator::class.java).vibrate(VibrationEffect.createWaveform(pattern, -1))

        val res = when (kind) {
            "adhan" -> R.raw.adhan
            "iqama" -> R.raw.iqama
            else -> R.raw.chime
        }
        mp?.release()
        mp = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            resources.openRawResourceFd(res).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            prepare()
            setOnCompletionListener { stopSelf() }
            start()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        mp?.release()
        mp = null
    }
}
