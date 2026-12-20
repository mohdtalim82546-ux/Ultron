package com.ultron.ai

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.allowFileAccess = true

        webView.webViewClient = object : WebViewClient() {
    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: android.webkit.WebResourceRequest?
    ): Boolean {
        val url = request?.url?.toString() ?: return false
        if (url.startsWith("intent:") || url.startsWith("tel:") || url.startsWith("sms:") || url.startsWith("mailto:") || url.contains("youtube.com") || url.contains("youtu.be") || url.contains("whatsapp.com") || url.contains("instagram.com")) {
            
            try {
                val intent = if (url.startsWith("intent:")) {
                    android.content.Intent.parseUri(url, android.content.Intent.URI_INTENT_SCHEME)
                } else {
                    android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                }
                startActivity(intent)
                return true
            } catch (e: Exception) {
                e.printStackTrace()
                return true
            }
        }
        return false
    }
}

        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    request.grant(request.resources)
                }
            }
        }

        webView.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")
    }

    class AndroidBridge(private val activity: Activity) {

        @JavascriptInterface
        fun showToast(msg: String) {
            activity.runOnUiThread {
                Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun openApp(packageName: String) {
            val intent = activity.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                activity.startActivity(intent)
            } else {
                showToast("App not found: $packageName")
            }
        }

        @JavascriptInterface
        fun makeCall(number: String) {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            activity.startActivity(intent)
        }

        @JavascriptInterface
        fun toggleTorch(on: Boolean) {
            try {
                val cm = activity.getSystemService(CameraManager::class.java)
                val camId = cm.cameraIdList[0]
                cm.setTorchMode(camId, on)
            } catch (e: Exception) {
                showToast("Torch error")
            }
        }

        @JavascriptInterface
        fun openOverlaySettings() {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${activity.packageName}")
            )
            activity.startActivity(intent)
        }
            @JavascriptInterface
    fun openCamera() {
        try {
            val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
            activity.startActivity(intent)
        } catch (e: Exception) {
            showToast("Camera error")
        }
    }

    @JavascriptInterface
    fun openYouTube() {
        openApp("com.google.android.youtube")
    }

    @JavascriptInterface
    fun startFloatingOverlay() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(activity)
        ) {
            openOverlaySettings()
            return
        }
        val intent = Intent(activity, FloatingIconService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            activity.startForegroundService(intent)
        } else {
            activity.startService(intent)
        }
        showToast("Ultron Floating Icon ON")
    }

    }
}
