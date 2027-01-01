package com.freewdcmkt.bck.data.screen

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object RegisterScreenData: NavKey
@Serializable
data class RegisterRequestData(val qq: String, val password: String, val code: String) {
}
@Serializable
data class SendAuthCodeRequestData(val qq: String)