package com.freewdcmkt.bck.layout.ui.community

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.freewdcmkt.bck.components.freewd.FeedCard
import com.freewdcmkt.bck.components.freewd.FreewdFooter
import com.freewdcmkt.bck.components.freewd.LoadingCard
import com.freewdcmkt.bck.viewmodel.community.FeedListViewmodel
import com.freewdcmkt.bck.viewmodel.community.FeedUiState
import kotlinx.coroutines.flow.distinctUntilChanged


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedListUi(
    listState: LazyListState,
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

        val listState = listState

        val feedList = feedListData?.feed ?: emptyList()

        LaunchedEffect(listState) {
            snapshotFlow {
                val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                val totalCount = listState.layoutInfo.totalItemsCount
                lastVisible?.index == totalCount - 1
            }.distinctUntilChanged().collect { isAtEnd ->
                if (isAtEnd) {
                    Log.d("FEED LAYOUT", "AT END")
                    viewmodel.loadMore()
                }
            }
        }


        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            when {

                uiState is FeedUiState.Loading && feedList.isEmpty() -> LoadingCard()

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                    ) {
                        items(
                            items = feedList, key = { it.id }) { feed ->
                            FeedCard(
                                feed,
                                onClick = onToFeedDetail,
                                onLike = onLike,
                                onClickUserIcon = { if (feed.uid != 0) onToUserProfile(feed.uid) }
                            )
                        }
                        if (isLoadingMore) {
                            item {
                                LoadingCard(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .height(64.dp)
                                )
                            }
                        } else if (!hasMore && feedList.isNotEmpty()) {
                            item {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp), Alignment.Center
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


