package com.dede.android_eggs.crash

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Scaffold
import com.dede.android_eggs.views.theme.EasterEggsTheme

/**
 * App crash report
 */
class CrashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val title = intent.getStringExtra(Utilities.EXTRA_CRASH_TITLE)
        val details = intent.getStringExtra(Utilities.EXTRA_CRASH_DETAILS)
        if (title == null || details == null) {
            finish()
            return
        }

        Utilities.tryPostCrashNotification(this, title, details)

        setContent {
            EasterEggsTheme {
                Scaffold {
                    CrashScreen(it, title, details)
                }
            }
        }
    }
}
