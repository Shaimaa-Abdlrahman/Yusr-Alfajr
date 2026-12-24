
package com.yusr.alfajr

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {

    private lateinit var web: WebView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)

        setShowWhenLocked(true)
        setTurnScreenOn(true)

        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true

            setBackgroundColor(0xFF000000.toInt())

            addJavascriptInterface(Bridge(), "Android")

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(v: WebView, url: String) {
                    showAlert(intent)
                }
            }

            loadUrl("file:///android_asset/index.html")
        }

        setContentView(web)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        Scheduler.rescheduleAsync(this)
    }

    override fun onNewIntent(i: Intent) {
        super.onNewIntent(i)
        intent = i
        showAlert(i)
    }

    private fun showAlert(i: Intent) {
        val kind = i.getStringExtra("kind") ?: return
        val name = i.getStringExtra("name") ?: ""

        val ms = when (kind) {
            "adhan" -> 26500
            "iqama" -> 14200
            else -> 8000
        }

        web.evaluateJavascript(
            "nativeAlert('$kind','$name',$ms)",
            null
        )

        i.removeExtra("kind")
    }

    inner class Bridge {

        @JavascriptInterface
        fun deviceType(): String {
            return if (
                packageManager.hasSystemFeature(
                    "android.hardware.type.watch"
                )
            ) {
                "watch"
            } else {
                "phone"
            }
        }

        @JavascriptInterface
        fun sync(json: String) {
            val o = JSONObject(json)

            val e = Scheduler.prefs(this@MainActivity).edit()

            e.putString("msg", o.optString("msg"))
            e.putBoolean("hourly", o.optBoolean("hourly", true))
            e.putBoolean("alerts", o.optBoolean("alerts", true))

            val q = o.getJSONObject("iqama")

            Scheduler.KEYS.forEach {
                e.putInt("iqama_$it", q.optInt(it, 15))
            }

            e.apply()

            Scheduler.reschedule(this@MainActivity)
        }
    }
}
