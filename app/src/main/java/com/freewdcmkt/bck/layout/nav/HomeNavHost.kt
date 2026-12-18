package com.freewdcmkt.bck.layout.nav

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.freewdcmkt.bck.R
import com.freewdcmkt.bck.api.AvatarUrl
import com.freewdcmkt.bck.components.freewd.FreewdBottomSheetDialog
import com.freewdcmkt.bck.components.freewd.FreewdDialogContainer
import com.freewdcmkt.bck.components.freewd.NotificationIcon
import com.freewdcmkt.bck.components.freewd.UserIcon
import com.freewdcmkt.bck.data.common.UserInfoData
import com.freewdcmkt.bck.layout.ui.community.FeedListHost
import com.freewdcmkt.bck.layout.ui.user.Me
import com.freewdcmkt.bck.viewmodel.community.FeedListViewmodel
import com.freewdcmkt.bck.viewmodel.nav.HomeUiState
import com.freewdcmkt.bck.viewmodel.nav.HomeViewmodel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeNavHost(
    refreshViewModel: RefreshStateViewModel,
    feedListViewmodel: FeedListViewmodel = viewModel(),
    onToFeedDetail: (id: Int) -> Unit,
    onToPostFeed: () -> Unit,
    onToNotification: () -> Unit,
    onToSearch: () -> Unit,
    onToSettings: () -> Unit,
    onToUserProfile: (uid: Int) -> Unit,
    onToChangePassword: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val viewmodel: HomeViewmodel = viewModel(
        factory = viewModelFactory {
            initializer { HomeViewmodel(context.applicationContext as Application) }
        }
    )
    val uid by UserInfoData.uid.collectAsState()
    val unreadCount by UserInfoData.unreadNotificationCount.collectAsState()
    val isShowNotification by viewmodel.isShowNotification.collectAsState()
    val isShowNoNetwork by viewmodel.isShowNoNetwork.collectAsState()
    val homeUiState by viewmodel.homeUiState.collectAsState()
    val homeData by viewmodel.homeData.collectAsState()

    val retryHint = stringResource(R.string.retry_hint)
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(state = topAppBarState)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val haptic = LocalHapticFeedback.current

    val unknownError = stringResource(R.string.unknown_error)

    LaunchedEffect(isShowNoNetwork) {
        if (isShowNoNetwork) {
            val result = snackBarHostState.showSnackbar(
                message = unknownError,
                actionLabel = retryHint,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewmodel.fetchData(true)
            }
        }
    }
    //检测侧滑抽屉是否打开，若打开后返回将关闭抽屉再退出app
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewmodel.verifyToken()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DismissibleNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DismissibleDrawerSheet {
                Me(
                    onToSettings = onToSettings,
                    onToFeedDetail = { id ->
                        onToFeedDetail(id)
                    },
                    onToChangePassword = onToChangePassword
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = {
                        Card(
                            shape = RoundedCornerShape(32.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(32.dp))
                                .clickable(onClick = {
                                    onToSearch()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                })

                                .fillMaxWidth()
                        ) {
                            IconButton(onClick = onToSearch) {
                                Icon(
                                    painter = painterResource(R.drawable.baseline_search_24),
                                    contentDescription = null
                                )
                            }

                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            onToNotification()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }) {
                            NotificationIcon(unreadCount)
                        }
                        UserIcon(
                            AvatarUrl.userAvatarUrl(uid),
                            onClick = { scope.launch { drawerState.open() } })
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent
                    )
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
            ) {
                HomeUI(
                    refreshViewModel = refreshViewModel, // 🌟 传给 HomeUI
                    homeViewmodel = viewmodel,
                    feedListViewmodel = feedListViewmodel,
                    onToPostFeed = onToPostFeed,
                    onToFeedDetail = onToFeedDetail,
                    onLike = { id -> feedListViewmodel.toggleLike(id) },
                    onToUserProfile = onToUserProfile
                )
            }
        }
    }

    if (homeUiState is HomeUiState.Finish && isShowNotification) {
        val notificationData = homeData.notification
        FreewdBottomSheetDialog(onDismiss = { viewmodel.dismissNotification(null) }) { dismissRequset ->
            FreewdDialogContainer.CommonHint(
                onDismiss = {
                    dismissRequset()
                },
                onConfirm = {
                    dismissRequset()
                    viewmodel.dismissNotification(notificationData?.id ?: 0)
                },
                title = notificationData?.title ?: "",
                msg = notificationData?.msg ?: "",
                cancelText = stringResource(R.string.cancel_hint),
                confirmText = stringResource(R.string.yes_hint)
            )
        }

    }

}

@Composable
private fun HomeUI(
    modifier: Modifier = Modifier,
    onToFeedDetail: (id: Int) -> Unit,
    onToPostFeed: () -> Unit,
    onLike: (id: Int) -> Unit,
    onToUserProfile: (uid: Int) -> Unit,
    homeViewmodel: HomeViewmodel,
    feedListViewmodel: FeedListViewmodel,
    refreshViewModel: RefreshStateViewModel,
) {

    val homeUiState by homeViewmodel.homeUiState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    var fabVisible by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        var prevIndex = listState.firstVisibleItemIndex
        var prevOffset = listState.firstVisibleItemScrollOffset

        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            fabVisible = when {
                index == 0 && offset == 0 -> true      // 回到顶部：永远显示
                index > prevIndex -> false             // 换 index 且往前翻 = 下滑
                index < prevIndex -> true              // 换 index 且往后翻 = 上滑
                offset > prevOffset -> false           // 同 index，offset 增大 = 下滑
                offset < prevOffset -> true            // 同 index，offset 减小 = 上滑
                else -> fabVisible                     // 位置没变，维持
            }
            prevIndex = index
            prevOffset = offset
        }
    }


// HomeNavHost / HomeUI
    LaunchedEffect(refreshViewModel.feedRefresh) {
        if (refreshViewModel.feedRefresh) {
            listState.scrollToItem(0)
            feedListViewmodel.fetchData(true)
            refreshViewModel.feedRefresh = false
        }
    }
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = homeUiState is HomeUiState.Loading,
        onRefresh = {
            homeViewmodel.fetchData(true)
            feedListViewmodel.fetchData(true)
        }) {
        Scaffold(floatingActionButton = {

            FloatingActionButton(
                onClick = {
                    onToPostFeed()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                modifier = Modifier.animateFloatingActionButton(
                    visible = fabVisible,
                    alignment = Alignment.BottomEnd
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.send),
                    contentDescription = stringResource(R.string.add_post_hint)
                )
            }

        }) { innerPadding ->
            Column(
                modifier = Modifier
                    .consumeWindowInsets(innerPadding)
            ) {
                FeedListHost(
                    onToFeedDetail = onToFeedDetail,
                    onLike = onLike,
                    onToUserProfile = onToUserProfile,
                    listState = listState
                )
            }
        }

        //PreviewImgUi(url = imgUrl ?: "", onDismiss = { imgUrl = null })
    }
}

@Composable
private fun NavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = NavTab.entries

    NavigationBar {
        items.forEachIndexed { index, data ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        painter = painterResource(data.icon),
                        contentDescription = stringResource(data.label),
                        modifier = Modifier.size(32.dp)
                    )
                },
                label = { Text(stringResource(data.label)) },
                alwaysShowLabel = false
            )
        }
    }
}

enum class NavTab(val label: Int, val icon: Int) {
    Home(R.string.home_hint, R.drawable.home),
    Me(R.string.me_hint, R.drawable.personal_center)
}
