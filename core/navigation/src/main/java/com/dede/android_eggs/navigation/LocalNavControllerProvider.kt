package com.dede.android_eggs.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import com.dede.android_eggs.local_provider.noLocalProvidedFor

val LocalNavigator = staticCompositionLocalOf<Navigator> {
    noLocalProvidedFor("LocalNavigator")
}
