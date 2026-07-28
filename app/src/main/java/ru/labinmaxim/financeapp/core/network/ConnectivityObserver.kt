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
import kotlinx.coroutines.flow.onStart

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
    override val isOnline: Flow<Boolean> = callbackFlowOnline()
        .onStart { emit(currentlyOnline()) }
        .distinctUntilChanged()
        .debounce { online -> if (online) 0L else OFFLINE_DEBOUNCE_MS }
        .distinctUntilChanged()

    private fun currentlyOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.indicatesOnline()
    }

    private fun callbackFlowOnline(): Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(currentlyOnline())
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                trySend(caps.indicatesOnline())
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }

    private companion object {
        const val OFFLINE_DEBOUNCE_MS = 2_500L
    }
}
