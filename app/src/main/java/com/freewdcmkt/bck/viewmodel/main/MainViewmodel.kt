package com.freewdcmkt.bck.viewmodel.main

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freewdcmkt.bck.util.TokenManager
import com.freewdcmkt.bck.util.UserInfoManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewmodel(application: Application) : ViewModel() {
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Loading)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    init {
        viewModelScope.launch {
            TokenManager.awaitInit()
            var last = TokenManager.getToken()
            // 以 token 作为登录态的唯一依据：
            // 1. 写入 token 时用户信息已经先落盘，不会再出现“主页闪回登录页”；
            // 2. 即使旧的登录标记丢失，只要 token 还在就先进入主页，再由 verify/me 补齐用户信息。
            _loginState.value = if (last.isNullOrBlank()) LoginState.LoggedOut else LoginState.LoggedIn

            TokenManager.tokenFlow.collect { token ->
                if (token == last) return@collect
                last = token
                if (token.isNullOrBlank()) {
                    // 401 被动登出 / 主动登出：清用户数据 + 切登录页
                    viewModelScope.launch { UserInfoManager.clearAllData() }
                    _loginState.value = LoginState.LoggedOut
                } else {
                    // 登录 / 换号 / refresh
                    _loginState.value = LoginState.LoggedIn
                }
            }
        }
    }
}

// MainViewmodel.kt
sealed class LoginState {
    object Loading : LoginState()
    object LoggedIn : LoginState()
    object LoggedOut : LoginState()
}