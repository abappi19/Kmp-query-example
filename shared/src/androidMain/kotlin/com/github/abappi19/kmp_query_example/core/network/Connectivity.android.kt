package com.github.abappi19.kmp_query_example.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf

private var appContext: Context? = null

/** Call once from the Activity before showing the app, so we can reach ConnectivityManager. */
fun initConnectivity(context: Context) {
    appContext = context.applicationContext
}

internal actual fun systemOnlineUpdates(): Flow<Boolean> {
    val manager = appContext?.getSystemService(ConnectivityManager::class.java) ?: return flowOf(true)
    return callbackFlow {
        fun NetworkCapabilities?.hasInternet() = this?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        trySend(manager.getNetworkCapabilities(manager.activeNetwork).hasInternet())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(capabilities.hasInternet())
            }

            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        manager.registerDefaultNetworkCallback(callback)
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
