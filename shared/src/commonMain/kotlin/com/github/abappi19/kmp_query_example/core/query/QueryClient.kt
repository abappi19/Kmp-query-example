package com.github.abappi19.kmp_query_example.core.query

import dev.axonpack.kmpquery.Persistence
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryOptions
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

// ponytail: always online for now. Swap in a real network monitor per platform when offline mode matters.
val isOnline = MutableStateFlow(true)

// One cache for the whole app. Bump the buster whenever a persisted model changes shape,
// otherwise old JSON on disk would fail to decode (kmp-query drops it, but cleanly is nicer).
val queryClient = QueryClient(
    defaultOptions = QueryOptions(staleTime = 30.seconds).apply {
        // Retry network hiccups and server errors twice, but a 4xx (bad id, bad request) will
        // never succeed on a second try, so fail fast and show the error.
        shouldRetry = { failures, error -> error !is ClientRequestException && failures < 2 }
    },
    persistence = Persistence(SettingsPersistor(), buster = "v1", maxAge = 7.days),
    online = isOnline,
).apply {
    // The catalogue barely changes, so anything under "products" stays fresh for a while.
    setQueryDefaults(QueryKeys.products.all) { staleTime = 5.minutes }
    // People don't change much either; users only refetch when someone asks for it.
    setQueryDefaults(QueryKeys.users.all) { staleTime = Duration.INFINITE }
}
