package com.github.abappi19.kmp_query_example.core.network

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

private fun navigatorOnline(): Boolean = js("navigator.onLine")

private fun onOnlineOrOffline(callback: () -> Unit): Unit =
    js("{ window.addEventListener('online', callback); window.addEventListener('offline', callback); }")

// The browser fires "online" and "offline" events. We listen for the whole life of the page,
// since Connectivity collects this once and never stops.
internal actual fun systemOnlineUpdates(): Flow<Boolean> = callbackFlow {
    trySend(navigatorOnline())
    onOnlineOrOffline { trySend(navigatorOnline()) }
    awaitClose()
}.distinctUntilChanged()
