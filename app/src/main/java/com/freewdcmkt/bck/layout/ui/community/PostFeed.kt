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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import com.freewdcmkt.bck.util.showTitleField
import com.freewdcmkt.bck.viewmodel.community.PostFeedUiState
import com.freewdcmkt.bck.viewmodel.community.PostFeedViewmodel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PostFeedLayout(
    feedData: FeedDetailData? = null,
    onUploaded: () -> Unit,
    onBack: () -> Unit,
    viewmodel: PostFeedViewmodel = viewModel()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val uiState by viewmodel.postFeedUiState.collectAsState()
    val uid by UserInfoData.uid.collectAsState()
    val isShowTitleField by context.showTitleField().collectAsState(initial = false)

    val avatar = remember(uid) { AvatarUrl.userAvatarUrl(uid) }
    val unknownError = stringResource(R.string.unknown_error)
    val imgUrl = rememberSaveable { mutableStateOf(feedData?.img ?: "") }
    val enabledMarkdownHint = stringResource(R.string.enabled_markdown_hint)
    val disabledMarkdownHint = stringResource(R.string.disabled_markdown_hint)

    val snackBarHostState = remember { SnackbarHostState() }
    val isUploadingImg = rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val titleFocusRequester = remember { FocusRequester() }
    val messageFocusRequester = remember { FocusRequester() }

    var message by rememberSaveable { mutableStateOf(feedData?.msg ?: "") }
    var title by rememberSaveable { mutableStateOf(feedData?.title ?: "") }
    var isMarkdown by rememberSaveable { mutableStateOf(feedData?.isMarkdown ?: false) }
    var isAnonymous by rememberSaveable { mutableStateOf(feedData?.uid == 0) }
    var isShowExitDialog by remember { mutableStateOf(false) }

    if (isShowExitDialog) {
        FreewdBottomSheetDialog(onDismiss = {
            isShowExitDialog = false
        }) { dismissRequest ->
            FreewdDialogContainer.CommonHint(
                onDismiss = { dismissRequest() },
                title = stringResource(R.string.post_feed_exit_title_hint),
                msg = stringResource(R.string.post_feed_exit_content_hint),
                cancelText = stringResource(R.string.cancel_hint),
                confirmText = stringResource(R.string.yes_hint),
                onConfirm = { onBack() },
            )
        }
    }

    val onUploadImg: (File) -> Unit = { file ->
        isUploadingImg.value = true
        viewmodel.uploadImg(file)
    }
    val onDeleteImg: () -> Unit = {
        imgUrl.value = ""
        viewmodel.resetUi()
    }
    val onIsMarkdownChange: (Boolean) -> Unit = { newValue ->
        isMarkdown = newValue
        scope.launch {
            snackBarHostState.currentSnackbarData?.dismiss()
            snackBarHostState.showSnackbar(
                if (newValue) enabledMarkdownHint else disabledMarkdownHint
            )
        }
    }
    val hasUnsavedChanges = remember(
        feedData,
        title,
        message,
        isMarkdown,
        isAnonymous,
        imgUrl.value
    ) {
        if (feedData == null) {
            title.isNotBlank() || message.isNotBlank() || imgUrl.value.isNotBlank()
        } else {
            title != (feedData.title ?: "") ||
                    message != (feedData.msg ?: "") ||
                    isMarkdown != feedData.isMarkdown ||
                    isAnonymous != (feedData.uid == 0) ||
                    imgUrl.value != (feedData.img ?: "")
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is PostFeedUiState.Error -> {
                isUploadingImg.value = false
                if (state.isNoNetwork) {
                    snackBarHostState.showSnackbar(unknownError)
                } else {
                    state.msg?.let { snackBarHostState.showSnackbar(it) }
                }
            }

            is PostFeedUiState.ImageUploaded -> {
                isUploadingImg.value = false
                imgUrl.value = state.url
            }

            is PostFeedUiState.Upload -> {
                isUploadingImg.value = true
            }

            is PostFeedUiState.Success -> {
                isUploadingImg.value = false
                viewmodel.resetUi()
                onUploaded()
            }

            else -> {
                isUploadingImg.value = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (feedData == null) {
                        Text(stringResource(R.string.add_post_hint))
                    } else {
                        Text(stringResource(R.string.edit_post_hint))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (hasUnsavedChanges) {
                            isShowExitDialog = true
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(
                            painterResource(R.drawable.baseline_arrow_back_24),
                            stringResource(R.string.back_hint)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) },
        bottomBar = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 8.dp)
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
                        if (feedData == null) {
                            viewmodel.postFeed(
                                title = title,
                                message = message,
                                isAnonymous = isAnonymous,
                                isMarkdown = isMarkdown,
                                imgUrl = imgUrl.value
                            )
                        } else {
                            viewmodel.editFeed(
                                title = title,
                                id = feedData.id,
                                message = message,
                                isAnonymous = isAnonymous,
                                isMarkdown = isMarkdown,
                                imgUrl = imgUrl.value
                            )
                        }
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

            BackHandler(enabled = hasUnsavedChanges) { isShowExitDialog = true }

            // 进入页面自动聚焦正文并弹键盘
            LaunchedEffect(Unit) {
                messageFocusRequester.requestFocus()
                keyboardController?.show()
            }

            Column(
                modifier = Modifier.fillMaxSize()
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

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        // 标题（可空）
                        if (isShowTitleField || feedData?.title?.isNotBlank() == true) TextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(titleFocusRequester),
                            value = title,
                            onValueChange = { if (it.length <= 30) title = it },
                            label = { Text(stringResource(R.string.post_title_hint)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    messageFocusRequester.requestFocus()
                                }
                            )
                        )

                        // 正文
                        TextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(messageFocusRequester),
                            value = message,
                            onValueChange = {
                                if (it.length <= 3000) message = it
                            },
                            label = { Text(stringResource(R.string.post_feed_content_hint)) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Default // 多行回车换行
                            )
                        )

                        if (imgUrl.value.isNotEmpty()) {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                ImageCardWithDelete(imgUrl.value, onDeleteImg)
                            }
                        }

                        Text(
                            "${message.length} / 3000",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                enabled = !isUploadingImg.value && imgUrl.value.isEmpty(),
                                onClick = { imagePickerLauncher.launch("image/*") },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.pictuer),
                                    contentDescription = stringResource(R.string.add_picture_hint)
                                )
                            }
                            IconButton(
                                onClick = { onIsMarkdownChange(!isMarkdown) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painterResource(R.drawable.markdown),
                                    contentDescription = if (isMarkdown) enabledMarkdownHint else disabledMarkdownHint,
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

            if (uiState is PostFeedUiState.Upload) {
                FreewdLoadingDialog(stringResource(R.string.uploading_hint))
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
        ImageCard(imgUrl)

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