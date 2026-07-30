package ru.labinmaxim.financeapp.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged

/** Observes whether the device currently has usable internet connectivity. */
interface ConnectivityObserver {
    /** Emits `true` while the network is available, `false` otherwise. */
    val isOnline: Flow<Boolean>
}

/**
 * "Online enough to reach the API": the network advertises INTERNET and is not a
 * captive portal. We deliberately do NOT require [NetworkCapabilities.NET_CAPABILITY_VALIDATED]
 * — that flag only means Android's own probe to its `generate_204` endpoints
 * succeeded, which fails on networks that block those Google hosts (emulators,
 * some VPN/corporate/RU setups) even though our API host is perfectly reachable.
 */
private fun NetworkCapabilities.indicatesOnline(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        !hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)

class ConnectivityObserverImpl(
    private val context: Context,
) : ConnectivityObserver {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    /**
     * Debounce only the drop to offline: while switching networks (Wi-Fi ↔ cell)
     * connectivity can blip `false` for a moment. Holding the `false` for
     * [OFFLINE_DEBOUNCE_MS] swallows that transient window, while going back
     * online is emitted immediately and a connection that stays down still
     * surfaces the banner.
     */
    @OptIn(FlowPreview::class)
    override val isOnline: Flow<Boolean> = networkStateFlow()
        .distinctUntilChanged()
        .debounce { online -> if (online) 0L else OFFLINE_DEBOUNCE_MS }
        .distinctUntilChanged()

    private fun currentlyOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.indicatesOnline()
    }

    /**
     * Tracks the set of usable networks and emits `true` while it's non-empty. We
     * keep the set explicitly instead of re-reading [currentlyOnline] inside
     * [ConnectivityManager.NetworkCallback.onLost]: right when a network drops,
     * `activeNetwork` may still point at the dying network and report INTERNET, so
     * re-reading it would miss the offline transition and the banner would never show.
     */
    private fun networkStateFlow(): Flow<Boolean> = callbackFlow {
        val onlineNetworks = mutableSetOf<Network>()
        fun emitState() {
            trySend(onlineNetworks.isNotEmpty())
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                onlineNetworks += network
                emitState()
            }

            override fun onLost(network: Network) {
                onlineNetworks -= network
                emitState()
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (caps.indicatesOnline()) onlineNetworks += network else onlineNetworks -= network
                emitState()
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)
        // Seed the initial state (e.g. launched already offline → emit false).
        trySend(currentlyOnline())
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }

    private companion object {
        const val OFFLINE_DEBOUNCE_MS = 2_500L
    }
}
