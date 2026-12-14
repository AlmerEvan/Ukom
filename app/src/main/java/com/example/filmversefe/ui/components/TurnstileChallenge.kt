package com.example.filmversefe.ui.components

import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.filmversefe.data.api.RetrofitClient

@Composable
fun TurnstileChallenge(
    flow: String,
    resetKey: Int,
    onToken: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentOnToken by rememberUpdatedState(onToken)
    var errorMessage by remember(flow) { mutableStateOf<String?>(null) }
    val currentOnError = rememberUpdatedState<(String) -> Unit>({ message ->
        errorMessage = message
        currentOnToken(null)
    })
    val captchaPageUrl = remember(RetrofitClient.baseUrl, flow) {
        val webBaseUrl = RetrofitClient.baseUrl.substringBeforeLast("api/").trimEnd('/')
        "$webBaseUrl/captcha/$flow"
    }
    val allowedOrigin = remember(captchaPageUrl) { Uri.parse(captchaPageUrl) }

    Column(modifier = modifier.fillMaxWidth()) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            factory = { viewContext ->
                val mainHandler = Handler(Looper.getMainLooper())
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    addJavascriptInterface(
                        TurnstileBridge(
                            tokenCallback = { token ->
                                mainHandler.post {
                                    errorMessage = null
                                    currentOnToken(token)
                                }
                            },
                            errorCallback = { message ->
                                mainHandler.post { currentOnError.value(message) }
                            }
                        ),
                        "FilmVerseTurnstile"
                    )
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest
                        ): Boolean {
                            val url = request.url
                            if (url.scheme == "about") return request.isForMainFrame
                            val host = url.host ?: return true
                            val allowedPage = host.equals(allowedOrigin.host, ignoreCase = true) &&
                                url.scheme.equals(allowedOrigin.scheme, ignoreCase = true) &&
                                url.port == allowedOrigin.port
                            val allowedTurnstile = host.equals("challenges.cloudflare.com", ignoreCase = true) &&
                                url.scheme.equals("https", ignoreCase = true)
                            if (request.isForMainFrame) return !allowedPage
                            return !allowedPage && !allowedTurnstile
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            if (request.isForMainFrame) {
                                mainHandler.post {
                                    currentOnError.value("Could not load CAPTCHA. Check your connection and try again.")
                                }
                            }
                        }
                    }
                    tag = resetKey
                    loadUrl(
                        captchaPageUrl,
                        mapOf("ngrok-skip-browser-warning" to "true")
                    )
                }
            },
            update = { webView ->
                if (webView.tag != resetKey) {
                    webView.tag = resetKey
                    errorMessage = null
                    webView.evaluateJavascript(
                        "window.filmVerseResetTurnstile && window.filmVerseResetTurnstile();",
                        null
                    )
                }
            }
        )

        errorMessage?.let { message ->
            Text(
                text = message,
                fontSize = 12.sp,
                color = Color(0xFFFF8B8B)
            )
        }
    }
}

private class TurnstileBridge(
    private val tokenCallback: (String) -> Unit,
    private val errorCallback: (String) -> Unit
) {
    @JavascriptInterface
    fun onToken(token: String) {
        tokenCallback.invoke(token)
    }

    @JavascriptInterface
    fun onError(message: String) {
        errorCallback.invoke(message)
    }
}
