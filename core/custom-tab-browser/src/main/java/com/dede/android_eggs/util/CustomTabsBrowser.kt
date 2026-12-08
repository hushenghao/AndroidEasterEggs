package com.dede.android_eggs.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Browser
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import com.dede.android_eggs.preferences.AppSettings
import com.dede.android_eggs.system_colors.SystemColors
import com.dede.basic.bundleBuilder
import com.dede.basic.createChooser
import com.dede.basic.getConfigurationLocales

/**
 * CustomTabs Help
 *
 * @author hsh
 * @since 2021/11/19 2:14 下午
 */
object CustomTabsBrowser {

    @JvmStatic
    fun launchUrl(context: Context, url: String) {
        launchUrl(context, url.toUri())
    }

    @JvmStatic
    fun launchUrl(context: Context, uri: Uri) {
        val colorScheme = when (AppSettings.nightMode.get(context)) {
            AppSettings.NIGHT_MODE_DARK,
            AppSettings.NIGHT_MODE_AMOLED -> CustomTabsIntent.COLOR_SCHEME_DARK
            AppSettings.NIGHT_MODE_LIGHT -> CustomTabsIntent.COLOR_SCHEME_LIGHT
            else -> CustomTabsIntent.COLOR_SCHEME_SYSTEM
        }

        val params = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(SystemColors.getSurfaceContainerColor(context))
            .build()

        val builder = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .setColorScheme(colorScheme)
            .setShareState(CustomTabsIntent.SHARE_STATE_ON)
            .setDefaultColorSchemeParams(params)

        val customTabsIntent = builder.build()
        with(customTabsIntent.intent) {
            val applicationId = context.packageName
            putExtra(
                Intent.EXTRA_REFERRER,
                "android-app://%s".format(applicationId).toUri()
            )
            val headers = bundleBuilder {
                // https://developer.android.google.cn/guide/topics/resources/app-languages?hl=zh-cn#consider-header
                // https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Headers/Accept-Language
                putString("Accept-Language", context.getConfigurationLocales().toLanguageTags())
            }
            putExtra(Browser.EXTRA_HEADERS, headers)
            putExtra(Browser.EXTRA_APPLICATION_ID, applicationId)
        }
        try {
            customTabsIntent.launchUrl(context, uri)
        } catch (_: Exception) {
            launchUrlByBrowser(context, uri)
        }
    }

    @JvmStatic
    fun launchUrlByBrowser(context: Context, url: String) {
        launchUrlByBrowser(context, url.toUri())
    }

    @JvmStatic
    fun launchUrlByBrowser(context: Context, uri: Uri) {
        val target = Intent(Intent.ACTION_VIEW, uri)
        val intent = context.createChooser(target)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
        }
    }
}