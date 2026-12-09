package com.dede.android_eggs.composable

import android.content.Context
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.dede.basic.provider.SnapshotProvider

abstract class ComposeSnapshotProvider : SnapshotProvider() {

    @Composable
    abstract fun Content(modifier: Modifier)

    final override fun create(context: Context): View {
        return ComposeView(context).apply {
            setContent {
                Content(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
