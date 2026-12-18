package com.freewdcmkt.bck.data.screen

import androidx.annotation.Keep
import androidx.navigation3.runtime.NavKey
import com.freewdcmkt.bck.api.AvatarUrl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FeedDetailScreenData(
    val id: Int
) : NavKey {
}

@Serializable
data class FeedDetailData(
    val id: Int = 0,
    val uid: Int = 0,
    val isError: Boolean? = false,
    val title: String? = null,
    val msg: String? = null,
    val avatar: String = AvatarUrl.userAvatarUrl(0),
    val username: String = "",
    val date: String = "",
    val likeCount: Int = 0,
    val isAuthor: Boolean? = false,
    val edited: Boolean? = false,
    val isLiked: Boolean = false,
    val isMarkdown: Boolean = false,
    val img: String? = null,
    val reply: List<FeedReplyData>? = null
)

@Serializable
data class FeedReplyData(
    val uid: Int = 0,
    val commentId: Int,
    val date: String,
    val msg: String,
    val avatar: String = "",
    val canDelete: Boolean,
    val username: String
)

@Serializable
data class ReplyFeedData(
    val content: String,
    @SerialName("reply")
    val reply: String? = null
)

@Keep
@Serializable
data class LikeFeedRequestData(val id: Int)

@Serializable
@Keep
data class LikeFeedResultData(
    val isLiked: Boolean,
    val likeCount: Int
)
