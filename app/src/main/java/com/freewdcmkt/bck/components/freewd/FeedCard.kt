package com.freewdcmkt.bck.components.freewd

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.api.AvatarUrl
import com.freewdcmkt.bck.data.screen.FeedDetailData
import com.freewdcmkt.bck.data.screen.PostsData

@Composable
fun FeedCard(
    feed: PostsData,
    modifier: Modifier = Modifier,
    cardPadding: PaddingValues = PaddingValues(vertical = 4.dp, horizontal = 15.dp),
    onClick: (id: Int) -> Unit,
    onLike: (id: Int) -> Unit,
    onClickUserIcon: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.padding(cardPadding)
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = {
                    onClick(feed.id)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                })
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            UserIcon(
                feed.avatar.ifBlank { AvatarUrl.userAvatarUrl(feed.uid) },
                onClick = onClickUserIcon
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                UsernameText(feed.username)
                DateText(feed.date)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                }

                if (feed.title != null) TitleText(feed.title)
                if (feed.msg != null) ContentText(feed.msg)
                if (feed.img != null) {
                    Spacer(modifier = Modifier.heightIn(4.dp))
                    ImageCard(
                        feed.img
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconTextButton(
                        icon = if (feed.isLiked) R.drawable.baseline_favorite_24 else R.drawable.baseline_favorite_border_24,
                        text = feed.likeCount.toString(),
                        onClick = { onLike(feed.id) }
                    )
                }
            }

        }
    }

}


@Composable
fun FeedDetailCard(
    feed: FeedDetailData,
    onLike: (id: Int) -> Unit,
    onClickUserIcon: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 15.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // ---------- 头像 ----------
            UserIcon(
                feed.avatar.ifBlank { AvatarUrl.userAvatarUrl(feed.uid) },
                onClick = onClickUserIcon
            )

            // ---------- 内容 ----------
            Column(modifier = Modifier.weight(1f)) {

                // 用户名 + 时间同一行，时间右对齐弱化
                Column(verticalArrangement = Arrangement.Top) {
                    UsernameText(feed.username)
                    CompositionLocalProvider(
                        LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        DateText(feed.date)
                    }
                }

                // Markdown / 已编辑 → 小胶囊标签
                if (feed.isMarkdown || feed.edited == true) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (feed.isMarkdown) {
                            TagChip { HintText(text = stringResource(R.string.feed_markdown_hint)) }
                        }
                        if (feed.edited == true) {
                            TagChip { HintText(text = stringResource(R.string.feed_edited)) }
                        }
                    }
                }

                // 标题 + 正文
                SelectionContainer {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        if (feed.title?.isNotBlank() == true) {
                            TitleText(feed.title)
                            Spacer(Modifier.height(6.dp))
                        }
                        if (feed.msg != null) {
                            if (feed.isMarkdown) ContentMarkdown(feed.msg)
                            else ContentText(feed.msg)
                        }
                    }
                }

                // 配图：外层裁圆角，ImageCard 自身有没有圆角都不冲突
                if (feed.img != null) {
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.clip(RoundedCornerShape(12.dp))) {
                        ImageCard(feed.img)
                    }
                }

                // 底栏：点赞靠右，做成胶囊
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LikeAction(
                        liked = feed.isLiked,
                        count = feed.likeCount,
                        onClick = { onLike(feed.id) }
                    )
                }
            }
        }
    }
}

/** 小标签胶囊 */
@Composable
private fun TagChip(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
            CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.labelSmall) {
                content()
            }
        }
    }
}

/** 点赞胶囊：已赞变红底 */
@Composable
private fun LikeAction(liked: Boolean, count: Int, onClick: () -> Unit) {
    val tint = if (liked) MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(50),
        color = if (liked) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
        else Color.Transparent,
        contentColor = tint
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) {
            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                IconTextButton(
                    icon = if (liked) R.drawable.baseline_favorite_24
                    else R.drawable.baseline_favorite_border_24,
                    text = count.toString(),
                    onClick = onClick
                )
            }
        }
    }
}


