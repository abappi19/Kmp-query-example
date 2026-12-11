package com.github.abappi19.kmp_query_example.core.network

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Emits whether the platform thinks we're online, and again every time that changes. */
internal expect fun systemOnlineUpdates(): Flow<Boolean>

// kmp-query doesn't watch the network itself, it just follows whatever flow we give it. While this
// says offline, fetches pause instead of failing, and they pick up again when we're back.
object Connectivity {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val system: StateFlow<Boolean> = systemOnlineUpdates().stateIn(scope, SharingStarted.Eagerly, true)

    // The "Pretend I'm offline" switch on the Cache tab, handy for trying offline mode at your desk.
    val forcedOffline = MutableStateFlow(false)

    val online: StateFlow<Boolean> =
        combine(system, forcedOffline) { up, forced -> up && !forced }.stateIn(scope, SharingStarted.Eagerly, true)
}
