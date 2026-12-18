package com.freewdcmkt.bck.data.screen

import androidx.navigation3.runtime.NavKey
import com.freewdcmkt.bck.api.AvatarUrl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificationScreen(
    val instanceId: Long = System.nanoTime()
) : NavKey
@Serializable
data class NotificationDataList(
    val list: List<NotificationData>
)

@Serializable
data class NotificationData(
    val id: Int,
    val fromUsername: String,
    val feedId: Int,
    val type: Int,
    val createdAt: String,
    val mergedCount : Int? = 0,
    val preview: String? = null,
    val fromAvatar: String = "",
    val avatar: String = "",
    @SerialName("from_qq")
    val legacyFromQq: String = "",
) {
    /** 头像地址：优先接口返回的 avatar，旧版 from_qq 仅作兼容兜底。 */
    val avatarUrl: String
        get() = fromAvatar.ifBlank { avatar }.ifBlank {
            legacyFromQq.takeIf { it.isNotBlank() && it != "0" }
                ?.let { AvatarUrl.qqAvatarUrl(it) }
                .orEmpty()
        }
}