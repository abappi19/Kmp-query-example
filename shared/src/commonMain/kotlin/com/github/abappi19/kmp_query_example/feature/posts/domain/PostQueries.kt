package com.github.abappi19.kmp_query_example.feature.posts.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.posts.data.PostApi
import com.github.abappi19.kmp_query_example.feature.posts.data.model.CommentPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Post
import com.github.abappi19.kmp_query_example.feature.posts.data.model.PostPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Quote
import dev.axonpack.kmpquery.InfiniteData
import dev.axonpack.kmpquery.InfiniteOptions
import dev.axonpack.kmpquery.InfiniteQuery
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.QueryResult
import dev.axonpack.kmpquery.compose.rememberInfiniteQuery
import dev.axonpack.kmpquery.compose.rememberQuery
import dev.axonpack.kmpquery.persist
import kotlin.time.Duration.Companion.seconds

internal typealias PostFeed = InfiniteData<PostPage, Int>

private val feedPaging = InfiniteOptions<PostPage, Int>(initialPageParam = 0) { last, _, _, _ ->
    (last.skip + last.limit).takeIf { it < last.total }
}

@Composable
fun rememberPostFeed(): InfiniteQuery<PostPage, Int> {
    val client = LocalQueryClient.current
    return client.rememberInfiniteQuery(
    QueryKeys.posts.feed,
    feedPaging,
    { persist<PostFeed>() },
) { skip ->
    // Every fetch gets your own likes laid back on top, since the server forgets them.
    val edits = postEdits.read(client)
    PostApi.page(skip).let { page -> page.copy(posts = page.posts.map(edits::applyTo)) }
}
}

// The feed already has every field a post has, so the detail starts from that copy instead of
// a spinner. initialData counts as just fetched, so it won't refetch until it goes stale.
@Composable
fun rememberPost(id: Int): QueryResult<Post> {
    val client = LocalQueryClient.current
    return rememberQuery(
        QueryKeys.posts.detail(id),
        {
            persist<Post>()
            initialData = {
                client.getQueryData<PostFeed>(QueryKeys.posts.feed)?.pages?.firstNotNullOfOrNull { page ->
                    page.posts.find { it.id == id }
                }
            }
        },
    ) { postEdits.read(client).applyTo(PostApi.post(id)) }
}

// The server's comments plus the ones you wrote, which only exist on this device.
@Composable
fun rememberComments(postId: Int): QueryResult<CommentPage> {
    val client = LocalQueryClient.current
    return rememberQuery(QueryKeys.posts.comments(postId)) { postEdits.read(client).applyTo(postId, PostApi.comments(postId)) }
}

// A new quote every 30 seconds while the posts tab is on screen. Polling stops by itself when
// nothing is looking at it, and the last quote is saved so there's one to show offline.
@Composable
fun rememberQuote(): QueryResult<Quote> = rememberQuery(
    QueryKeys.posts.quote,
    {
        refetchInterval = 30.seconds
        persist<Quote>()
    },
) { PostApi.randomQuote() }
