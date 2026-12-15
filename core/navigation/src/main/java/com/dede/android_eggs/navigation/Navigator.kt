package com.dede.android_eggs.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

/**
 * Handles navigation events (forward and back) on a single back stack.
 */
class Navigator(
    val startRoute: NavKey,
    val backStack: NavBackStack<NavKey>,
) {

    companion object {

        @Composable
        fun rememberNavigator(startRoute: NavKey): Navigator {
            val backStack = rememberNavBackStack(startRoute)
            return remember(startRoute, backStack) {
                Navigator(startRoute = startRoute, backStack = backStack)
            }
        }
    }

    val currentRoute: NavKey?
        get() = backStack.lastOrNull()

    fun navigate(route: NavKey) {
        backStack.add(route)
    }

    /**
     * Replaces the back stack with a synthetic back stack ending at [route]:
     * `[startRoute]` when [route] is the start route, or `[startRoute, route]` otherwise.
     * Preserves the existing bottom [startRoute] entry when present.
     */
    fun resetTo(route: NavKey) {
        if (route == startRoute && backStack.size == 1 && backStack.first() == startRoute) {
            return
        }
        if (route != startRoute && backStack.size == 2 &&
            backStack.first() == startRoute && backStack.last() == route
        ) {
            return
        }
        if (backStack.isEmpty() || backStack.first() != startRoute) {
            backStack.clear()
            backStack.add(startRoute)
        } else {
            while (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        }
        if (route != startRoute) {
            backStack.add(route)
        }
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }
}
