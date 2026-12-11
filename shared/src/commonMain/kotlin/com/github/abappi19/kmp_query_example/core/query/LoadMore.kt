package com.github.abappi19.kmp_query_example.core.query

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.network.Connectivity
import dev.axonpack.kmpquery.InfiniteQuery

/**
 * Loads the next page of [feed] while the list is [nearEnd], and returns whether we're online so
 * the footer can say why nothing more is coming.
 *
 * Only online: in kmp-query 2.1.0, fetchNextPage() calls the page fetcher directly instead of
 * pausing while offline like every other fetch does, so it would load straight through
 * "Pretend I'm offline". When the connection comes back this runs again and carries on.
 * ponytail: drop the online check once the library pauses page loads itself.
 */
@Composable
fun rememberLoadMore(feed: InfiniteQuery<*, *>, nearEnd: Boolean, loaded: Int): Boolean {
    val online by Connectivity.online.collectAsStateWithLifecycle()
    LaunchedEffect(nearEnd, loaded, online) {
        if (online && nearEnd && feed.hasNextPage) feed.fetchNextPage()
    }
    return online
}
