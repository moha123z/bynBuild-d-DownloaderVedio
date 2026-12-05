package com.vdl.app

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val wv = WebView(this)
        wv.settings.javaScriptEnabled = true
        wv.settings.domStorageEnabled = true
        wv.settings.userAgentString =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
        wv.webViewClient = WebViewClient()
        wv.loadUrl("https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fm.youtube.com%2F")

        val save = Button(this).apply {
            text = "تم — حفظ الجلسة"
            setOnClickListener {
                val n = Engine.saveCookies(this@LoginActivity)
                Toast.makeText(
                    this@LoginActivity,
                    if (n > 0) "تم حفظ الجلسة ✅" else "لم يتم تسجيل الدخول بعد. سجّل دخولك ثم اضغط تم.",
                    Toast.LENGTH_LONG
                ).show()
                if (n > 0) finish()
            }
        }
        val clear = Button(this).apply {
            text = "مسح الجلسة"
            setOnClickListener {
                Engine.clearCookies(this@LoginActivity)
                CookieManager.getInstance().removeAllCookies(null)
                Toast.makeText(this@LoginActivity, "تم مسح الجلسة", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(save, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(clear, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            fitsSystemWindows = true
            addView(bar)
            addView(wv, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        setContentView(root)
    }
}
