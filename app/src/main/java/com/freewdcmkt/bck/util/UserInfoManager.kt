package com.freewdcmkt.bck.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.freewdcmkt.bck.data.screen.LoginData
import com.freewdcmkt.bck.data.screen.UserProfileData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private suspend fun <T> DataStore<Preferences>.setValue(key: Preferences.Key<T>, value: T) {
    edit { preferences -> preferences[key] = value }
}

private fun <T> DataStore<Preferences>.getValueFlow(
    key: Preferences.Key<T>,
    default: T
): Flow<T> = data
    .catch { emit(emptyPreferences()) }
    .map { preferences -> preferences[key] ?: default }

object UserInfoManager {
    private val Context.dataStore by preferencesDataStore(name = "user_info")
    private val USERNAME = stringPreferencesKey("username")
    private val UID = intPreferencesKey("uid")
    private val IS_LOGIN = booleanPreferencesKey("is_login")
    private val USER_ACCOUNT = stringPreferencesKey("user_account")
    private val BIO = stringPreferencesKey("bio")
    private val NOTIFICATION_ID = intPreferencesKey("notification_id")
    private val EXP = intPreferencesKey("exp")
    private val CHECK_IN_DAYS = intPreferencesKey("check_in_days")
    private val CHECK_IN_DATE = stringPreferencesKey("last_check_in_date")
    private val JOIN_DATE = stringPreferencesKey("join_at")
    private lateinit var dataStore: DataStore<Preferences>
    fun init(context: Context) {
        dataStore = context.dataStore
    }

    suspend fun clearAllData() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun saveUsername(username: String) = dataStore.setValue(USERNAME, username)

    fun getUsernameFlow() = dataStore.getValueFlow(USERNAME, "")

    suspend fun saveUid(uid: Int) = dataStore.setValue(UID, uid)

    fun getUidFlow() = dataStore.getValueFlow(UID, 0)
    suspend fun saveLogin(isLogin: Boolean) = dataStore.setValue(IS_LOGIN, isLogin)

    fun isLoginFlow() = dataStore.getValueFlow(IS_LOGIN, false)

    suspend fun saveUserAccount(qq: String) = dataStore.setValue(USER_ACCOUNT, qq)

    fun getUserAccountFlow() = dataStore.getValueFlow(USER_ACCOUNT, "")
    suspend fun saveUserBio(bio: String) = dataStore.setValue(BIO, bio)

    fun getUserBioFlow() = dataStore.getValueFlow(BIO, "")
    suspend fun saveNotificationId(id: Int) = dataStore.setValue(NOTIFICATION_ID, id)

    fun getNotificationIdFlow() = dataStore.getValueFlow(NOTIFICATION_ID, 0)

    suspend fun saveExp(exp: Int?) = dataStore.setValue(EXP, exp ?: 0)

    fun getExpFlow() = dataStore.getValueFlow(EXP, 0)

    suspend fun saveCheckInDays(day: Int?) = dataStore.setValue(CHECK_IN_DAYS, day ?: 0)
    fun getCheckInDaysFlow() = dataStore.getValueFlow(CHECK_IN_DAYS, 0)

    suspend fun saveLastCheckInDate(date: String) = dataStore.setValue(CHECK_IN_DATE, date)
    fun getLastCheckInDate() = dataStore.getValueFlow(CHECK_IN_DATE, "")

    suspend fun saveJoinDate(date: String?) = dataStore.setValue(JOIN_DATE, date?:"")
    fun getJoinDate() = dataStore.getValueFlow(JOIN_DATE, "")

    suspend fun initUserInfo(data: LoginData, qq: String) {
        // 必须先写完用户信息，最后再保存 token：
        // tokenFlow 一旦更新就会切到主页并销毁登录页 ViewModel，
        // 放在最后可以避免协程被取消、登录标记/uid 没来得及写入。
        saveUsername(data.username)
        saveUid(data.uid)
        saveLogin(isLogin = true)
        saveUserAccount(qq = qq)
        TokenManager.saveToken(data.token)
    }

    suspend fun initUserProfile(data:UserProfileData){
        saveJoinDate(data.joinedAt)
        saveUid(data.uid)
        saveUsername(data.username)
        saveUserBio(data.bio)
        saveLastCheckInDate(data.lastCheckinDate)
        saveCheckInDays(data.checkInDays)
        saveExp(data.xp)
    }
}

