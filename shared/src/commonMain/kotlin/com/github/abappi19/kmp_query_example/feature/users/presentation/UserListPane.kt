package com.github.abappi19.kmp_query_example.feature.users.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.selectableCardColors
import com.github.abappi19.kmp_query_example.core.designsystem.components.flatCardElevation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.github.abappi19.kmp_query_example.core.designsystem.components.HeaderAction
import com.github.abappi19.kmp_query_example.core.designsystem.components.ScreenHeader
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
            ScreenHeader(
                title = "Users",
                subtitle = data?.let { "Page ${viewModel.page + 1} of $pageCount · ${it.total} people" },
                actions = {
                    HeaderAction(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous page", onClick = viewModel::previous, enabled = viewModel.page > 0)
                    // Wait for the real page before allowing another jump.
                    HeaderAction(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next page", onClick = viewModel::next, enabled = hasNext && !state.isPlaceholderData)
                    // Users never go stale by themselves, so this is the only way to get fresh ones.
                    HeaderAction(Icons.Filled.Refresh, "Refresh", busy = rememberIsFetching(QueryKeys.users.all) > 0, onClick = { client.invalidateQueries(QueryKeys.users.all) })
                },
            )
        },
    ) { padding ->
        when {
            data == null && state.isError -> ErrorBox(state.error, result.refetch, Modifier.padding(padding))
            data == null -> LoadingBox(Modifier.padding(padding))
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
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
