package com.github.abappi19.kmp_query_example.feature.users.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.InlineLoading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.feature.users.data.model.User
import com.github.abappi19.kmp_query_example.feature.users.domain.rememberUser
import com.github.abappi19.kmp_query_example.feature.users.domain.rememberUserPosts

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailPane(id: Int, showBack: Boolean, onBack: () -> Unit) {
    // Two independent queries for the same screen. They load in parallel and each has its own
    // loading and error state, so a slow posts request never holds up the profile.
    val user = rememberUser(id)
    val posts = rememberUserPosts(id)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(user.state.data?.name.orEmpty()) },
                navigationIcon = {
                    if (showBack) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
            )
        },
    ) { padding ->
        val profile = user.state.data
        when {
            profile == null && user.state.isError -> ErrorBox(user.state.error, user.refetch, Modifier.padding(padding))
            profile == null -> LoadingBox(Modifier.padding(padding))
            else -> LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Profile(profile) }
                item { Text("Posts", style = MaterialTheme.typography.titleMedium) }
                val list = posts.state.data?.posts
                when {
                    list == null && posts.state.isError -> item { Text("Couldn't load posts", color = MaterialTheme.colorScheme.error) }
                    list == null -> item { InlineLoading() }
                    list.isEmpty() -> item { Text("No posts yet", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    else -> items(list, key = { it.id }) { post ->
                        Column {
                            Text(post.title, style = MaterialTheme.typography.titleSmall)
                            Text(post.body, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            HorizontalDivider(Modifier.padding(top = 12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Profile(user: User) = Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
    AsyncImage(user.image, user.name, Modifier.size(96.dp).clip(CircleShape))
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(user.name, style = MaterialTheme.typography.headlineSmall)
        Text("@${user.username} · ${user.age}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        user.company?.let { Text("${it.title}, ${it.department} at ${it.name}") }
        Text(user.email)
        Text(user.phone)
        user.address?.let { Text("${it.city}, ${it.country}", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        user.university?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
