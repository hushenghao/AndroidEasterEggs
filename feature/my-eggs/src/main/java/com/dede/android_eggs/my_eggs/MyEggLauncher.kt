package com.dede.android_eggs.my_eggs

import android.content.Context
import android.content.Intent
import com.dede.android_eggs.egg_stats.EggLaunchSource
import com.dede.android_eggs.egg_stats.EggStatsRepository
import com.dede.android_eggs.my_eggs.model.MyEgg
import com.dede.android_eggs.preferences.AppSettings

object MyEggLauncher {

    const val EXTRA_MY_EGG_ID = "extra_my_egg_id"

    private const val RETAIN_TASK_FLAGS =
        Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_RETAIN_IN_RECENTS

    fun launch(
        context: Context,
        egg: MyEgg,
        source: EggLaunchSource = EggLaunchSource.LIST,
    ) {
        val retainInRecents = AppSettings.retainInRecents.get(context)
        val intent = Intent(Intent.ACTION_VIEW)
            .setClass(context, PlatLogoActivity::class.java)
            .putExtra(EXTRA_MY_EGG_ID, egg.id)
        if (retainInRecents) {
            intent.addFlags(RETAIN_TASK_FLAGS)
        }
        context.startActivity(intent)
        EggStatsRepository.from(context).recordPlayAsync(egg.id, source)
    }
}
