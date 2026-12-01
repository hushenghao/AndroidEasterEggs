@file:JvmName("ContextExt")

package com.dede.basic

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat


/**
 * Global application [Context] initialized via Jetpack App Startup.
 *
 * Deprecated because static global context introduces tight coupling, implicit dependency on
 * startup initialization order, and makes unit tests and Compose previews harder to isolate.
 * Prefer injecting `@ApplicationContext` with Hilt or passing `Context` explicitly.
 */
@Deprecated(
    message = "Avoid static global Context; inject @ApplicationContext via Hilt or pass Context explicitly.",
    level = DeprecationLevel.WARNING,
)
val globalContext: Context
    @Suppress("DEPRECATION")
    get() = GlobalContext.globalContext

/**
 * Holds the process-wide [Context] populated by [GlobalContext.Initializer].
 *
 * Deprecated in favor of Hilt `@ApplicationContext` injection or explicit [Context] parameters.
 */
@Deprecated(
    message = "Avoid static global Context; inject @ApplicationContext via Hilt or pass Context explicitly.",
    level = DeprecationLevel.WARNING,
)
@SuppressLint("StaticFieldLeak")
object GlobalContext {

    internal lateinit var globalContext: Context
        private set

    class Initializer : androidx.startup.Initializer<Unit> {
        override fun create(context: Context) {
            globalContext = context
        }

        override fun dependencies(): List<Class<out androidx.startup.Initializer<*>>> = emptyList()
    }
}

fun Context.getActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) {
            return context
        }
        context = context.baseContext
    }
    return null
}

fun Context.toast(@StringRes resId: Int, duration: Int = Toast.LENGTH_SHORT): Toast {
    return Toast.makeText(this, resId, duration).apply(Toast::show)
}

fun Context.toast(text: CharSequence, duration: Int = Toast.LENGTH_SHORT): Toast {
    return Toast.makeText(this, text, duration).apply(Toast::show)
}

fun Context.createChooser(target: Intent, title: CharSequence? = null): Intent {
    return Intent.createChooser(target, title ?: getString(R.string.title_open_with))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

fun Context.copy(text: String) {
    val service = getSystemService<ClipboardManager>() ?: return
    @Suppress("UsePropertyAccessSyntax")
    service.setPrimaryClip(ClipData.newPlainText(null, text))
    toast(android.R.string.copy)
}


fun Context.createLocalesContext(locales: LocaleListCompat): Context {
    val config = Configuration(resources.configuration)
    ConfigurationCompat.setLocales(config, locales)
    return this.createConfigurationContext(config)
}

fun Context.getConfigurationLocales(): LocaleListCompat {
    val localeConfig = ContextCompat.getContextForLanguage(this).resources.configuration
    return ConfigurationCompat.getLocales(localeConfig)
}

fun Context.checkSelfPermissions(vararg permissions: String): Boolean {
    for (permission in permissions) {
        if (ActivityCompat.checkSelfPermission(
                this, permission
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
    }
    return true
}
