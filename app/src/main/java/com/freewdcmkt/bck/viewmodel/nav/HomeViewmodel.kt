package com.freewdcmkt.bck.viewmodel.nav

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.freewdcmkt.bck.data.common.UserInfoData
import com.freewdcmkt.bck.data.file.FilePath
import com.freewdcmkt.bck.data.screen.HomeData
import com.freewdcmkt.bck.util.JsonParser
import com.freewdcmkt.bck.util.JsonParser.json
import com.freewdcmkt.bck.util.TokenManager
import com.freewdcmkt.bck.util.UserInfoManager
import com.freewdcmkt.bck.util.network.ApiResult
import com.freewdcmkt.bck.util.network.CommunityClient
import com.freewdcmkt.bck.util.network.RetroV2Client
import com.freewdcmkt.bck.util.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class HomeViewmodel(application: Application) : AndroidViewModel(application) {
    private val app = application
    private val _homeUiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    private val _homeData = MutableStateFlow(HomeData(null))
    val homeData: StateFlow<HomeData> = _homeData.asStateFlow()
    private val _savedNotificationId = MutableStateFlow(0)
    private val _isShowNotification = MutableStateFlow(false)
    val isShowNotification: StateFlow<Boolean> = _isShowNotification.asStateFlow()
    private val _isShowNoNetwork = MutableStateFlow(false)
    val isShowNoNetwork: StateFlow<Boolean> = _isShowNoNetwork.asStateFlow()


    init {
        viewModelScope.launch {
            UserInfoManager.getNotificationIdFlow().collect { id ->
                _savedNotificationId.value = id
            }
        }
        fetchData(true)
        verifyToken()
    }

    fun fetchData(forceRefresh: Boolean = false) {
        Log.d("HOME VM", "是否刷新$forceRefresh")
        if (!forceRefresh) {
            return
        }

        viewModelScope.launch {
            try {
                _isShowNoNetwork.value = false
                _homeUiState.value = HomeUiState.Loading
                val response = CommunityClient.apiService.getHomeData()
                val data = response.body()
                if (data?.data != null) {
                    if (data.data.notification?.id != _savedNotificationId.value && data.data.notification?.isShowNotification == true) _isShowNotification.value = true
                    _homeUiState.value = HomeUiState.Finish
                    _homeData.value = data.data
                    viewModelScope.launch { saveHomeDataToCache(data.data) }
                } else {
                    _homeUiState.value = HomeUiState.NoNetwork
                }
            } catch (e: Exception) {
                _isShowNoNetwork.value = true
                _homeUiState.value = HomeUiState.Error()
                e.printStackTrace()
            }
        }
    }

    fun dismissNotification(id: Int? = null) {
        _isShowNotification.value = false
        if (id != null) {
            _savedNotificationId.value = id
            viewModelScope.launch {
                UserInfoManager.saveNotificationId(id)
            }
        }

    }

    fun verifyToken() {
        viewModelScope.launch {
            try {
                // v2：GET /auth/verify，响应信封为 {success, data, message}
                val response = RetroV2Client.apiService.verifyToken()
                val data = response.body()
                if (response.isSuccessful && data?.isSuccess == true && data.data != null) {
                    val result = data.data
                    UserInfoData.updateUnreadCount(result.unreadCount)
                    UserInfoManager.saveUsername(result.username)
                    restoreUserInfoIfNeeded()
                } else if (response.code() == 401) {
                    // 只有明确的鉴权失败才清登录态；网络抖动 / 5xx 不能把用户踢回登录页
                    TokenManager.clearToken()
                    UserInfoManager.clearAllData()
                    _homeUiState.value = HomeUiState.Error(null)
                } else {
                    Log.d(
                        "HOME VIEWMODEL",
                        "verify failed: code=${response.code()}, success=${data?.isSuccess}"
                    )
                }
            } catch (e: Exception) {
                Log.d("HOME VIEWMODEL", e.message.toString())
                e.printStackTrace()
            }
        }
    }

    /**
     * token 有效但本地用户信息不完整（例如旧版本登录时被取消，uid 没来得及写入）时，
     * 用 /users/me 把 uid、昵称、签名等信息补齐。
     */
    private suspend fun restoreUserInfoIfNeeded() {
        if (UserInfoData.uid.value > 0) return
        when (val result = safeApiCall { RetroV2Client.apiService.getMe() }) {
            is ApiResult.Success -> result.data?.let { UserInfoManager.initUserProfile(it) }
            is ApiResult.Error -> Log.d("HOME VIEWMODEL", "restore user info failed: ${result.message}")
            is ApiResult.NetworkError -> Log.d("HOME VIEWMODEL", "restore user info network error")
        }
    }

    private fun getCacheFile(): File {
        return File(app.filesDir, FilePath.HOME_DATA_CACHE).apply {
            parentFile?.mkdirs()
        }
    }

    private suspend fun saveHomeDataToCache(data: HomeData) {

        withContext(Dispatchers.IO) {
            try {
                val file = getCacheFile()
                val jsonString = json.encodeToString(data)
                file.writeText(jsonString)
                Log.d("HomeVM", "缓存写入成功，路径=${file.absolutePath}, 大小=${file.length()}")

            } catch (e: Exception) {
                Log.e("HomeVM", "保存缓存失败${e.message}", e)
            }
        }
    }

    // 读取缓存（IO 线程），返回 null 表示无缓存或损坏
    private suspend fun loadHomeDataFromCache(): HomeData? {
        return withContext(Dispatchers.IO) {
            try {
                val file = getCacheFile()
                if (!file.exists()) return@withContext null
                val json = file.readText()
                Log.d("HOME DATA", json)
                JsonParser.json.decodeFromString<HomeData>(json)
            } catch (e: Exception) {
                Log.e("HomeVM", "读取缓存失败", e)
                null
            }
        }
    }
}

sealed class HomeUiState {

    object Loading : HomeUiState()
    object NoNetwork : HomeUiState()
    object Finish : HomeUiState()
    class Error(val msg: String? = null) : HomeUiState()

}

