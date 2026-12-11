package com.github.abappi19.kmp_query_example.feature.users.presentation

import com.github.abappi19.kmp_query_example.core.query.rememberLoadMore
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.HeaderAction
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.Pagination
import com.github.abappi19.kmp_query_example.core.designsystem.components.ScreenHeader
import com.github.abappi19.kmp_query_example.core.designsystem.components.flatCardElevation
import com.github.abappi19.kmp_query_example.core.designsystem.components.selectableCardColors
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.core.query.rememberPrefetchOnIntent
import com.github.abappi19.kmp_query_example.feature.users.data.USERS_PER_PAGE
import com.github.abappi19.kmp_query_example.feature.users.data.model.UserSummary
import com.github.abappi19.kmp_query_example.feature.users.domain.prefetchUser
import com.github.abappi19.kmp_query_example.feature.users.domain.prefetchUserPage
import com.github.abappi19.kmp_query_example.feature.users.domain.rememberUserFeed
import com.github.abappi19.kmp_query_example.feature.users.domain.rememberUserPage
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.rememberIsFetching

/**
 * Phones scroll one endless list (an infinite query). Anything wider gets numbered pages
 * (one query per page), which is easier to navigate with a mouse. Both live under users.all,
 * so refresh and the cache are shared.
 */
@Composable
fun UserListPane(viewModel: UsersViewModel, selectedId: Int?, onOpen: (Int) -> Unit) {
    val compact = !currentWindowAdaptiveInfo().windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    if (compact) UserFeed(selectedId, onOpen) else UserPages(viewModel, selectedId, onOpen)
}

@Composable
private fun UsersHeader(total: Int?) {
    val client = LocalQueryClient.current
    ScreenHeader(
        title = "Users",
        subtitle = total?.let { "$it people" },
        actions = {
            // Users never go stale by themselves, so this is the only way to get fresh ones.
            HeaderAction(Icons.Filled.Refresh, "Refresh", busy = rememberIsFetching(QueryKeys.users.all) > 0, onClick = { client.invalidateQueries(QueryKeys.users.all) })
        },
    )
}

@Composable
private fun UserFeed(selectedId: Int?, onOpen: (Int) -> Unit) {
    val feed = rememberUserFeed()
    val state by feed.state.collectAsStateWithLifecycle()
    val loadingMore by feed.isFetchingNextPage.collectAsStateWithLifecycle()
    val users = remember(state.data) { state.data?.pages?.flatMap { it.users }.orEmpty() }

    Scaffold(topBar = { UsersHeader(state.data?.pages?.firstOrNull()?.total) }) { padding ->
        when {
            users.isEmpty() && state.isError -> ErrorBox(state.error, feed::refetch, Modifier.padding(padding))
            users.isEmpty() -> LoadingBox(Modifier.padding(padding))
            else -> PullToRefreshBox(state.isRefetching, feed::refetch, Modifier.padding(padding).fillMaxSize()) {
                val grid = rememberLazyGridState()
                val nearEnd by remember {
                    derivedStateOf {
                        val info = grid.layoutInfo
                        (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 4
                    }
                }
                val online = rememberLoadMore(feed, nearEnd, users.size)

                UserGrid(users, selectedId, onOpen, state = grid) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            when {
                                !online && feed.hasNextPage ->
                                    Text("You're offline. More will load when you're back.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                loadingMore -> CircularProgressIndicator()
                                state.isError && feed.hasNextPage -> TextButton(onClick = feed::fetchNextPage) { Text("Couldn't load more. Try again") }
                                !feed.hasNextPage -> Text("That's everyone", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserPages(viewModel: UsersViewModel, selectedId: Int?, onOpen: (Int) -> Unit) {
    val client = LocalQueryClient.current
    val result = rememberUserPage(viewModel.page)
    val state = result.state
    val data = state.data
    val pageCount = data?.let { (it.total + USERS_PER_PAGE - 1) / USERS_PER_PAGE } ?: 1
    val hasNext = viewModel.page + 1 < pageCount

    // As soon as this page is really here, fetch the next one in the background so "next" is instant.
    LaunchedEffect(viewModel.page, state.isPlaceholderData, hasNext) {
        if (data != null && !state.isPlaceholderData && hasNext) client.prefetchUserPage(viewModel.page + 1)
    }

    Scaffold(
        topBar = { UsersHeader(data?.total) },
        bottomBar = {
            // Wait for the real page before allowing another jump.
            if (data != null) Pagination(viewModel.page, pageCount, viewModel::goTo, enabled = !state.isPlaceholderData)
        },
    ) { padding ->
        when {
            data == null && state.isError -> ErrorBox(state.error, result.refetch, Modifier.padding(padding))
            data == null -> LoadingBox(Modifier.padding(padding))
            // The previous page stays visible but dimmed while the next one loads.
            else -> UserGrid(data.users, selectedId, onOpen, Modifier.padding(padding).alpha(if (state.isPlaceholderData) 0.5f else 1f))
        }
    }
}

@Composable
private fun UserGrid(
    users: List<UserSummary>,
    selectedId: Int?,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    footer: LazyGridScope.() -> Unit = {},
) = LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 280.dp),
    state = state,
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = modifier,
) {
    items(users, key = { it.id }) { user ->
        UserCard(user, selected = user.id == selectedId, onClick = { onOpen(user.id) })
    }
    footer()
}

@Composable
private fun UserCard(user: UserSummary, selected: Boolean, onClick: () -> Unit) {
    val client = LocalQueryClient.current
    val interactions = rememberPrefetchOnIntent(user.id) { client.prefetchUser(user.id) }
    Card(
        onClick = onClick,
        interactionSource = interactions,
        modifier = Modifier.hoverable(interactions),
        colors = selectableCardColors(selected),
        elevation = flatCardElevation(),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(user.image, user.name, Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(user.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                user.company?.let { Text("${it.title} at ${it.name}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
