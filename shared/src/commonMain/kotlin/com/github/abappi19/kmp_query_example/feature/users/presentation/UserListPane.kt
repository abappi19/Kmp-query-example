package com.github.abappi19.kmp_query_example.feature.users.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.selectableCardColors
import com.github.abappi19.kmp_query_example.core.designsystem.components.flatCardElevation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.core.query.rememberPrefetchOnIntent
import com.github.abappi19.kmp_query_example.feature.users.data.USERS_PER_PAGE
import com.github.abappi19.kmp_query_example.feature.users.data.model.UserSummary
import com.github.abappi19.kmp_query_example.feature.users.domain.prefetchUser
import com.github.abappi19.kmp_query_example.feature.users.domain.prefetchUserPage
import com.github.abappi19.kmp_query_example.feature.users.domain.rememberUserPage
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.rememberIsFetching

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListPane(viewModel: UsersViewModel, selectedId: Int?, onOpen: (Int) -> Unit) {
    val client = LocalQueryClient.current
    val result = rememberUserPage(viewModel.page)
    val state = result.state
    val data = state.data
    val pageCount = data?.let { (it.total + USERS_PER_PAGE - 1) / USERS_PER_PAGE } ?: 1
    val hasNext = viewModel.page + 1 < pageCount

    // As soon as this page is really here, fetch the next one in the background so "Next" is instant.
    LaunchedEffect(viewModel.page, state.isPlaceholderData, hasNext) {
        if (data != null && !state.isPlaceholderData && hasNext) client.prefetchUserPage(viewModel.page + 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Users") },
                actions = {
                    if (rememberIsFetching(QueryKeys.users.all) > 0) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    // Users never go stale by themselves, so this is the only way to get fresh ones.
                    IconButton(onClick = { client.invalidateQueries(QueryKeys.users.all) }) { Icon(Icons.Filled.Refresh, "Refresh") }
                },
            )
        },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = viewModel::previous, enabled = viewModel.page > 0) { Text("Previous") }
                    Text("Page ${viewModel.page + 1} of $pageCount")
                    // Wait for the real page before allowing another jump.
                    TextButton(onClick = viewModel::next, enabled = hasNext && !state.isPlaceholderData) { Text("Next") }
                }
            }
        },
    ) { padding ->
        when {
            data == null && state.isError -> ErrorBox(state.error, result.refetch, Modifier.padding(padding))
            data == null -> LoadingBox(Modifier.padding(padding))
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                // The previous page stays visible but dimmed while the next one loads.
                modifier = Modifier.padding(padding).alpha(if (state.isPlaceholderData) 0.5f else 1f),
            ) {
                items(data.users, key = { it.id }) { user ->
                    UserCard(user, selected = user.id == selectedId, onClick = { onOpen(user.id) })
                }
            }
        }
    }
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
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(user.image, user.name, Modifier.size(56.dp).clip(CircleShape))
            Column {
                Text(user.name, style = MaterialTheme.typography.titleMedium)
                user.company?.let { Text("${it.title} at ${it.name}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
