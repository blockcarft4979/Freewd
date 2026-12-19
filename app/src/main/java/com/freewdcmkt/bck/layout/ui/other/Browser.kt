package com.freewdcmkt.bck.layout.ui.other

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.graphics.Bitmap
import android.util.AttributeSet
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.components.freewd.FreewdBottomSheetDialog
import com.freewdcmkt.bck.components.freewd.FreewdDialogContainer
import com.freewdcmkt.bck.util.TokenManager
import com.freewdcmkt.bck.util.network.downloadRequest

private const val AUTH_HOST = "freewd.top"

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserLayout(url: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    val loadingHint = stringResource(R.string.loading_hint)
    val downloadingHint = stringResource(R.string.downloading_hint)
    var webTitle by remember { mutableStateOf(loadingHint) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isLoading by remember { mutableStateOf(true) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(durationMillis = 250),
        label = "progress"
    )

    var pendingDownloadUrl by remember { mutableStateOf<String?>(null) }
    var pendingContentDisposition by remember { mutableStateOf<String?>(null) }
    var pendingMimeType by remember { mutableStateOf<String?>(null) }
    val isShowDownloadDialog = remember { mutableStateOf(false) }

    if (isShowDownloadDialog.value) {
        FreewdBottomSheetDialog(
            onDismiss = { isShowDownloadDialog.value = false }
        ) { dismissRequest ->
            FreewdDialogContainer.CommonHint(
                title = stringResource(R.string.browser_download_confirm),
                msg = stringResource(R.string.browser_download_confirm_content),
                cancelText = stringResource(R.string.cancel_hint),
                confirmText = stringResource(R.string.confirm_hint),
                onDismiss = {
                    pendingDownloadUrl = null
                    pendingContentDisposition = null
                    pendingMimeType = null
                    dismissRequest()
                },
                onConfirm = {
                    pendingDownloadUrl?.let { downloadUrl ->
                        downloadRequest(
                            downloadManager = downloadManager,
                            downloadingHint = downloadingHint,
                            url = downloadUrl,
                            contentDisposition = pendingContentDisposition,
                            mimeType = pendingMimeType
                        )
                    }
                    pendingDownloadUrl = null
                    pendingContentDisposition = null
                    pendingMimeType = null
                    dismissRequest()
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(webTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_arrow_back_24),
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (isLoading) {
                if (progress <= 0f) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                }
            }

            AndroidView(
                factory = { ctx ->
                    AuthWebView(ctx).apply {
                        authHost = AUTH_HOST
                        tokenProvider = { TokenManager.getToken() }

                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true

                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                progress = newProgress.toFloat()
                                isLoading = newProgress < 100
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                super.onReceivedTitle(view, title)
                                webTitle = title ?: ""
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString() ?: return false
                                val authView = view as? AuthWebView ?: return false
                                if (authView.isAuthUrl(target) &&
                                    target.startsWith("https://", ignoreCase = true)
                                ) {
                                    val token = tokenProvider?.invoke()
                                    if (!token.isNullOrBlank()) {
                                        authView.loadUrlWithHeader(target, token)
                                        return true
                                    }
                                }
                                return false
                            }

                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: Bitmap?
                            ) {
                                super.onPageStarted(view, url, favicon)
                                val token = tokenProvider?.invoke()
                                val authView = view as? AuthWebView
                                if (authView != null &&
                                    !token.isNullOrBlank() &&
                                    url != null &&
                                    authView.isAuthUrl(url)
                                ) {
                                    authView.injectAuthJs(token)
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                                val token = tokenProvider?.invoke()
                                val authView = view as? AuthWebView
                                if (authView != null && !token.isNullOrBlank()) {
                                    authView.injectAuthJs(token)
                                }
                            }
                        }

                        setDownloadListener { url, _, contentDisposition, mimetype, _ ->
                            pendingDownloadUrl = url
                            pendingContentDisposition = contentDisposition
                            pendingMimeType = mimetype
                            isShowDownloadDialog.value = true
                        }

                        loadUrl(url)
                    }
                },
                modifier = Modifier.weight(1f),
                update = { it.loadUrl(url) }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
class AuthWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WebView(context, attrs, defStyleAttr) {

    var authHost: String = ""
    var tokenProvider: (() -> String?)? = null

    override fun loadUrl(url: String) {
        val token = tokenProvider?.invoke()

        if (!token.isNullOrBlank()) {
            injectCookie(token)
        }

        if (!token.isNullOrBlank() && isAuthUrl(url) && url.startsWith("https://", ignoreCase = true)) {
            super.loadUrl(url, mapOf("Authorization" to "Bearer $token"))
        } else {
            super.loadUrl(url)
        }
    }

    fun loadUrlWithHeader(url: String, token: String) {
        injectCookie(token)
        super.loadUrl(url, mapOf("Authorization" to "Bearer $token"))
    }

    fun injectAuthJs(token: String) {
        val safeToken = token.replace("\\", "\\\\").replace("'", "\\'")
        val js = """
            (function() {
                if (window.__AUTH_INJECTED__) return;
                window.__AUTH_INJECTED__ = true;
                var TOKEN = '$safeToken';
                var HOST = '$authHost';
                function shouldAdd(u) {
                    try {
                        var x = new URL(u, location.href);
                        return x.hostname === HOST || x.hostname.endsWith('.' + HOST);
                    } catch(e) { return false; }
                }
                var oFetch = window.fetch;
                window.fetch = function(input, init) {
                    init = init || {};
                    var url = typeof input === 'string' ? input : (input && input.url) || '';
                    if (shouldAdd(url)) {
                        var h = new Headers(init.headers || {});
                        if (!h.has('Authorization')) {
                            h.set('Authorization', 'Bearer ' + TOKEN);
                        }
                        init.headers = h;
                    }
                    return oFetch.call(this, input, init);
                };
                var oOpen = XMLHttpRequest.prototype.open;
                var oSend = XMLHttpRequest.prototype.send;
                XMLHttpRequest.prototype.open = function(m, u) {
                    this.__authUrl = u;
                    return oOpen.apply(this, arguments);
                };
                XMLHttpRequest.prototype.send = function() {
                    if (this.__authUrl && shouldAdd(this.__authUrl)) {
                        try { this.setRequestHeader('Authorization', 'Bearer ' + TOKEN); } catch(e) {}
                    }
                    return oSend.apply(this, arguments);
                };
            })();
        """.trimIndent()
        evaluateJavascript(js, null)
    }

    private fun injectCookie(token: String) {
        CookieManager.getInstance().apply {
            setCookie(
                "https://$authHost",
                "token=$token; Domain=.$authHost; Path=/; Secure; SameSite=Lax"
            )
            flush()
        }
    }

    fun isAuthUrl(url: String): Boolean {
        val host = try {
            url.toUri().host ?: return false
        } catch (e: Exception) {
            return false
        }
        val h = host.lowercase()
        return h == authHost || h.endsWith(".$authHost")
    }
}