package com.freewdcmkt.bck.layout.ui.other

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.webkit.WebChromeClient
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
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.components.freewd.FreewdBottomSheetDialog
import com.freewdcmkt.bck.components.freewd.FreewdDialogContainer
import com.freewdcmkt.bck.util.network.downloadRequest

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

    // ★ 新增：暂存待下载的参数
    var pendingDownloadUrl by remember { mutableStateOf<String?>(null) }
    var pendingContentDisposition by remember { mutableStateOf<String?>(null) }
    var pendingMimeType by remember { mutableStateOf<String?>(null) }

    val isShowDownloadDialog = remember { mutableStateOf(false) }

    // 对话框：使用暂存的参数
    if (isShowDownloadDialog.value) {
        FreewdBottomSheetDialog(
            onDismiss = {
                isShowDownloadDialog.value = false
                // 清空暂存参数（可选）
                pendingDownloadUrl = null
                pendingContentDisposition = null
                pendingMimeType = null
            })
        { dismissRequest ->
            FreewdDialogContainer.CommonHint(
                title = stringResource(R.string.browser_download_confirm),
                msg = stringResource(R.string.browser_download_confirm_content),
                cancelText = stringResource(R.string.cancel_hint),
                confirmText = stringResource(R.string.confirm_hint),
                onDismiss = {
                    // isShowDownloadDialog.value = false
                    pendingDownloadUrl = null
                    pendingContentDisposition = null
                    pendingMimeType = null
                    dismissRequest()
                },
                onConfirm = {
                    // ★ 确认后调用带参数的 downloadRequest
                    pendingDownloadUrl?.let { downloadUrl ->
                        downloadRequest(
                            downloadManager = downloadManager,
                            downloadingHint = downloadingHint,
                            url = downloadUrl,
                            contentDisposition = pendingContentDisposition,
                            mimeType = pendingMimeType
                        )
                    }
                    //isShowDownloadDialog.value = false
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
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        // ★ 合并两个 WebChromeClient 为一个，避免覆盖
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
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                            }
                        }
                        setDownloadListener { url, _, contentDisposition, mimetype, _ ->
                            // ★ 保存下载参数，然后显示确认对话框
                            pendingDownloadUrl = url
                            pendingContentDisposition = contentDisposition
                            pendingMimeType = mimetype
                            isShowDownloadDialog.value = true
                        }
                        loadUrl(url)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}