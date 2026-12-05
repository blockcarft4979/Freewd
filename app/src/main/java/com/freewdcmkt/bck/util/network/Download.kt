package com.freewdcmkt.bck.util.network

import android.app.DownloadManager
import android.net.Uri
import android.os.Environment
import androidx.core.net.toUri

fun downloadRequest(
    downloadManager: DownloadManager,
    downloadingHint: String?,
    url: String,
    contentDisposition: String?,
    mimeType: String?
) {
    try {
        val fileName = parseFileName(contentDisposition, url)
        val request = DownloadManager.Request(url.toUri())
            .setTitle(fileName)                          // 通知栏显示的标题
            .setDescription(downloadingHint?:"Downloading")               // 通知栏描述
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED) // 显示通知并完成后通知
            .setDestinationInExternalPublicDir(          // 保存到公共 Downloads 文件夹
                Environment.DIRECTORY_DOWNLOADS,
                fileName
            )
            .setAllowedOverMetered(true)                 // 允许移动网络下载
            .setAllowedOverRoaming(false)                // 不允许漫游时下载

        // 如果有 MIME 类型则设置，帮助系统识别
        if (!mimeType.isNullOrBlank()) {
            request.setMimeType(mimeType)
        }

        // 加入下载队列
        downloadManager.enqueue(request)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun parseFileName(contentDisposition: String?, url: String): String {
    // 尝试从 Content-Disposition 中提取 filename*=UTF-8''xxx 或 filename="xxx"
    contentDisposition?.let { cd ->
        val regex = Regex("""filename\*?=(?:UTF-8'')?"?([^;"]+)"?""")
        val match = regex.find(cd)
        if (match != null) {
            return Uri.decode(match.groupValues[1])
        }
    }
    // 回退：从 URL 最后一段提取
    val segments = url.split("/")
    val lastSegment = segments.lastOrNull() ?: "download"
    // 去除可能的查询参数
    return Uri.decode(lastSegment.split("?").firstOrNull() ?: "download")
}