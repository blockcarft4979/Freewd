package com.freewdcmkt.bck.data.screen

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data object LoginScreenData : NavKey
@Serializable
data class LoginRequestData(
    @SerialName("qq")
    val account: String,
    val password: String
)
@Serializable
data class LoginData(
    val token: String,
    val username: String,
    val uid: Int,
)