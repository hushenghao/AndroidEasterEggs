package com.dede.android_eggs.system_colors.overlay

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.content.res.loader.ResourcesLoader
import android.content.res.loader.ResourcesProvider
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.system.Os
import android.system.OsConstants
import android.util.Log
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import com.dede.android_eggs.system_colors.SystemColor
import java.io.File
import java.io.FileDescriptor
import java.io.FileOutputStream
import java.util.WeakHashMap

/**
 * Runtime `@color/system_*` overlay backed by [ResourcesLoader] on API 30+, so XML
 * vector drawables, adaptive icons, and `ContextCompat.getColor` follow the app's
 * active color source without per-drawable manual tinting.
 */
internal object SystemColorResourcesOverlay {

    private const val TAG = "SystemColorOverlay"

    private val lock = Any()
    private val attachedResources = WeakHashMap<Resources, Boolean>()

    @Volatile
    private var lifecycleRegistered = false

    private var loaderInstance: Any? = null

    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.R)
    fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    fun attach(context: Context) {
        if (!isSupported()) {
            return
        }
        attachResources(context.resources)
        val appResources = context.applicationContext?.resources
        if (appResources != null && appResources !== context.resources) {
            attachResources(appResources)
        }
    }

    fun registerActivityLifecycle(context: Context) {
        if (!isSupported()) {
            return
        }
        val app = context.applicationContext as? Application ?: return
        synchronized(lock) {
            if (lifecycleRegistered) {
                return
            }
            lifecycleRegistered = true
        }
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityPreCreated(activity: Activity, savedInstanceState: Bundle?) {
                attach(activity)
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                attach(activity)
            }

            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    fun applyPalette(context: Context, colors: Map<String, Int>) {
        if (!isSupported()) {
            return
        }
        attach(context)
        applyPaletteApi30(context, colors)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun getOrCreateLoader(): ResourcesLoader {
        synchronized(lock) {
            val existing = loaderInstance as? ResourcesLoader
            if (existing != null) {
                return existing
            }
            return ResourcesLoader().also { loaderInstance = it }
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun attachResources(resources: Resources) {
        val loader = getOrCreateLoader()
        synchronized(lock) {
            if (attachedResources.containsKey(resources)) {
                return
            }
            resources.addLoaders(loader)
            attachedResources[resources] = true
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun applyPaletteApi30(context: Context, colors: Map<String, Int>) {
        val loader = getOrCreateLoader()
        if (colors.isEmpty()) {
            loader.clearProviders()
            return
        }
        val entries = ArrayList<ColorResourceEntry>(SystemColor.entries.size)
        for (entry in SystemColor.entries) {
            val color = colors[entry.resName] ?: continue
            entries += ColorResourceEntry(entry.resId, entry.resName, color)
        }
        if (entries.isEmpty()) {
            loader.clearProviders()
            return
        }

        val tableBytes = ColorResourcesTableCreator.create(
            packageName = context.packageName,
            colorEntries = entries,
            sdkVersion = Build.VERSION.SDK_INT,
        )
        val provider = try {
            loadProviderFromBytes(context, tableBytes)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to load dynamic system color table", t)
            return
        }
        loader.clearProviders()
        loader.addProvider(provider)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun loadProviderFromBytes(context: Context, tableBytes: ByteArray): ResourcesProvider {
        var memFd: FileDescriptor? = null
        try {
            val fd = Os.memfd_create("system_colors_arsc", 0)
            memFd = fd
            FileOutputStream(fd).use { out ->
                out.write(tableBytes)
                out.flush()
            }
            Os.lseek(fd, 0, OsConstants.SEEK_SET)
            ParcelFileDescriptor.dup(fd).use { pfd ->
                return ResourcesProvider.loadFromTable(pfd, null)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "memfd_create failed, falling back to temp file", t)
        } finally {
            if (memFd != null) {
                try {
                    Os.close(memFd)
                } catch (_: Throwable) {
                }
            }
        }

        val tempFile = File.createTempFile("system_colors", ".arsc", context.cacheDir)
        try {
            FileOutputStream(tempFile).use { out ->
                out.write(tableBytes)
                out.flush()
            }
            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                return ResourcesProvider.loadFromTable(pfd, null)
            }
        } finally {
            tempFile.delete()
        }
    }
}
