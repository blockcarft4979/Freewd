package com.freewdcmkt.bck.layout.nav

import android.app.Activity
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.freewdcmkt.bck.data.screen.AboutAppScreenData
import com.freewdcmkt.bck.data.screen.AuthScreenData
import com.freewdcmkt.bck.data.screen.BrowserScreenData
import com.freewdcmkt.bck.data.screen.ChangePasswordScreenData
import com.freewdcmkt.bck.data.screen.FeedDetailScreenData
import com.freewdcmkt.bck.data.screen.HomeScreenData
import com.freewdcmkt.bck.data.screen.LaunchScreenData
import com.freewdcmkt.bck.data.screen.NotificationScreen
import com.freewdcmkt.bck.data.screen.PostFeedScreen
import com.freewdcmkt.bck.data.screen.SearchScreen
import com.freewdcmkt.bck.data.screen.SettingsScreenData
import com.freewdcmkt.bck.data.screen.UserProfileScreen
import com.freewdcmkt.bck.layout.ui.auth.ChangePasswordHost
import com.freewdcmkt.bck.layout.ui.community.FeedDetailLayout
import com.freewdcmkt.bck.layout.ui.community.PostFeedLayout
import com.freewdcmkt.bck.layout.ui.community.SearchLayout
import com.freewdcmkt.bck.layout.ui.other.About
import com.freewdcmkt.bck.layout.ui.other.BrowserLayout
import com.freewdcmkt.bck.layout.ui.other.LaunchUi
import com.freewdcmkt.bck.layout.ui.other.Settings
import com.freewdcmkt.bck.layout.ui.user.Notification
import com.freewdcmkt.bck.layout.ui.user.UserProfileLayout


class RefreshStateViewModel : ViewModel() {
    var feedRefresh by mutableStateOf(false)
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun FreewdAppNavHost(
    backStack: NavBackStack<NavKey>,
    showLaunchUi: Boolean = true,
    refreshViewModel: RefreshStateViewModel = viewModel()
) {
    val context = LocalContext.current

    val popBack:()-> Unit = {
        val activity = context as? Activity
        if (backStack.size > 1) backStack.removeLastOrNull() else activity?.finish()
    }
    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        modifier = Modifier.background(MaterialTheme.colorScheme.background),

        transitionSpec = {
            slideInHorizontally(
                initialOffsetX = { it / 4 },
                animationSpec = tween(320, easing = FastOutSlowInEasing)
            ) + fadeIn(tween(320)) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { -it / 4 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    ) + scaleOut(
                targetScale = 0.92f,
                animationSpec = tween(320, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(320))
        },

        predictivePopTransitionSpec = {
            (scaleIn(initialScale = 0.92f) + fadeIn()) togetherWith
                    (slideOutHorizontally(targetOffsetX = { it / 4 }) +
                            scaleOut(targetScale = 0.92f) +
                            fadeOut())
        },

        popTransitionSpec = {
            (scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            ) + fadeIn(
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            )) togetherWith
                    (slideOutHorizontally(
                        targetOffsetX = { it / 4 },
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + fadeOut(
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ))
        },
        entryProvider = entryProvider {
            entry<LaunchScreenData>{ if (showLaunchUi) LaunchUi() }
            entry<AuthScreenData> {AuthLayout()  }
            entry<HomeScreenData> {
                HomeNavHost(
                    refreshViewModel = refreshViewModel,
                    onToFeedDetail = { backStack.add(FeedDetailScreenData(it)) },
                    onToPostFeed = { backStack.add(PostFeedScreen()) },
                    onToNotification = { backStack.add(NotificationScreen()) },
                    onToSearch = { backStack.add(SearchScreen) },
                    onToSettings = { backStack.add(SettingsScreenData) },
                    onToUserProfile = { backStack.add(UserProfileScreen(it)) },
                    onToChangePassword = {backStack.add(ChangePasswordScreenData)}
                )
            }

            entry<SearchScreen> {
                SearchLayout(
                    onToFeedDetail = { id -> backStack.add(FeedDetailScreenData(id)) },
                    onToUserProfile = { uid -> backStack.add(UserProfileScreen(uid)) },
                    onBack = { popBack() }
                )
            }

            entry<UserProfileScreen> { args ->
                UserProfileLayout(
                    uid = args.uid,
                    onToFeedDetail = { id -> backStack.add(FeedDetailScreenData(id)) },
                    onBack = { popBack() }
                )
            }

            entry<FeedDetailScreenData> { args ->
                FeedDetailLayout(
                    args.id,
                    onDeleteFeed = {
                        refreshViewModel.feedRefresh = true
                        popBack()
                    },
                    onBack = { popBack() },
                    onToUserProfile = { backStack.add(UserProfileScreen(it)) },
                    onToEdit = {
                        backStack.removeLastOrNull()
                        backStack.add(PostFeedScreen(it))
                    }
                )
            }

            entry<BrowserScreenData> { args ->
                BrowserLayout(args.url, onBack = { popBack() })
            }

            entry<PostFeedScreen> { args ->
                PostFeedLayout(
                    feedData = args.data,
                    onUploaded = {
                        refreshViewModel.feedRefresh = true
                        popBack()
                    },
                    onBack = { popBack() }
                )
            }

            entry<NotificationScreen> {
                Notification(
                    onToFeedDetail = { id ->
                        backStack.add(FeedDetailScreenData(id = id))
                    },
                    onBack = { popBack()}
                )
            }
            entry<ChangePasswordScreenData> { ChangePasswordHost(onChangedPassword = { backStack.removeLastOrNull() }) }
            entry<AboutAppScreenData> { About() }
            entry<SettingsScreenData> {
                Settings(
                    onToAboutApp = { backStack.add(AboutAppScreenData) },
                    onToBrowser = { backStack.add(BrowserScreenData(it)) })
            }

        }
    )
}
