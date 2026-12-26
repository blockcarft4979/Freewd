package com.freewdcmkt.bck.layout.ui.community

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import com.freewdcmkt.bck.components.freewd.FeedCard
import com.freewdcmkt.bck.components.freewd.FreewdFooter
import com.freewdcmkt.bck.components.freewd.LoadingCard
import com.freewdcmkt.bck.viewmodel.community.FeedListViewmodel
import com.freewdcmkt.bck.viewmodel.community.FeedUiState
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(
    ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class
)
@Composable
fun FeedListUi(
    listState: LazyStaggeredGridState,
    onToFeedDetail: (id: Int) -> Unit,
    onToUserProfile: (uid: Int) -> Unit,
    onLike: (id: Int) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        val viewmodel: FeedListViewmodel = viewModel()
        val uiState by viewmodel.feedUiState.collectAsState()
        val feedListData by viewmodel.feedListData.collectAsState()
        val isLoadingMore by viewmodel.isLoadingMore.collectAsState()
        val hasMore by viewmodel.hasMore.collectAsState()

        val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

        val columns = when {
            windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> 3  // ≥ 840dp
            windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> 2    // 600dp ~ 840dp
            else -> 1  // Compact
        }

        val feedList = feedListData?.feed ?: emptyList()

        LaunchedEffect(listState) {
            snapshotFlow {
                // 瀑布流里 visibleItemsInfo 不一定严格按 index 排序，取最大 index
                val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo
                    .maxOfOrNull { it.index } ?: -1
                val totalCount = listState.layoutInfo.totalItemsCount
                totalCount > 0 && lastVisibleIndex >= totalCount - 1
            }.distinctUntilChanged().collect { isAtEnd ->
                if (isAtEnd) {
                    Log.d("FEED LAYOUT", "AT END")
                    viewmodel.loadMore()
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            when {
                uiState is FeedUiState.Loading && feedList.isEmpty() -> LoadingCard()

                else -> {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(columns),
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalItemSpacing = 4.dp,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(
                            items = feedList,
                            key = { it.id }
                        ) { feed ->
                            FeedCard(
                                feed = feed,
                                onClick = onToFeedDetail,
                                onLike = onLike,
                                onClickUserIcon = {
                                    if (feed.uid != 0) onToUserProfile(feed.uid)
                                },
                                cardPadding = if (columns == 1) PaddingValues(
                                    horizontal = 15.dp,
                                    vertical = 4.dp
                                ) else PaddingValues(
                                    start = 10.dp,
                                    end = 10.dp,
                                    top = 4.dp,
                                    bottom = 4.dp
                                )
                            )
                        }

                        if (isLoadingMore) {
                            item(span = StaggeredGridItemSpan.FullLine) {
                                LoadingCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                        .height(64.dp)
                                )
                            }
                        } else if (!hasMore && feedList.isNotEmpty()) {
                            item(span = StaggeredGridItemSpan.FullLine) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    Alignment.Center
                                ) {
                                    FreewdFooter()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}