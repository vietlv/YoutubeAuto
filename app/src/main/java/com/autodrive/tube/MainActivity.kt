package com.autodrive.tube

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.json.JSONObject

class MainActivity : AppCompatActivity(), MediaBridgeHub.WebCommandListener {

    private lateinit var webView: WebView
    private var speechRecognizer: SpeechRecognizer? = null

    private val requestRuntimePermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        webView.reload()
    }

    private val requestMicPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startNativeVoiceRecognition(BuildConfig.DEFAULT_VOICE_LANG)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()
        requestAudioFocus()
        ensurePermissions()

        startService(Intent(this, AutoDriveMediaService::class.java))
        MediaBridgeHub.webListener = this

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.setGeolocationEnabled(true)
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            settings.userAgentString = settings.userAgentString + " AutoDriveCar/1.0"

            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        val retryHtml = """
                            <html><body style="background:#0B0D11;color:#F8FAFC;font-family:sans-serif;display:flex;flex-direction:column;align-items:center;justify-content:center;height:100vh;margin:0;text-align:center;">
                            <h2>Đang chờ kết nối mạng trên xe...</h2>
                            <p style="color:#94A3B8;">Kiểm tra Wi-Fi hoặc 4G rồi nhấn Thử lại</p>
                            <button onclick="location.href='${BuildConfig.WEB_APP_URL}'" style="margin-top:16px;padding:14px 28px;font-size:16px;border:none;border-radius:12px;background:#DC2626;color:#fff;">Thử lại</button>
                            </body></html>
                        """.trimIndent()
                        view?.loadDataWithBaseURL(null, retryHtml, "text/html", "UTF-8", null)
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    request.grant(request.resources)
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String?,
                    callback: GeolocationPermissions.Callback?
                ) {
                    callback?.invoke(origin, true, false)
                }
            }

            addJavascriptInterface(AndroidVoiceBridge(), "AndroidVoiceBridge")
            addJavascriptInterface(AndroidMediaBridge(), "AndroidMediaBridge")
            addJavascriptInterface(AndroidCarBridge(), "AndroidCarBridge")
        }

        setContentView(webView)
        webView.loadUrl(BuildConfig.WEB_APP_URL)
    }

    private fun ensurePermissions() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.RECORD_AUDIO)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
            needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (needed.isNotEmpty()) {
            requestRuntimePermissions.launch(needed.toTypedArray())
        }
    }

    private fun requestAudioFocus() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build()
                )
                .build()
            audioManager.requestAudioFocus(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    onMediaCommand("toggle", null)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    onMediaCommand("play", null)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    onMediaCommand("pause", null)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    onMediaCommand("next", null)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    onMediaCommand("previous", null)
                    return true
                }
                KeyEvent.KEYCODE_VOICE_ASSIST -> {
                    startNativeVoiceRecognition(BuildConfig.DEFAULT_VOICE_LANG)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun hideSystemBars() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        )
    }

    override fun onMediaCommand(action: String, query: String?) {
        val payload = JSONObject().apply {
            put("action", action)
            if (!query.isNullOrBlank()) put("query", query)
        }
        val js = "window.onAndroidMediaCommand && window.onAndroidMediaCommand(" + payload.toString() + ");"
        webView.post { webView.evaluateJavascript(js, null) }
    }

    private fun startNativeVoiceRecognition(lang: String) {
        runOnUiThread {
            if (!SpeechRecognizer.isRecognitionAvailable(this)) return@runOnUiThread
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onError(error: Int) {
                        dispatchVoiceToWeb("", error.toString())
                    }
                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull().orEmpty()
                        dispatchVoiceToWeb(text, null)
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer?.startListening(intent)
        }
    }

    private fun dispatchVoiceToWeb(transcript: String, error: String?) {
        val payload = JSONObject().apply {
            put("transcript", transcript)
            if (error != null) put("error", error)
        }
        val js = "window.onNativeVoiceResult && window.onNativeVoiceResult(" + payload.toString() + ");"
        webView.post { webView.evaluateJavascript(js, null) }
    }

    inner class AndroidVoiceBridge {
        @JavascriptInterface
        fun startVoiceSearch(lang: String) {
            if (ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                startNativeVoiceRecognition(lang)
            } else {
                requestMicPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    inner class AndroidMediaBridge {
        @JavascriptInterface
        fun syncNowPlaying(
            videoId: String,
            title: String,
            author: String,
            thumbnailUrl: String,
            isPlaying: Boolean,
            positionMs: Long,
            durationMs: Long
        ) {
            MediaBridgeHub.updateFromWeb(
                videoId,
                title,
                author,
                thumbnailUrl,
                isPlaying,
                positionMs,
                durationMs
            )
        }
    }

    inner class AndroidCarBridge {
        @JavascriptInterface
        fun openPhoneDialer() {
            runOnUiThread {
                try {
                    startActivity(Intent(Intent.ACTION_DIAL))
                } catch (_: Exception) {
                }
            }
        }

        @JavascriptInterface
        fun openExternalMaps(query: String) {
            runOnUiThread {
                try {
                    val uri = if (query.isNotBlank()) {
                        Uri.parse("geo:0,0?q=" + Uri.encode(query))
                    } else {
                        Uri.parse("geo:0,0")
                    }
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (_: Exception) {
                }
            }
        }

        @JavascriptInterface
        fun setNightDimmer(enabled: Boolean) {
            runOnUiThread {
                val lp = window.attributes
                lp.screenBrightness = if (enabled) 0.18f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = lp
            }
        }
    }

    override fun onDestroy() {
        if (MediaBridgeHub.webListener === this) {
            MediaBridgeHub.webListener = null
        }
        speechRecognizer?.destroy()
        webView.destroy()
        super.onDestroy()
    }
}
