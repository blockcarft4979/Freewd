package com.freewdcmkt.bck.components.freewd

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.data.screen.NotificationData

@Composable
fun NotificationCard(
    notificationData: NotificationData,
    onClick: () -> Unit
) {
    val type = notificationData.type
    val msg = notificationData.preview
    val avatarUrl = notificationData.avatarUrl
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier
                .clickable(onClick = { onClick() })
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                if (type != 3 && avatarUrl.isNotBlank()) Image(
                    painter = rememberAsyncImagePainter(
                        model = avatarUrl,
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                ) else Icon(
                    painterResource(R.mipmap.ic_launcher_monochrome),
                    contentDescription = null
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    UsernameText(notificationData.fromUsername)
                    DateText(notificationData.createdAt)
                }

                when (type) {
                    1 -> {
                        notificationData.mergedCount?.let { ContentText(stringResource(R.string.like_feed_hint,it)) }
                    }

                    2 if msg != null -> {
                        ContentText(
                            stringResource(
                                R.string.reply_feed_hint,
                                msg
                            )
                        )
                    }

                    3 if (msg != null) -> {
                        ContentText(msg)
                    }

                    else -> {
                        ContentText(stringResource(R.string.unsupported_notification_hint))
                    }
                }
            }
        }
    }

}
