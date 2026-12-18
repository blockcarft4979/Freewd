package com.freewdcmkt.bck.data.screen

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class FeedData(
    val page: Int,
    val pages: Int,
    val feed: List<PostsData>
) {
}

@Serializable
data class PostsData(
    val uid: Int=0,
    val title: String? = null,
    val msg: String? = null,
    val id: Int = 0,
    val username: String = "",
    val avatar: String = "",
    val date: String,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val img: String? = null
)