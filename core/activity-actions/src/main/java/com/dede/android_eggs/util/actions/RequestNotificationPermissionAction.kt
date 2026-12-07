package com.dede.android_eggs.util.actions

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import com.dede.android_eggs.activity_actions.RequestPermissionActivity
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.util.ActivityActionDispatcher
import com.dede.basic.checkSelfPermissions

internal class RequestNotificationPermissionAction : ActivityActionDispatcher.ActivityAction {

    private val directRequestPages = arrayOf(
        com.android_cinnamon_bun.egg.landroid.MainActivity::class,// auto pilot
        com.android_baklava.egg.landroid.MainActivity::class,// auto pilot
        com.android_t.egg.neko.NekoLand::class,
        com.android_s.egg.neko.NekoLand::class,
        com.android_r.egg.neko.NekoLand::class,
        com.android_n.egg.neko.NekoLand::class,
    )

    private val noDisplayActivationPages = arrayOf(
        com.android_t.egg.ComponentActivationActivity::class,
        com.android_s.egg.ComponentActivationActivity::class,
        com.android_r.egg.neko.NekoActivationActivity::class,
        com.android_n.egg.neko.NekoActivationActivity::class,
    )

    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
    override fun isEnabled(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(activity: Activity) {
        val activityClass = activity.javaClass.kotlin
        val isDirectPage = directRequestPages.contains(activityClass)
        val isActivationPage = noDisplayActivationPages.contains(activityClass)
        if (!isDirectPage && !isActivationPage) {
            return
        }
        if (!AppSettings.isPrivacyPolicyAgreed(activity)) {
            return
        }
        val permissions = arrayOf(Manifest.permission.POST_NOTIFICATIONS)
        if (activity.checkSelfPermissions(*permissions)) {
            return
        }
        if (isActivationPage) {
            RequestPermissionActivity.launch(activity, permissions)
        } else {
            ActivityCompat.requestPermissions(activity, permissions, 0)
        }
    }
}