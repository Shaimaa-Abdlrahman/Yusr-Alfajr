package com.yusr.alfajr

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Scheduler {
    val KEYS = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    private val NAMES = mapOf("Fajr" to "الفجر", "Dhuhr" to "الظهر", "Asr" to "العصر", "Maghrib" to "المغرب", "Isha" to "العشاء")
    private val FALLBACK = mapOf("Fajr" to "05:10", "Dhuhr" to "11:36", "Asr" to "14:15", "Maghrib" to "16:34", "Isha" to "18:01")
    private val DEFAULT_IQAMA = mapOf("Fajr" to 20, "Dhuhr" to 15, "Asr" to 15, "Maghrib" to 10, "Isha" to 15)

    fun prefs(c: Context) = c.getSharedPreferences("cfg", Context.MODE_PRIVATE)
    fun rescheduleAsync(c: Context) { Thread { reschedule(c) }.start() }

    private fun parse(s: String): Map<String, String> {
        val o = JSONObject(s)
        return KEYS.associateWith { o.getString(it) }
    }

    private fun times(c: Context): Map<String, String> {
        val p = prefs(c)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (p.getString("date", "") == today) p.getString("times", null)?.let { return parse(it) }
        try {
            val con = URL("https://api.aladhan.com/v1/timingsByCity?city=Idlib&country=Syria&method=4").openConnection() as HttpURLConnection
            con.connectTimeout = 10000
            con.readTimeout = 10000
            val tm = JSONObject(con.inputStream.bufferedReader().readText()).getJSONObject("data").getJSONObject("timings")
            val o = JSONObject()
            KEYS.forEach { o.put(it, tm.getString(it).take(5)) }
            p.edit().putString("date", today).putString("times", o.toString()).apply()
            return parse(o.toString())
        } catch (_: Exception) {}
        return p.getString("times", null)?.let { parse(it) } ?: FALLBACK
    }

    @Synchronized
    fun reschedule(c: Context) {
        val p = prefs(c)
        val t = times(c)
        val am = c.getSystemService(AlarmManager::class.java)
        val now = System.currentTimeMillis()

        fun cal(h: Int, m: Int, plusMin: Int = 0, plusDay: Int = 0): Long = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, plusDay)
            set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, plusMin)
        }.timeInMillis

        fun slot(id: Int, time: Long, kind: String, name: String = "") {
            val pi = PendingIntent.getBroadcast(
                c, id, Intent(c, AlarmReceiver::class.java).putExtra("kind", kind).putExtra("name", name),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
            if (time <= now) return
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
            else
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
        }

        KEYS.forEachIndexed { i, k ->
            val (h, m) = t[k]!!.split(":").map { it.toInt() }
            slot(1 + i, cal(h, m), "adhan", NAMES[k]!!)
            slot(11 + i, cal(h, m, p.getInt("iqama_$k", DEFAULT_IQAMA[k]!!)), "iqama", NAMES[k]!!)
        }
        // Three reminders at random times each day between 09:00 and 22:00.
        // Keep today's chosen times stable when settings are synchronized.
        val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val savedDay = p.getString("random_day", "")
        val randomTimes = if (savedDay == dayKey) {
            runCatching {
                org.json.JSONArray(p.getString("random_times", "[]"))
                    .let { a -> (0 until a.length()).map { a.getLong(it) } }
            }.getOrDefault(emptyList())
        } else emptyList()
        val chosenTimes = if (randomTimes.size == 3) randomTimes else {
            val start = cal(9, 0)
            val end = cal(22, 0) - 1
            val candidates = mutableListOf<Long>()
            val rng = java.util.Random()
            while (candidates.size < 3) {
                val candidate = start + (rng.nextDouble() * (end - start)).toLong()
                if (candidates.all { kotlin.math.abs(it - candidate) >= 2 * 60 * 60 * 1000L }) candidates.add(candidate)
            }
            candidates.sorted().also { values ->
                val array = org.json.JSONArray()
                values.forEach { array.put(it) }
                p.edit().putString("random_day", dayKey).putString("random_times", array.toString()).apply()
            }
        }
        chosenTimes.forEachIndexed { index, time -> slot(200 + index, time, "hourly") }
        slot(99, cal(0, 5, plusDay = 1), "refresh")
    }
}
