package com.github.abappi19.kmp_query_example.feature.users.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.users.data.UserApi
import com.github.abappi19.kmp_query_example.feature.users.data.model.User
import com.github.abappi19.kmp_query_example.feature.users.data.model.UserPage
import com.github.abappi19.kmp_query_example.feature.users.data.model.UserPosts
import com.github.abappi19.kmp_query_example.feature.users.data.USERS_PER_PAGE
import dev.axonpack.kmpquery.InfiniteData
import dev.axonpack.kmpquery.InfiniteOptions
import dev.axonpack.kmpquery.InfiniteQuery
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryOptions
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.QueryResult
import dev.axonpack.kmpquery.compose.rememberInfiniteQuery
import dev.axonpack.kmpquery.compose.rememberQuery
import dev.axonpack.kmpquery.keepPreviousData
import dev.axonpack.kmpquery.persist

// Users never go stale on their own (see setQueryDefaults in QueryClient.kt). They're persisted,
// so after the first visit this screen works offline, and the refresh button is how you get new data.
private val pageOptions: QueryOptions.() -> Unit = { persist<UserPage>() }
private val userOptions: QueryOptions.() -> Unit = { persist<User>() }

// Numbered pages for wider screens. keepPreviousData leaves the current page on screen while
// the next one loads, so the list doesn't flash empty between pages.
// Phones scroll one endless list instead. Same pages from the same endpoint, just stitched
// together; the next one starts where the last ended, until we reach total. Persisted too.
private val feedPaging = InfiniteOptions<UserPage, Int>(initialPageParam = 0) { last, _, _, _ ->
    (last.skip + last.limit).takeIf { it < last.total }
}

@Composable
fun rememberUserFeed(): InfiniteQuery<UserPage, Int> = LocalQueryClient.current.rememberInfiniteQuery(
    QueryKeys.users.feed,
    feedPaging,
    { persist<InfiniteData<UserPage, Int>>() },
) { skip -> UserApi.page(skip / USERS_PER_PAGE) }

@Composable
fun rememberUserPage(page: Int): QueryResult<UserPage> = rememberQuery(
    QueryKeys.users.page(page),
    {
        pageOptions()
        placeholderData = keepPreviousData
    },
) { UserApi.page(page) }

suspend fun QueryClient.prefetchUserPage(page: Int) =
    prefetchQuery(QueryKeys.users.page(page), pageOptions) { UserApi.page(page) }

@Composable
fun rememberUser(id: Int): QueryResult<User> = rememberQuery(QueryKeys.users.detail(id), userOptions) { UserApi.user(id) }

suspend fun QueryClient.prefetchUser(id: Int) = prefetchQuery(QueryKeys.users.detail(id), userOptions) { UserApi.user(id) }

@Composable
fun rememberUserPosts(id: Int): QueryResult<UserPosts> =
    rememberQuery(QueryKeys.users.posts(id), { persist<UserPosts>() }) { UserApi.posts(id) }
