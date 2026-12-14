package com.frogobox.sdk.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Modern reactive network connectivity observer utilizing [ConnectivityManager.NetworkCallback]
 * wrapped in a coroutine [callbackFlow].
 *
 * Emits [FrogoConnectivityObserver.FrogoConnectivityStatus] changes in real-time.
 *
 * Created by Muhammad Faisal Amir
 * github.com/amirisback
 */
class FrogoNetworkConnectivityObserver(
    context: Context
) : FrogoConnectivityObserver {

    private val appContext: Context = context.applicationContext
    private val connectivityManager: ConnectivityManager? =
        ContextCompat.getSystemService(appContext, ConnectivityManager::class.java)

    override val isConnected: Boolean
        get() {
            val cm = connectivityManager ?: return false
            val network = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(network) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }

    override fun observe(): Flow<FrogoConnectivityObserver.FrogoConnectivityStatus> {
        return callbackFlow {
            val cm = connectivityManager
            if (cm == null) {
                trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Unavailable)
                close()
                return@callbackFlow
            }

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    super.onAvailable(network)
                    val caps = cm.getNetworkCapabilities(network)
                    val validated = caps != null &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    if (validated) {
                        trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Available)
                    }
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    super.onCapabilitiesChanged(network, networkCapabilities)
                    val validated =
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                            networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    if (validated) {
                        trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Available)
                    } else {
                        trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Lost)
                    }
                }

                override fun onLosing(network: Network, maxMsToLive: Int) {
                    super.onLosing(network, maxMsToLive)
                    trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Losing)
                }

                override fun onLost(network: Network) {
                    super.onLost(network)
                    trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Lost)
                }

                override fun onUnavailable() {
                    super.onUnavailable()
                    trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Unavailable)
                }
            }

            // Initial status emission
            if (isConnected) {
                trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Available)
            } else {
                trySend(FrogoConnectivityObserver.FrogoConnectivityStatus.Unavailable)
            }

            try {
                cm.registerDefaultNetworkCallback(callback)
            } catch (e: Exception) {
                close(e)
                return@callbackFlow
            }

            awaitClose {
                try {
                    cm.unregisterNetworkCallback(callback)
                } catch (_: Exception) {
                }
            }
        }.distinctUntilChanged()
    }
}
