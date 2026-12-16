package com.lingo.turkiye

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.webkit.*
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.lingo.turkiye.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Tam ekran / edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemUI()

        // Ekran kapanmasını engelle (oyun sırasında)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        webView = binding.webView
        setupWebView()

        // Geri tuşu: önce WebView geçmişini dene
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })

        // Oyunu yükle (assets klasöründen)
        webView.loadUrl("file:///android_asset/lingo.html")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            // JavaScript zorunlu (oyun mantığı JS'de)
            javaScriptEnabled = true

            // DOM Storage (localStorage için — opsiyonel ama önerilir)
            domStorageEnabled = true

            // Karakter kodlaması
            defaultTextEncodingName = "UTF-8"

            // Zoom devre dışı — oyun sabit boyut bekliyor
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false

            // Yerel dosyalardan fetch() çağrısına izin ver
            allowFileAccess = true
            allowContentAccess = true

            // Mixed content: assets'ten yüklüyoruz, TDK HTTPS — güvenli
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

            // Cache — offline modda assets zaten çalışıyor
            cacheMode = WebSettings.LOAD_DEFAULT

            // Viewport desteği
            useWideViewPort = true
            loadWithOverviewMode = true

            // Media autoplay (confetti animasyonları için)
            mediaPlaybackRequiresUserGesture = false
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                return when {
                    // Oyun içi dosyalar WebView'de açılsın
                    url.startsWith("file://") -> false
                    // TDK API çağrıları WebView'de yapılsın
                    url.startsWith("https://sozluk.gov.tr") -> false
                    // Diğer harici linkleri tarayıcıya gönder
                    else -> {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        true
                    }
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                // Sadece ana sayfa hatalarını bildir
                if (request?.isForMainFrame == true) {
                    Toast.makeText(
                        this@MainActivity,
                        "Sayfa yüklenemedi: ${error?.description}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            // JavaScript alert/confirm/prompt desteklenmesi için
            override fun onJsAlert(
                view: WebView?,
                url: String?,
                message: String?,
                result: JsResult?
            ): Boolean {
                result?.confirm()
                return true
            }

            override fun onJsConfirm(
                view: WebView?,
                url: String?,
                message: String?,
                result: JsResult?
            ): Boolean {
                result?.confirm()
                return true
            }

            // Konsol mesajlarını logcat'e yönlendir
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                android.util.Log.d(
                    "LingoJS",
                    "${consoleMessage?.message()} -- ${consoleMessage?.sourceId()}:${consoleMessage?.lineNumber()}"
                )
                return true
            }
        }
    }

    private fun hideSystemUI() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        hideSystemUI()
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
