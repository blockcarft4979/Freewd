package com.freewdcmkt.bck.components.freewd

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.api.AvatarUrl
import com.freewdcmkt.bck.components.ui.PreviewImgUi
import com.freewdcmkt.bck.data.screen.FeedReplyData
import java.util.Locale

@Composable
fun ItemCard(
    onClick: () -> Unit,
    icon: Int? = null,
    name: String,
    color: Color? = null,
    isShowArrow: Boolean = true,
    summary: String? = null
) {
    val haptic = LocalHapticFeedback.current
    Card(
        shape = RoundedCornerShape(16.dp),

        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = {
                onClick()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            })
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp) // 加大内边距更大气
        ) {
            icon?.let {
                Icon(
                    modifier = Modifier.size(24.dp), // 32有点大，24比较合适
                    contentDescription = null,
                    painter = painterResource(icon),
                    tint = color ?: MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.width(12.dp)) // 间距加大

            // 【关键点】weight 给 Text，让它填满中间，把箭头挤到最右边
            Text(
                text = name,
                color = color ?: MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )

            if (!summary.isNullOrEmpty()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = summary,
                    color = color ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 箭头只需要 size，不需要 weight
            if (isShowArrow) Icon(
                painter = painterResource(R.drawable.right),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.outline // 箭头颜色通常淡一点
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ImageCard(
    url: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = 16f / 9f,                 // null = 不固定比例，按图片原比例
    contentScale: ContentScale =
        if (aspectRatio != null) ContentScale.Crop
        else ContentScale.FillWidth,
    shape: Shape = RoundedCornerShape(16.dp),
    placeholderHeight: Dp = 120.dp,                 // loading/error 占位高度
) {
    var previewUrl by remember { mutableStateOf<String?>(null) }

    val cardModifier = modifier
        .fillMaxWidth()
        .then(if (aspectRatio != null) Modifier.aspectRatio(aspectRatio) else Modifier)

    // aspectRatio 非空：父级有确定尺寸，fillMaxSize 撑满
    // aspectRatio 为空：只约束宽度，高度由图片撑开
    val imageModifier = if (aspectRatio != null) {
        Modifier.fillMaxSize()
    } else {
        Modifier.fillMaxWidth()
    }

    Card(
        shape = shape,
        modifier = cardModifier,
        onClick = { if (url.isNotEmpty()) previewUrl = url }
    ) {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = stringResource(R.string.image_hint),
            modifier = imageModifier,
            contentScale = contentScale,
            loading = {
                val boxMod = if (aspectRatio != null) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(placeholderHeight)
                }
                Box(
                    modifier = boxMod.background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(Modifier.size(48.dp))
                }
            },
            error = {
                val boxMod = if (aspectRatio != null) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(placeholderHeight)
                }
                Box(modifier = boxMod, contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.load_error_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
    }
    PreviewImgUi(previewUrl ?: "", onDismiss = { previewUrl = null })
}


private data class ExpStage(val level: String, val maxExp: Int)

private val ExpStages = listOf(
    ExpStage("Lv 1", 200),
    ExpStage("Lv 2", 1_500),
    ExpStage("Lv 3", 4_500),
    ExpStage("Lv 4", 10_800),
    ExpStage("Lv 5", 28_000),
    ExpStage("Lv 6", 28_800),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpCard(exp: Int) {
    val safeExp = exp.coerceAtLeast(0)
    val stage = ExpStages.firstOrNull { safeExp < it.maxExp } ?: ExpStages.last()
    val progress = (safeExp.toFloat() / stage.maxExp).coerceIn(0f, 1f)
    val percentText = String.format(Locale.US, "%.2f%%", progress * 100)

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(horizontal = 15.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.weight(1f),   // 不要 fillMaxWidth
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    progress = { progress },
                    amplitude = { 1.4f },             // 报类型错就换 1.4.dp
                )
                LevelText(percentText)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LevelText(stage.level)
                Text("$safeExp/${stage.maxExp}", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ReplyCard(
    modifier: Modifier = Modifier,
    replyData: FeedReplyData,
    isDeleting: Boolean,
    onReplyUser: (String, String) -> Unit,
    onLongClick: () -> Unit,
    onToUserProfile: (uid: Int) -> Unit
) {
    // 缩放
    val scale by animateFloatAsState(
        targetValue = if (isDeleting) 0.6f else 1f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "scale"
    )
    // 透明度
    val alpha by animateFloatAsState(
        targetValue = if (isDeleting) 0f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "alpha"
    )
    // 旋转（轻微歪斜，像被打飞）
    val rotation by animateFloatAsState(
        targetValue = if (isDeleting) -12f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "rotation"
    )
    // 向下坠落
    val offsetY by animateFloatAsState(
        targetValue = if (isDeleting) 40f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "offsetY"
    )
    // 水平方向轻微晃动（模拟碎裂方向）
    val offsetX by animateFloatAsState(
        targetValue = if (isDeleting) -20f else 0f,
        animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing),
        label = "offsetX"
    )

    Card(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
                rotationZ = rotation
                translationX = offsetX
                translationY = offsetY
                // 让缩放围绕卡片中心
                transformOrigin = TransformOrigin(0.5f, 0.5f)
            }
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = {
                    if (!isDeleting) onReplyUser(
                        replyData.uid.toString(),
                        replyData.username
                    )
                },
                onLongClick = { if (!isDeleting) onLongClick() }
            ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(modifier = Modifier.padding(10.dp)) {
            SmallUserIcon(
                replyData.avatar.ifBlank { AvatarUrl.userAvatarUrl(replyData.uid) },
                onClick = { onToUserProfile(replyData.uid) })
            Column(
                modifier = Modifier.padding(start = 8.dp),
                verticalArrangement = Arrangement.Top
            ) {
                UsernameText(replyData.username)
                DateText(replyData.date)
                ContentText(replyData.msg)
            }
        }
    }
}
