package com.github.abappi19.kmp_query_example.feature.posts.presentation

import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.FilledIconButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.feature.posts.domain.rememberAddComment
import com.github.abappi19.kmp_query_example.feature.posts.domain.rememberLikePost
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.feature.posts.domain.rememberComments
import com.github.abappi19.kmp_query_example.feature.posts.domain.rememberPost
import com.github.abappi19.kmp_query_example.feature.users.domain.rememberUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailPane(id: Int, showBack: Boolean, onBack: () -> Unit) {
    val result = rememberPost(id)
    val post = result.state.data
    val comments = rememberComments(id)
    val like = rememberLikePost()
    val addComment = rememberAddComment(id)
    val commentState by addComment.state.collectAsStateWithLifecycle()
    var draft by rememberSaveable(id) { mutableStateOf("") }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val send = {
        if (draft.isNotBlank()) {
            addComment.mutate(draft.trim())
            draft = ""
            // The optimistic row lands at the end of the list, which may be off screen. Wait a frame
            // for it to be laid out, then bring it into view so you can see it went through.
            scope.launch {
                withFrameNanos { }
                list.animateScrollToItem((list.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(post?.title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (showBack) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
                actions = {
                    if (post != null) IconButton(onClick = { like.mutate(post) }) { Icon(Icons.Filled.Favorite, "Like") }
                },
            )
        },
        bottomBar = {
            if (post != null) {
                Column(Modifier.padding(12.dp).imePadding()) {
                    if (commentState.isError) Text("Couldn't post that comment, so we took it back.", color = MaterialTheme.colorScheme.error)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // One line, and Enter (or the keyboard's send key) sends it.
                        TextField(
                            draft,
                            { draft = it },
                            Modifier.weight(1f),
                            placeholder = { Text("Write a comment") },
                            singleLine = true,
                            shape = CircleShape,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { send() }),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                        )
                        FilledIconButton(enabled = draft.isNotBlank(), onClick = send) { Icon(Icons.AutoMirrored.Filled.Send, "Send") }
                    }
                }
            }
        },
    ) { padding ->
        when {
            post == null && result.state.isError -> ErrorBox(result.state.error, result.refetch, Modifier.padding(padding))
            post == null -> LoadingBox(Modifier.padding(padding))
            else -> LazyColumn(Modifier.padding(padding), state = list, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Author(post.userId) }
                item { Text(post.title, style = MaterialTheme.typography.headlineSmall) }
                item { Text(post.body, style = MaterialTheme.typography.bodyLarge) }
                item {
                    Text(
                        "♥ ${post.reactions.likes} · ${post.views} views · ${post.tags.joinToString(" ") { "#$it" }}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item { Text("Comments", style = MaterialTheme.typography.titleMedium) }
                val list = comments.state.data?.comments
                when {
                    list == null && comments.state.isError -> item { Text("Couldn't load comments", color = MaterialTheme.colorScheme.error) }
                    list == null -> item { InlineLoading() }
                    list.isEmpty() -> item { Text("No comments yet", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    else -> items(list, key = { it.id }) { comment ->
                        // The negative id is our optimistic row, still on its way to the server.
                        Column(Modifier.alpha(if (comment.id < 0) 0.5f else 1f)) {
                            Text(comment.user.fullName, style = MaterialTheme.typography.labelLarge)
                            Text(comment.body, style = MaterialTheme.typography.bodyMedium)
                            HorizontalDivider(Modifier.padding(top = 12.dp))
                        }
                    }
                }
            }
        }
    }
}

// A dependent query: we only know who wrote the post once the post is here. It reuses the Users
// feature's query, so if you've opened this person on the Users tab it's already cached (and the
// other way round).
@Composable
private fun Author(userId: Int) {
    val user = rememberUser(userId).state.data
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (user == null) {
            InlineLoading()
        } else {
            AsyncImage(user.image, user.name, Modifier.size(40.dp).clip(CircleShape))
            Column {
                Text(user.name, style = MaterialTheme.typography.titleSmall)
                Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
