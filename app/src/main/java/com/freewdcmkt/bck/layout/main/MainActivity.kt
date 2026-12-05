package com.freewdcmkt.bck.layout.main

import android.app.Application
import android.app.ComponentCaller
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.rememberNavBackStack
import com.freewdcmkt.bck.data.screen.FeedDetailScreenData
import com.freewdcmkt.bck.data.screen.HomeScreenData
import com.freewdcmkt.bck.data.screen.LoginScreenData
import com.freewdcmkt.bck.layout.nav.AuthLayout
import com.freewdcmkt.bck.layout.nav.FreewdAppNavHost
import com.freewdcmkt.bck.ui.theme.FreewdTheme
import com.freewdcmkt.bck.util.dynamicColorFlow
import com.freewdcmkt.bck.util.pureBlackTheme
import com.freewdcmkt.bck.viewmodel.main.LoginState
import com.freewdcmkt.bck.viewmodel.main.MainViewmodel

class MainActivity : ComponentActivity() {

    private val dynamicIntentUrl = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            Log.d("MAIN ERROR", e.message.toString())
        }
        super.onCreate(savedInstanceState)

        // 状态栏透明 scrim，避免 API 35+ 灰色保护层
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        // 只在首次创建时消费 intent；重建（savedInstanceState 非 null）时不处理
        if (savedInstanceState == null) {
            dynamicIntentUrl.value = intent.data?.toString()
        }

        setContent {
            val enabledDynamicColors by dynamicColorFlow().collectAsState(initial = false)
            val enabledPureBlackTheme by pureBlackTheme().collectAsState(initial = false)
            FreewdTheme(
                dynamicColor = enabledDynamicColors,
                pureBlackTheme = enabledPureBlackTheme
            ) {
                MainLayout(
                    deepLinkUrl = dynamicIntentUrl.value,
                    onDeepLinkConsumed = { dynamicIntentUrl.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dynamicIntentUrl.value = intent.data?.toString()
    }

    override fun onNewIntent(intent: Intent, caller: ComponentCaller) {
        onNewIntent(intent)
    }
}

@Composable
fun MainLayout(
    deepLinkUrl: String?,
    onDeepLinkConsumed: () -> Unit
) {
    val context = LocalContext.current
    val viewmodel: MainViewmodel = viewModel(
        factory = viewModelFactory {
            initializer { MainViewmodel(context.applicationContext as Application) }
        }
    )

    val loginState by viewmodel.loginState.collectAsState()
    val backStack = rememberNavBackStack(HomeScreenData)

    val pendingDeepLink = remember { mutableStateOf<Int?>(null) }

    // 1. 解析 URL → pendingDeepLink（保持原样）
    LaunchedEffect(deepLinkUrl) {
        if (deepLinkUrl == null) return@LaunchedEffect
        val uri = deepLinkUrl.toUri()
        if (uri.host == "bbs.freewd.top") {
            val fragment = uri.fragment
            if (!fragment.isNullOrEmpty()) {
                val segments = fragment.split("/").filter { it.isNotEmpty() }
                if (segments.size >= 2 && segments[0] == "post") {
                    segments[1].toIntOrNull()?.let { pendingDeepLink.value = it }
                }
            }
        }
        onDeepLinkConsumed()
    }

    // 2. 消费 pendingDeepLink（只在 LoggedIn 状态）
    LaunchedEffect(pendingDeepLink.value, loginState) {
        if (loginState !is LoginState.LoggedIn) return@LaunchedEffect
        val id = pendingDeepLink.value ?: return@LaunchedEffect
        pendingDeepLink.value = null

        val target = FeedDetailScreenData(id)

        if (backStack.lastOrNull() == target) return@LaunchedEffect

        val existingIndex = backStack.indexOfLast { it == target }
        if (existingIndex >= 0) {
            repeat(backStack.size - 1 - existingIndex) {
                backStack.removeLastOrNull()
            }
            return@LaunchedEffect
        }

        backStack.add(target)
    }

    when (loginState) {
        is LoginState.Loading -> {}

        is LoginState.LoggedIn -> {
            // 旧的 LaunchedEffect 删掉，只保留渲染
            FreewdAppNavHost(backStack = backStack)
        }

        is LoginState.LoggedOut -> {
            LaunchedEffect(Unit) {
                if (backStack.isNotEmpty()) backStack.clear()
                backStack.add(HomeScreenData)
            }
            AuthLayout()
        }
    }
}