package com.freewdcmkt.bck.layout.ui.community

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.api.AvatarUrl
import com.freewdcmkt.bck.components.freewd.FreewdBottomSheetDialog
import com.freewdcmkt.bck.components.freewd.FreewdDialogContainer
import com.freewdcmkt.bck.components.freewd.FreewdIcon
import com.freewdcmkt.bck.components.freewd.FreewdLoadingDialog
import com.freewdcmkt.bck.components.freewd.FreewdSwitch
import com.freewdcmkt.bck.components.freewd.ImageCard
import com.freewdcmkt.bck.components.freewd.UserIcon
import com.freewdcmkt.bck.data.common.UserInfoData
import com.freewdcmkt.bck.data.screen.FeedDetailData
import com.freewdcmkt.bck.util.file.uriToFile
import com.freewdcmkt.bck.viewmodel.community.PostFeedUiState
import com.freewdcmkt.bck.viewmodel.community.PostFeedViewmodel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostFeedLayout(
    feedData: FeedDetailData? = null,
    onUploaded: () -> Unit,
    onBack: () -> Unit,
    viewmodel: PostFeedViewmodel = viewModel()
) {
    val haptic = LocalHapticFeedback.current
    val uiState by viewmodel.postFeedUiState.collectAsState()
    val uid by UserInfoData.uid.collectAsState()
    val unknownError = stringResource(R.string.unknown_error)
    val imgUrl = rememberSaveable { mutableStateOf(feedData?.img ?: "") }
    val enabledMarkdownHint = stringResource(R.string.enabled_markdown_hint)
    val disabledMarkdownHint = stringResource(R.string.disabled_markdown_hint)

    val snackBarHostState = remember { SnackbarHostState() }
    val isUploadingImg = rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    var message by rememberSaveable { mutableStateOf(feedData?.msg ?: "") }
    var isMarkdown by rememberSaveable { mutableStateOf(feedData?.isMarkdown ?: false) }
    var isAnonymous by rememberSaveable { mutableStateOf(feedData?.uid == 0) }

    LaunchedEffect(uiState) {
        (uiState as? PostFeedUiState.Error)?.let { error ->
            if (error.isNoNetwork) snackBarHostState.showSnackbar(unknownError) else error.msg?.let {
                snackBarHostState.showSnackbar(it)
            }
        }
        if (uiState is PostFeedUiState.Success) {
            viewmodel.resetUi()
            onUploaded()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (feedData == null) Text(stringResource(R.string.add_post_hint)) else Text(
                        stringResource(R.string.edit_post_hint)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.baseline_arrow_back_24),
                            stringResource(R.string.back_hint)
                        )
                    }
                })
        },
        snackbarHost = { SnackbarHost(snackBarHostState) },
        bottomBar = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 8.dp)
                    .imePadding()
            ) {
                FreewdSwitch(
                    stringResource(R.string.anonymous_post_hint),
                    checked = isAnonymous,
                    onCheckedChange = { isAnonymous = it },
                    enabled = feedData == null,
                    modifier = Modifier.weight(1f, false)
                )
                Button(
                    onClick = {
                        if (feedData == null) viewmodel.postFeed(
                            message = message,
                            isAnonymous = isAnonymous,
                            isMarkdown = isMarkdown,
                            imgUrl = imgUrl.value
                        ) else viewmodel.editFeed(
                            feedData.id, message = message,
                            isAnonymous = isAnonymous,
                            isMarkdown = isMarkdown,
                            imgUrl = imgUrl.value
                        )
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    enabled = message.isNotBlank()
                ) {
                    Icon(painterResource(R.drawable.send), contentDescription = null)
                    Text(stringResource(R.string.post_new_feed_hint))
                }
            }
        },
        modifier = Modifier.imePadding()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 15.dp)
                .fillMaxSize()
        ) {
            PostFeedUiLayout(
                avatar = AvatarUrl.userAvatarUrl(uid),
                message = message,
                onMessageChange = { message = it },
                isAnonymous = isAnonymous,
                isMarkdown = isMarkdown,
                onUploadImg = { imgFile -> viewmodel.uploadImg(imgFile) },
                onDeleteImg = {
                    imgUrl.value = ""
                    viewmodel.resetUi()
                },
                isUploadedImg = isUploadingImg.value,
                imgUrl = imgUrl.value,
                onIsMarkdownChange = { newValue ->
                    isMarkdown = newValue
                    scope.launch {
                        snackBarHostState.currentSnackbarData?.dismiss()
                        snackBarHostState.showSnackbar(
                            if (newValue) enabledMarkdownHint else disabledMarkdownHint
                        )
                    }
                },
                onBack = onBack
            )
            when (uiState) {
                is PostFeedUiState.ImageUploaded -> {
                    isUploadingImg.value = false
                    imgUrl.value = (uiState as PostFeedUiState.ImageUploaded).url
                }

                is PostFeedUiState.Upload -> FreewdLoadingDialog(stringResource(R.string.uploading_hint))
                else -> {
                    isUploadingImg.value = false
                }
            }
        }
        //PreviewImgUi(url = previewImgUrl ?: "", onDismiss = { previewImgUrl = null })
    }
}

@Composable
fun PostFeedUiLayout(
    message: String,
    onMessageChange: (String) -> Unit,
    isAnonymous: Boolean,
    onUploadImg: (file: File) -> Unit,
    onIsMarkdownChange: (Boolean) -> Unit,
    onDeleteImg: () -> Unit,
    onBack: () -> Unit,
    isUploadedImg: Boolean,
    imgUrl: String?,
    avatar: String,
    isMarkdown: Boolean,
) {
    val focusRequester = remember { FocusRequester() }
    var isShowExitDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val imagePickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                val file = uriToFile(uri, context)
                if (file != null) {
                    onUploadImg(file)
                }
            }
        }
    BackHandler(enabled = message.isNotBlank()) { isShowExitDialog = true }
    if (isShowExitDialog) {
        FreewdBottomSheetDialog(onDismiss = { isShowExitDialog = false }) { dismissRequset ->
            FreewdDialogContainer.CommonHint(
                onDismiss = { dismissRequset() },
                title = stringResource(R.string.post_feed_exit_title_hint),
                msg = stringResource(R.string.post_feed_exit_content_hint),
                cancelText = stringResource(R.string.cancel_hint),
                confirmText = stringResource(R.string.yes_hint),
                onConfirm = { onBack() },
            )
        }
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            AnimatedContent(
                targetState = isAnonymous,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220)) + scaleIn(
                        initialScale = 0.8f,
                        animationSpec = tween(220)
                    )) togetherWith
                            (fadeOut(animationSpec = tween(160)) + scaleOut(
                                targetScale = 0.8f,
                                animationSpec = tween(160)
                            ))
                },
            ) { anonymous ->
                if (anonymous) FreewdIcon() else UserIcon(avatar)
            }

            Column {
                TextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    value = message,
                    onValueChange = { input -> onMessageChange(input.take(3000)) },
                    label = { Text(stringResource(R.string.post_feed_content_hint)) }
                )
                if (!imgUrl.isNullOrEmpty()) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        ImageCardWithDelete(imgUrl, onDeleteImg)
                    }
                }
                Text("${message.length} / 3000", color = Color.Gray, fontSize = 12.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        enabled = !isUploadedImg && imgUrl.isNullOrEmpty(),
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier
                            .size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.pictuer),
                            contentDescription = stringResource(R.string.add_picture_hint)
                        )
                    }
                    IconButton(
                        onClick = { onIsMarkdownChange(!isMarkdown) },
                        modifier = Modifier
                            .size(32.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.markdown),
                            contentDescription = if (isMarkdown) stringResource(R.string.enabled_markdown_hint) else stringResource(
                                R.string.disabled_markdown_hint
                            ),
                            tint = if (isMarkdown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .background(
                                    color = if (isMarkdown) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageCardWithDelete(
    imgUrl: String,
    onDeleteImg: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // 图片
        ImageCard(imgUrl)

        // 右上角删除按钮
        IconButton(
            onClick = onDeleteImg,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(20.dp)
                .background(MaterialTheme.colorScheme.primary.copy(0.8f))
                .clip(CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.baseline_close_24),
                contentDescription = stringResource(R.string.delete_hint),
            )
        }
    }
}