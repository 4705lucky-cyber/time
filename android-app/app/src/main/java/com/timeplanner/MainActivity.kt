package com.timeplanner

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray

class MainActivity : Activity() {
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(TimeBridge(), "TimeAndroid")
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class TimeBridge {
        @JavascriptInterface
        fun onScheduleChanged(json: String) {
            val safeJson = try { JSONArray(json).toString() } catch (_: Exception) { "[]" }
            getSharedPreferences("time_widget", MODE_PRIVATE).edit()
                .putString("schedule_json", safeJson).apply()
            runOnUiThread {
                val manager = AppWidgetManager.getInstance(this@MainActivity)
                val ids = manager.getAppWidgetIds(ComponentName(this@MainActivity, TimeTableWidgetProvider::class.java))
                ids.forEach { TimeTableWidgetProvider.updateWidget(this@MainActivity, manager, it) }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
