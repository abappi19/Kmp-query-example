package com.github.abappi19.kmp_query_example.feature.posts.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.selectableCardColors
import com.github.abappi19.kmp_query_example.core.designsystem.components.flatCardElevation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Post
import com.github.abappi19.kmp_query_example.feature.posts.domain.rememberPostFeed
import com.github.abappi19.kmp_query_example.feature.posts.domain.rememberQuote

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListPane(selectedId: Int?, onOpen: (Int) -> Unit) {
    val feed = rememberPostFeed()
    val state by feed.state.collectAsStateWithLifecycle()
    val loadingMore by feed.isFetchingNextPage.collectAsStateWithLifecycle()
    val posts = remember(state.data) { state.data?.pages?.flatMap { it.posts }.orEmpty() }

    Scaffold(topBar = { TopAppBar(title = { Text("Posts") }) }) { padding ->
        when {
            posts.isEmpty() && state.isError -> ErrorBox(state.error, feed::refetch, Modifier.padding(padding))
            posts.isEmpty() -> LoadingBox(Modifier.padding(padding))
            else -> PullToRefreshBox(state.isRefetching, feed::refetch, Modifier.padding(padding).fillMaxSize()) {
                val list = rememberLazyListState()
                val nearEnd by remember {
                    derivedStateOf {
                        val info = list.layoutInfo
                        (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 4
                    }
                }
                LaunchedEffect(nearEnd, posts.size) { if (nearEnd && feed.hasNextPage) feed.fetchNextPage() }

                LazyColumn(state = list, contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { QuoteCard() }
                    items(posts, key = { it.id }) { post ->
                        PostCard(post, selected = post.id == selectedId, onClick = { onOpen(post.id) })
                    }
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            when {
                                loadingMore -> CircularProgressIndicator()
                                state.isError && feed.hasNextPage -> TextButton(onClick = feed::fetchNextPage) { Text("Couldn't load more. Try again") }
                                !feed.hasNextPage -> Text("You've reached the end")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteCard() {
    val quote = rememberQuote().state.data ?: return
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("“${quote.quote}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
            Text("— ${quote.author} · refreshes every 30s", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PostCard(post: Post, selected: Boolean, onClick: () -> Unit) = Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    colors = selectableCardColors(selected),
        elevation = flatCardElevation(),
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(post.title, style = MaterialTheme.typography.titleMedium)
        Text(post.body, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text(
            "♥ ${post.reactions.likes} · ${post.views} views · ${post.tags.joinToString(" ") { "#$it" }}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
