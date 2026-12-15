package com.dede.android_eggs.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

private object PendingDeepLinkStore {
    private val _pendingNavKey = MutableStateFlow<NavKey?>(null)
    val pendingNavKey: StateFlow<NavKey?> = _pendingNavKey.asStateFlow()

    fun set(route: NavKey) {
        _pendingNavKey.value = route
    }

    fun consume(): NavKey? {
        return _pendingNavKey.getAndUpdate { null }
    }
}

object DeepLink {

    val pendingNavKey: StateFlow<NavKey?>
        get() = PendingDeepLinkStore.pendingNavKey

    fun setNavKey(route: NavKey) {
        PendingDeepLinkStore.set(route)
    }

    fun handleNavKey(navigator: Navigator): Boolean {
        val route = PendingDeepLinkStore.consume() ?: return false
        navigator.resetTo(route)
        return true
    }
}
