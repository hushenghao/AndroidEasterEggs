package com.dede.android_eggs.views.main.compose

import androidx.compose.runtime.staticCompositionLocalOf
import com.dede.android_eggs.composable.KonfettiController
import com.dede.android_eggs.local_provider.noLocalProvidedFor

val LocalEasterEggLogoSensor = staticCompositionLocalOf<EasterEggLogoParallaxOffset> {
    noLocalProvidedFor("LocalEasterEggLogoSensor")
}

val LocalKonfettiState = staticCompositionLocalOf<KonfettiController> {
    noLocalProvidedFor("LocalKonfettiState")
}
