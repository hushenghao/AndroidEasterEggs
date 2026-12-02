package com.dede.android_eggs.my_eggs

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.dede.android_eggs.my_eggs.ui.MyEggEditorScreen
import com.dede.android_eggs.navigation.EasterEggsDestination
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object MyEggEditorDestination : EasterEggsDestination, EasterEggsDestination.Provider {

    override val route: NavKey = EasterEggsDestination.MyEggEditor()

    @Composable
    override fun Content(route: NavKey) {
        val editorRoute = route as EasterEggsDestination.MyEggEditor
        MyEggEditorScreen(eggId = editorRoute.eggId)
    }

    @IntoSet
    @Provides
    override fun provider(): EasterEggsDestination = this
}
