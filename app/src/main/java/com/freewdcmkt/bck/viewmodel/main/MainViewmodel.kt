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
            UserInfoManager.isLoginFlow().collect { isLogin ->
                _loginState.value =
                    if (isLogin && TokenManager.getToken() != null) LoginState.LoggedIn else LoginState.LoggedOut
            }
        }

        viewModelScope.launch {
            TokenManager.awaitInit()
            var last = TokenManager.getToken()
            if (last.isNullOrBlank()) {
                _loginState.value = LoginState.LoggedOut
            }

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