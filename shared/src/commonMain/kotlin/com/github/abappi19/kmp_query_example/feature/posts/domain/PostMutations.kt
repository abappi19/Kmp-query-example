package com.github.abappi19.kmp_query_example.feature.posts.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.posts.data.PostApi
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Comment
import com.github.abappi19.kmp_query_example.feature.posts.data.model.CommentPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.CommentUser
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Post
import dev.axonpack.kmpquery.Mutation
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.rememberMutation

// There's no login in this example, so comments are posted as dummyjson user 1.
private val me = CommentUser(id = 1, username = "emilys", fullName = "You")

private class LikeSnapshot(val post: Post?, val feed: PostFeed?)

private fun QueryClient.patchPost(id: Int, change: (Post) -> Post) {
    getQueryData<Post>(QueryKeys.posts.detail(id))?.let { setQueryData(QueryKeys.posts.detail(id), change(it)) }
    setQueriesData<PostFeed?>(QueryKeys.posts.feed) { feed ->
        feed?.copy(pages = feed.pages.map { page -> page.copy(posts = page.posts.map { if (it.id == id) change(it) else it }) })
    }
}

@Composable
fun rememberLikePost(): Mutation<Post, Post> {
    val client = LocalQueryClient.current
    return rememberMutation({
        onMutate = { post ->
            LikeSnapshot(client.getQueryData(QueryKeys.posts.detail(post.id)), client.getQueryData(QueryKeys.posts.feed)).also {
                // Show it now, and remember it so the next refetch doesn't take it back.
                client.patchPost(post.id) { it.copy(reactions = it.reactions.copy(likes = it.reactions.likes + 1)) }
                postEdits.update(client) { e -> e.copy(likes = e.likes + (post.id to (e.likes[post.id] ?: 0) + 1)) }
            }
        }
        // The server only echoes back some fields (no view count), so take just the reactions from it.
        onSuccess = { saved, post, _ -> client.patchPost(post.id) { it.copy(reactions = saved.reactions) } }
        onError = { _, post, context ->
            postEdits.update(client) { e -> e.copy(likes = e.likes + (post.id to ((e.likes[post.id] ?: 1) - 1))) }
            val before = context as LikeSnapshot
            before.post?.let { client.setQueryData(QueryKeys.posts.detail(post.id), it) }
            before.feed?.let { client.setQueryData(QueryKeys.posts.feed, it) }
        }
    }) { post -> PostApi.react(post.id, post.reactions.copy(likes = post.reactions.likes + 1)) }
}

private const val SENDING_ID = -1

// Far above dummyjson's ids (a few hundred), so ours never clash with the server's.
private const val LOCAL_COMMENT_IDS = 1_000_000

@Composable
fun rememberAddComment(postId: Int): Mutation<String, Comment> {
    val client = LocalQueryClient.current
    val key = QueryKeys.posts.comments(postId)
    return rememberMutation({
        // One comment at a time per post, so there's only ever one "sending" row.
        scope = "comment-$postId"
        onMutate = { body ->
            client.getQueryData<CommentPage>(key).also { before ->
                before?.let { client.setQueryData(key, it.copy(comments = it.comments + Comment(SENDING_ID, body, postId, user = me))) }
            }
        }
        onSuccess = { created, _, _ ->
            // dummyjson hands every new comment the same id and then forgets it. Give ours an id of
            // its own, keep it in the local edits so refetches bring it back, and swap out the
            // "sending" row.
            var mine = created
            postEdits.update(client) { e ->
                val existing = e.comments[postId].orEmpty()
                mine = created.copy(id = LOCAL_COMMENT_IDS + e.comments.values.sumOf { it.size }, user = me)
                e.copy(comments = e.comments + (postId to existing + mine))
            }
            client.setQueriesData<CommentPage?>(key) { page ->
                page?.copy(comments = page.comments.filterNot { it.id == SENDING_ID } + mine)
            }
        }
        onError = { _, _, before -> (before as CommentPage?)?.let { client.setQueryData(key, it) } }
    }) { body -> PostApi.addComment(postId, body, me.id) }
}
