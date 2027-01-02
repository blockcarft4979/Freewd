package com.freewdcmkt.bck.ui

import android.app.Application
import android.app.ComponentCaller
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.rememberNavBackStack
import com.freewdcmkt.bck.data.screen.AuthScreenData
import com.freewdcmkt.bck.data.screen.FeedDetailScreenData
import com.freewdcmkt.bck.data.screen.HomeScreenData
import com.freewdcmkt.bck.data.screen.LaunchScreenData
import com.freewdcmkt.bck.layout.nav.FreewdAppNavHost
import com.freewdcmkt.bck.ui.theme.FreewdTheme
import com.freewdcmkt.bck.util.AppLanguageManager
import com.freewdcmkt.bck.util.AppThemeMode
import com.freewdcmkt.bck.util.dynamicColorFlow
import com.freewdcmkt.bck.util.launchScreenFlow
import com.freewdcmkt.bck.util.pureBlackTheme
import com.freewdcmkt.bck.util.themeModeFlow
import com.freewdcmkt.bck.viewmodel.main.LoginState
import com.freewdcmkt.bck.viewmodel.main.MainViewmodel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val dynamicIntentUrl = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguageManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            Log.d("MAIN ERROR", e.message.toString())
        }
        super.onCreate(savedInstanceState)

        // 状态栏透明 scrim，避免 API 35+ 灰色保护层
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        // 只在首次创建时消费 intent；重建（savedInstanceState 非 null）时不处理
        if (savedInstanceState == null) {
            dynamicIntentUrl.value = intent.data?.toString()
        }

        setContent {
            val themeMode by themeModeFlow().collectAsState(initial = AppThemeMode.SYSTEM)
            val enabledDynamicColors by dynamicColorFlow().collectAsState(initial = false)
            val enabledPureBlackTheme by pureBlackTheme().collectAsState(initial = false)
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            SideEffect {
                // 让状态栏 / 导航栏图标跟随应用内选择的外观，而不是系统外观
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.argb(0xe6, 0xFF, 0xFF, 0xFF),
                        Color.argb(0x80, 0x1b, 0x1b, 0x1b)
                    ) { darkTheme }
                )
            }
            FreewdTheme(
                darkTheme = darkTheme,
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
        super.onNewIntent(intent, caller)
        setIntent(intent)
        dynamicIntentUrl.value = intent.data?.toString()
    }
}

/**
 * 解析帖子深链：
 * - 旧版 hash：https://bbs.freewd.top/#/post/123
 * - 新版页面：https://bbs.freewd.top/post.html?id=123
 * - 路径式：  https://bbs.freewd.top/post/123
 */
internal fun parsePostIdFromDeepLink(url: String?): Int? {
    if (url.isNullOrBlank()) return null
    val uri = url.toUri()
    if (!uri.host.equals("bbs.freewd.top", ignoreCase = true)) return null

    fun positiveId(raw: String?): Int? = raw?.trim()?.toIntOrNull()?.takeIf { it > 0 }

    val fragment = uri.fragment.orEmpty().substringBefore('?')
    val fragmentSegments = fragment.split('/').filter { it.isNotEmpty() }
    if (fragmentSegments.size >= 2 && fragmentSegments[0] == "post") {
        return positiveId(fragmentSegments[1])
    }

    val pathSegments = uri.path.orEmpty().split('/').filter { it.isNotEmpty() }
    if (pathSegments.isNotEmpty()) {
        val last = pathSegments.last()
        if (last == "post.html" || last == "post") {
            return positiveId(uri.getQueryParameter("id"))
        }
        if (pathSegments.size >= 2 && pathSegments[pathSegments.size - 2] == "post") {
            return positiveId(last)
        }
    }
    return null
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
    val backStack = rememberNavBackStack(LaunchScreenData)
    val pendingDeepLink = rememberSaveable { mutableStateOf<Int?>(null) }

    // 启动图开关：读取完成前为 null，避免未开启的用户闪一下启动页
    val showLaunchScreen by produceState<Boolean?>(initialValue = null) {
        context.launchScreenFlow().collect { value = it }
    }
    var launchReady by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showLaunchScreen) {
        when (showLaunchScreen) {
            true -> {
                // 开启启动图时至少展示 1.5 秒
                delay(1500)
                launchReady = true
            }
            false -> launchReady = true
            null -> Unit
        }
    }

    // 1. 解析 URL → pendingDeepLink
    LaunchedEffect(deepLinkUrl) {
        if (deepLinkUrl == null) return@LaunchedEffect
        parsePostIdFromDeepLink(deepLinkUrl)?.let { pendingDeepLink.value = it }
        onDeepLinkConsumed()
    }

    // 2. 登录态 + 待处理深链统一处理：
    //    - 登录/登出时把堆栈切到首页或登录页；
    //    - 深链不再要求“当前必须停在首页”：在任意页面收到深链都直接打开目标帖子，
    //      否则在详情/个人主页等页面点链接会停留在原页面，要返回首页后才会跳转。
    LaunchedEffect(loginState, pendingDeepLink.value, launchReady) {
        if (!launchReady) return@LaunchedEffect
        Log.d("DEEP LINK", "state = $loginState, pending = ${pendingDeepLink.value}, stack = ${backStack.toList()}")
        when (loginState) {
            is LoginState.Loading -> return@LaunchedEffect

            is LoginState.LoggedOut -> {
                // 保留 pendingDeepLink：登录成功后继续跳转
                if (backStack.lastOrNull() !is AuthScreenData) {
                    backStack.clear()
                    backStack.add(AuthScreenData)
                }
            }

            is LoginState.LoggedIn -> {
                val top = backStack.lastOrNull()
                if (top == null || top is LaunchScreenData || top is AuthScreenData) {
                    backStack.clear()
                    backStack.add(HomeScreenData)
                }

                val id = pendingDeepLink.value ?: return@LaunchedEffect
                pendingDeepLink.value = null

                val target = FeedDetailScreenData(id)
                if (backStack.lastOrNull() == target) return@LaunchedEffect

                // 栈底没有首页时（如刚登录完），补一个首页，保证按返回能回到首页
                if (backStack.none { it is HomeScreenData }) {
                    backStack.clear()
                    backStack.add(HomeScreenData)
                }

                val existingIndex = backStack.indexOfLast { it == target }
                if (existingIndex >= 0) {
                    while (backStack.lastIndex > existingIndex) {
                        backStack.removeLastOrNull()
                    }
                } else {
                    backStack.add(target)
                }
            }
        }
    }

    FreewdAppNavHost(
        backStack = backStack,
        // 只有明确开启时才渲染启动页；读取中（null）和关闭都不显示，避免闪一下
        showLaunchUi = showLaunchScreen == true
    )
}
