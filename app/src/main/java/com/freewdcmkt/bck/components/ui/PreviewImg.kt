package com.freewdcmkt.bck.components.ui

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil3.compose.SubcomposeAsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.toBitmap
import com.freewdcmkt.bck.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.engawapg.lib.zoomable.rememberZoomState
import net.engawapg.lib.zoomable.zoomable
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreviewImgUi(url: String, onDismiss: () -> Unit) {
    if (url.isEmpty()) return

    val context = LocalContext.current
    val zoomState = rememberZoomState()
    val scale = zoomState.scale
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    // === 国际化字符串 ===
    val successMsg = stringResource(R.string.save_to_album_success)
    val failedMsg = stringResource(R.string.save_to_album_failed)
    val permissionMsg = stringResource(R.string.save_to_album_permission_required)

    val containerSize = LocalWindowInfo.current.containerSize
    val maxScale = 3f
    val targetWidth = remember(containerSize.width) {
        (containerSize.width * maxScale).toInt().coerceAtLeast(1)
    }

    val imageRequest = remember(url, targetWidth) {
        ImageRequest.Builder(context)
            .data(url)
            .size(targetWidth)
            .precision(Precision.EXACT)
            .allowHardware(false)
            .build()
    }

    // 保存逻辑封装，避免重复代码
    fun doSave() {
        if (isSaving) return
        scope.launch {
            isSaving = true
            val ok = saveImageToGallery(context, url)
            isSaving = false
            Toast.makeText(context, if (ok) successMsg else failedMsg, Toast.LENGTH_SHORT).show()
        }
    }

    // Android 9 (API 28) 及以下需要动态申请 WRITE_EXTERNAL_STORAGE
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            doSave()
        } else {
            Toast.makeText(context, permissionMsg, Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        )
    ) {
        val view = LocalView.current
        var backProgress by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(Unit) {
            (view.parent as? DialogWindowProvider)?.window?.let { window ->
                window.setWindowAnimations(0)
                window.setDimAmount(0f)
            }
        }

        DisposableEffect(Unit) {
            val window = (view.parent as? DialogWindowProvider)?.window
            val controller = window?.let {
                WindowCompat.getInsetsController(it, it.decorView)
            }
            controller?.let {
                it.hide(WindowInsetsCompat.Type.systemBars())
                it.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            onDispose {
                controller?.show(WindowInsetsCompat.Type.systemBars())
            }
        }

        PredictiveBackHandler(enabled = scale <= 1f) { progress ->
            try {
                progress.collect { event ->
                    backProgress = event.progress
                }
                onDismiss()
            } catch (e: CancellationException) {
                backProgress = 0f
            }
        }

        val bgAlpha = (1f - backProgress * 1.3f).coerceIn(0f, 1f)
        val exitScale = 1f - backProgress * 0.15f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = bgAlpha))
//                .pointerInput(scale) {
//                    detectTapGestures(
//                        onTap = { if (scale <= 1f) onDismiss() },
//                        onLongPress = {
//                            val needPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
//                            if (needPermission &&
//                                ContextCompat.checkSelfPermission(
//                                    context, Manifest.permission.WRITE_EXTERNAL_STORAGE
//                                ) != PackageManager.PERMISSION_GRANTED
//                            ) {
//                                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
//                            } else {
//                                doSave()
//                            }
//                        }
//                    )
//                },
            ,
            contentAlignment = Alignment.Center
        ) {
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = stringResource(R.string.image_hint),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = exitScale
                        scaleY = exitScale
                    }
                    .zoomable(
                        zoomState,
                        onTap = {
                            // 实时读 zoomState.scale，而不是捕获的 scale
                            if (zoomState.scale <= 1f) onDismiss()
                        },
                        onLongPress = {
                            val needPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
                            if (needPermission &&
                                ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.WRITE_EXTERNAL_STORAGE
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else {
                                doSave()
                            }
                        }),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingIndicator(modifier = Modifier.size(48.dp))
                    }
                },
                onSuccess = { state ->
                    state.painter.intrinsicSize.takeIf { it.isSpecified }?.let {
                        zoomState.setContentSize(it)
                    }
                },
                error = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.load_error_hint),
                            color = Color.White
                        )
                    }
                }
            )
        }
    }
}

suspend fun saveImageToGallery(
    context: Context,
    imageUrl: String
): Boolean = withContext(Dispatchers.IO) {
    try {
        // 1. 用 Coil 下载原图
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .allowHardware(false)   // 必须关闭硬件加速，否则 toBitmap() 可能失败
            .build()
        val result = context.imageLoader.execute(request)
        val bitmap = (result as? SuccessResult)?.image?.toBitmap() ?: return@withContext false

        val fileName = "IMG_${System.currentTimeMillis()}.jpg"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+：通过 MediaStore 写入，无需权限
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/Freewd"
                )
            }
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
            ) ?: return@withContext false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
        } else {
            // Android 9 及以下：写入公共 Pictures 目录（需 WRITE_EXTERNAL_STORAGE 权限）
            val dir =
                Environment.getExternalStoragePublicDirectory("${Environment.DIRECTORY_PICTURES}/Freewd")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            // 必须通知媒体库扫描，否则系统相册不会立刻显示
            MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf("image/jpeg"),
                null
            )
        }
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}