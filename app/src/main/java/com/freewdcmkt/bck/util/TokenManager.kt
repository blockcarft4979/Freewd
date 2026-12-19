package com.freewdcmkt.bck.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

private val Context.tokenDataStore by preferencesDataStore(name = "token")

object TokenManager {
    private val TOKEN = stringPreferencesKey("token")

    @Volatile
    private lateinit var dataStore: DataStore<Preferences>
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loadSignal = CompletableDeferred<Unit>()

    // 内存为准，DataStore 只负责持久化
    private val _tokenFlow = MutableStateFlow<String?>(null)
    val tokenFlow: StateFlow<String?> = _tokenFlow.asStateFlow()   // ← 内存流，不是 dataStore.data

    suspend fun awaitInit() { loadSignal.await() }

    fun init(context: Context) {
        dataStore = context.tokenDataStore
        loadSignal = CompletableDeferred()
        scope.launch {
            runCatching {
                dataStore.data.catch { emit(emptyPreferences()) }.map { it[TOKEN] }.first()
            }.getOrNull()?.let { _tokenFlow.value = it }
            loadSignal.complete(Unit)
        }
    }

    fun getToken(): String? {
        if (!loadSignal.isCompleted) {
            runBlocking { withTimeoutOrNull(5_000) { loadSignal.await() } }
        }
        return _tokenFlow.value
    }

    suspend fun saveToken(token: String) {
        // 先落盘再更新内存流：避免 token 变化触发切页后，写入协程被取消导致 token 丢失
        dataStore.edit { it[TOKEN] = token }
        _tokenFlow.value = token
    }

    suspend fun clearToken() {
        dataStore.edit { it.remove(TOKEN) }
        _tokenFlow.value = null
    }

    fun invalidateIfMatches(expected: String?) {
        if (expected == null) return
        if (!_tokenFlow.compareAndSet(expected, null)) return
        scope.launch {
            runCatching {
                dataStore.edit { prefs ->
                    val current = _tokenFlow.value
                    if (current == null) prefs.remove(TOKEN)
                    else prefs[TOKEN] = current
                }
            }
        }
    }
}