package com.mybudget.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = false
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(BudgetBridge(), "BudgetNative")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    inner class BudgetBridge {
        @JavascriptInterface
        fun loadState(): String = BudgetStore.load(this@MainActivity).toString()

        @JavascriptInterface
        fun saveState(raw: String): Boolean {
            return try {
                BudgetStore.save(this@MainActivity, JSONObject(raw))
                true
            } catch (_: Exception) { false }
        }

        @JavascriptInterface
        fun addExpense(amount: Double, category: String, note: String): Boolean =
            BudgetStore.addExpense(this@MainActivity, amount, category, note)
    }
}
