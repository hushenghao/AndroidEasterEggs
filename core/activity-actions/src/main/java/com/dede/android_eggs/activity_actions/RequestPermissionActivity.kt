package com.dede.android_eggs.activity_actions

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityOptionsCompat
import com.dede.basic.checkSelfPermissions

internal class RequestPermissionActivity : ComponentActivity() {

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val permissions = intent.getStringArrayExtra(EXTRA_PERMISSIONS)
        if (permissions.isNullOrEmpty() || checkSelfPermissions(*permissions)) {
            finish()
            return
        }

        if (savedInstanceState == null) {
            requestPermissionsLauncher.launch(permissions)
        }
    }

    companion object {

        private const val EXTRA_PERMISSIONS = "extra_permissions"

        fun launch(context: Context, permissions: Array<String>) {
            val intent = Intent(context, RequestPermissionActivity::class.java)
                .putExtra(EXTRA_PERMISSIONS, permissions)
            if (context !is Activity) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val options = ActivityOptionsCompat.makeCustomAnimation(context, 0, 0)
            context.startActivity(intent, options.toBundle())
        }
    }
}
