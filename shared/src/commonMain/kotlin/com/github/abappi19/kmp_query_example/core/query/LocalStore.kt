package com.github.abappi19.kmp_query_example.core.query

import dev.axonpack.kmpquery.NetworkMode
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryKey
import dev.axonpack.kmpquery.QueryOptions
import dev.axonpack.kmpquery.persist
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration

/**
 * State that only lives on this device, kept in kmp-query like any other query (TanStack's
 * "client-only query"): it never goes stale, never hits the network, and is saved to disk.
 *
 * Why: dummyjson accepts writes but never saves them, so every refetch would bring back the
 * server's old data and wipe what you did. Instead each write is recorded here with setQueryData,
 * and the feature's query functions lay these records over whatever the server returns.
 */
class LocalStore<T>(val key: QueryKey, private val empty: T, private val options: QueryOptions.() -> Unit) {
    private val lock = Mutex()

    /** The first call restores it from disk; after that it's just the cache. */
    suspend fun read(client: QueryClient): T =
        // Returning what's cached (not `empty`) means "Invalidate" on the Cache tab can't wipe it.
        client.fetchQuery(key, options) { client.getQueryData<T>(key) ?: empty }

    /** Read-modify-write under a lock, so two quick taps can't overwrite each other. setQueryData also saves to disk. */
    suspend fun update(client: QueryClient, change: (T) -> T) = lock.withLock {
        client.setQueryData(key, change(read(client)))
    }
}

inline fun <reified T> localStore(key: QueryKey, empty: T) = LocalStore(key, empty) {
    staleTime = Duration.INFINITE
    gcTime = Duration.INFINITE
    networkMode = NetworkMode.Always
    persist<T>()
}
