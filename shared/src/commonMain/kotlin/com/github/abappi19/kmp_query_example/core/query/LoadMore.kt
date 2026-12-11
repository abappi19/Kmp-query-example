package com.github.abappi19.kmp_query_example.core.query

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.network.Connectivity
import dev.axonpack.kmpquery.InfiniteQuery

/**
 * Loads the next page of [feed] while the list is [nearEnd], and returns whether we're online so
 * the footer can say why nothing more is coming. Offline, fetchNextPage() pauses and picks up again
 * when the connection comes back.
 */
@Composable
fun rememberLoadMore(feed: InfiniteQuery<*, *>, nearEnd: Boolean, loaded: Int): Boolean {
    val online by Connectivity.online.collectAsStateWithLifecycle()
    LaunchedEffect(nearEnd, loaded) {
        if (nearEnd && feed.hasNextPage) feed.fetchNextPage()
    }
    return online
}
