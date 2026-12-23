package br.com.estudiosala.salatv

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    companion object {
        // Endereço que o painel carrega. Trocar aqui quando o domínio próprio estiver no ar:
        // const val URL = "https://tv.estudiosala.com.br/"
        const val URL = "https://pamplona-cyber.github.io/sala-tv/"
    }

    private lateinit var web: WebView
    private val handler = Handler(Looper.getMainLooper())
    private var erro = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        web = WebView(this)
        with(web.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        web.isFocusable = true
        web.isFocusableInTouchMode = true
        web.setBackgroundColor(0xFF151614.toInt())

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean = false
            override fun onReceivedError(v: WebView?, req: WebResourceRequest?, err: WebResourceError?) {
                // Sem internet no boot? tenta de novo em 5s.
                if (req != null && req.isForMainFrame) {
                    erro = true
                    handler.postDelayed({ web.loadUrl(URL) }, 5000)
                }
            }
            override fun onPageFinished(v: WebView?, url: String?) { erro = false }
        }

        setContentView(web)
        web.loadUrl(URL)
        web.requestFocus()
    }

    private fun immersive() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }

    override fun onResume() {
        super.onResume()
        immersive()
        if (erro) web.loadUrl(URL)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersive()
    }

    // "Voltar" do controle volta pro menu do painel — nunca fecha o app.
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            web.evaluateJavascript(
                "(function(){ if(window.salaBack){ window.salaBack(); } })();",
                null
            )
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript("(function(){ if(window.salaBack){ window.salaBack(); } })();", null)
        // não chama super: o app não fecha no voltar
    }
}
