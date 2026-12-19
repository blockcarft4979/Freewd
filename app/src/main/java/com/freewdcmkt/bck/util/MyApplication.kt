package com.freewdcmkt.bck.util

import android.app.Application
import android.content.Context
import android.webkit.WebView
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder

class MyApplication : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        // Application.onCreate()
        //WebView.setWebContentsDebuggingEnabled(true)
        TokenManager.init(this)
        UserInfoManager.init(this)
    }

    override fun newImageLoader(context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory(renderToBitmap = false))
            }
            .build()
    }
}