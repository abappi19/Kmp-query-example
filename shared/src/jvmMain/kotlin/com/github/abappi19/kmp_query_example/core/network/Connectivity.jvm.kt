package com.github.abappi19.kmp_query_example.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.time.Duration.Companion.seconds

// The JVM has no "network changed" event, so try opening a connection to the API now and then.
// ponytail: 10s polling, so going offline is noticed up to 10s late. Fine for a desktop demo.
internal actual fun systemOnlineUpdates(): Flow<Boolean> = flow {
    while (true) {
        emit(runCatching { Socket().use { it.connect(InetSocketAddress("dummyjson.com", 443), 3_000) } }.isSuccess)
        delay(10.seconds)
    }
}.flowOn(Dispatchers.IO).distinctUntilChanged()
