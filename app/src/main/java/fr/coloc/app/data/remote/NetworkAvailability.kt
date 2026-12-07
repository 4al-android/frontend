package fr.coloc.app.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class NetworkAvailability(context: Context) {
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
    private val lock = Any()
    private var apiReachable = true
    private val _hasNetwork = MutableStateFlow(hasValidatedNetwork())
    private val _isOnline = MutableStateFlow(_hasNetwork.value)

    val hasNetwork: StateFlow<Boolean> = _hasNetwork.asStateFlow()
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            updateNetworkState(hasValidatedNetwork())
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            updateNetworkState(capabilities.hasValidatedInternet())
        }

        override fun onLost(network: Network) {
            updateNetworkState(hasValidatedNetwork())
        }
    }

    init {
        connectivityManager?.registerDefaultNetworkCallback(callback)
    }

    fun markApiOnline() {
        synchronized(lock) {
            apiReachable = true
            updateCombinedState()
        }
    }

    fun markApiOffline() {
        synchronized(lock) {
            apiReachable = false
            updateCombinedState()
        }
    }

    private fun updateNetworkState(hasNetwork: Boolean) {
        synchronized(lock) {
            _hasNetwork.value = hasNetwork
            if (hasNetwork) apiReachable = true
            updateCombinedState()
        }
    }

    private fun updateCombinedState() {
        _isOnline.value = _hasNetwork.value && apiReachable
    }

    private fun hasValidatedNetwork(): Boolean {
        val manager = connectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        return manager.getNetworkCapabilities(network)?.hasValidatedInternet() ?: false
    }

    private fun NetworkCapabilities.hasValidatedInternet(): Boolean =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
