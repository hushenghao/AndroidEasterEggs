package com.dede.android_eggs.appfunctions

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionAppUnknownException
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.core.graphics.drawable.toBitmap
import com.dede.android_eggs.cat_editor.util.Utilities
import com.dede.android_eggs.data.EasterEggRepository
import com.dede.android_eggs.views.main.EasterEggsActivity
import com.dede.android_eggs.views.main.compose.filterEasterEggs
import com.dede.android_eggs.views.main.util.IntentHandler
import com.dede.basic.provider.EasterEgg
import com.dede.basic.requireDrawable
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/** An Android platform Easter egg available in this app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class EasterEggInfo(
    /** The stable identifier of this egg, for example "android_13" or "android_t_beta". */
    val id: String,
    /**
     * Every public Android API level covered by this egg, for example [11, 12, 13].
     * This list can be shorter than versionNames when several names share one API level.
     */
    val apiLevels: IntArray,
    /**
     * Every Android version name covered by this egg, for example ["3.0", "3.1", "3.2"].
     * Not index-aligned with apiLevels.
     */
    val versionNames: List<String>,
    /** The dessert codename nickname (e.g., "Upside Down Cake", "Vanilla Ice Cream"). */
    val nickname: String,
    /** Whether this is the most recent/latest available egg. */
    val isLatest: Boolean,
)

/** A Neko cat seed that can be restored in the Cat Editor. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class GeneratedCat(
    /** The numeric seed used to generate this cat. Pass it to recreate the same cat. */
    val seed: Long,
    /** The seed as a string, for sharing or pasting into the Cat Editor. */
    val seedString: String,
    /** A PendingIntent that opens the Cat Editor with this cat pre-filled. Preferred over the deep link Uri. */
    val editorIntent: PendingIntent,
    /** The deep link that opens the Cat Editor with this cat pre-filled. Fallback for when firing PendingIntents is unavailable. */
    val editorUri: Uri,
)

/** The result of preparing an Easter egg launch. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class EasterEggLaunch(
    /** The exact egg the launch intent opens. */
    val egg: EasterEggInfo,
    /** A PendingIntent that opens the egg's activity. Preferred over the deep link Uri. */
    val launchIntent: PendingIntent,
    /** The deep link that opens the egg's activity. Fallback for when firing PendingIntents is unavailable. */
    val launchUri: Uri,
)

/** The result of preparing a Rocket Launcher launch. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class RocketLauncherLaunch(
    /** A PendingIntent that opens the Rocket Launcher. Preferred over the deep link Uri. */
    val launchIntent: PendingIntent,
    /** The deep link that opens the Rocket Launcher. Fallback for when firing PendingIntents is unavailable. */
    val launchUri: Uri,
)

/** The Easter egg logo image. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class EggIcon(
    /** The image MIME type, always "image/png". */
    val mimeType: String,
    /** The logo rendered at 192x192 pixels as PNG bytes. */
    val png: ByteArray,
)

@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AndroidEntryPoint
@AppFunctionServiceEntryPoint(
    serviceName = "EasterEggAppFunctionService",
    appFunctionXmlFileName = "easter_egg_app_function_service",
)
abstract class BaseEasterEggAppFunctionService : AppFunctionService() {

    @Inject
    internal lateinit var repository: EasterEggRepository

    /**
     * Lists all available Android platform Easter eggs with a stable id, their public API
     * levels, version names, and nicknames.
     *
     * @return A list of EasterEggInfo describing each available egg.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    internal suspend fun listEasterEggs(): List<EasterEggInfo> = withContext(Dispatchers.IO) {
        runAppFunction {
            val latestApiLevel = latestPlainApiLevel()
            repository.pureEasterEggs.mapNotNull { it.toEasterEggInfoOrNull(latestApiLevel) }
        }
    }

    /**
     * Searches Easter eggs by name, nickname, API level, or Android version.
     *
     * @param query Search text matching an egg's name, nickname, API level (e.g., "14"),
     * or Android version (e.g., "4.4"). A blank query returns an empty list.
     * @return A list of EasterEggInfo matching the query, or an empty list if no matches.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    internal suspend fun searchEasterEggs(query: String): List<EasterEggInfo> =
        withContext(Dispatchers.IO) {
            runAppFunction {
                val latestApiLevel = latestPlainApiLevel()
                filterEasterEggs(applicationContext, repository.pureEasterEggs, query)
                    .mapNotNull { it.toEasterEggInfoOrNull(latestApiLevel) }
            }
        }

    /**
     * Generates a Neko cat seed that can be recreated or shared in the Cat Editor.
     *
     * @param seed An optional seed to recreate a specific cat. If null, a random seed is generated.
     * @return A GeneratedCat with the seed and the deep link opening it in the Cat Editor.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    internal suspend fun generateRandomCat(seed: Long? = null): GeneratedCat =
        withContext(Dispatchers.IO) {
            runAppFunction {
                val finalSeed = seed ?: Utilities.randomSeed()
                val editorUri = IntentHandler.createCatEditorUri(finalSeed)
                GeneratedCat(
                    seed = finalSeed,
                    seedString = finalSeed.toString(),
                    editorIntent = createDeepLinkPendingIntent(editorUri, requestCode = 0),
                    editorUri = editorUri,
                )
            }
        }

    /**
     * Prepares the launch of the Rocket Launcher, the Android 4.0 (Ice Cream Sandwich)
     * Launcher easter egg.
     *
     * @return A RocketLauncherLaunch with the PendingIntent and deep link opening it.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    internal suspend fun launchRocketLauncher(): RocketLauncherLaunch =
        withContext(Dispatchers.IO) {
            runAppFunction {
                val launchUri = IntentHandler.createRocketLauncherUri()
                RocketLauncherLaunch(
                    launchIntent = createDeepLinkPendingIntent(
                        launchUri,
                        requestCode = ROCKET_LAUNCHER_REQUEST_CODE,
                    ),
                    launchUri = launchUri,
                )
            }
        }

    /**
     * Prepares the launch of a specific Easter egg by API level or stable id.
     * Provide at least one of apiLevel or eggId.
     *
     * @param apiLevel The Android API level of the egg to launch (e.g., 34 for Android 14).
     * Required unless eggId is provided; 0 means not set and negative values are invalid.
     * @param eggId The stable id from EasterEggInfo. Required unless apiLevel is provided.
     * Takes precedence over apiLevel and selects a specific preview or beta egg when several
     * eggs share an API level.
     * @return An EasterEggLaunch with the exact egg info and the launch token opening the egg.
     * @throws AppFunctionInvalidArgumentException if both parameters are missing or apiLevel is
     * negative.
     * @throws AppFunctionElementNotFoundException if no egg matches apiLevel or eggId.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    internal suspend fun launchEasterEgg(
        apiLevel: Int = 0,
        eggId: String? = null,
    ): EasterEggLaunch =
        withContext(Dispatchers.IO) {
            runAppFunction {
                val egg = resolveEgg(apiLevel, eggId)
                // App functions execute without a visible activity, a startActivity from here is
                // blocked by the background activity launch restriction. Return a PendingIntent
                // plus the equivalent deep link Uri instead: the app opens in the foreground and
                // launches the egg itself, see IntentHandler.UriHandler.
                val launchUri = if (!eggId.isNullOrBlank()) {
                    IntentHandler.createEggUriById(egg.id)
                } else {
                    IntentHandler.createEggUri(apiLevel)
                }
                EasterEggLaunch(
                    egg = egg.requireEasterEggInfo(latestPlainApiLevel()),
                    launchIntent = createDeepLinkPendingIntent(
                        launchUri,
                        requestCode = apiLevel,
                    ),
                    launchUri = launchUri,
                )
            }
        }

    /**
     * Gets the Easter egg logo image for a specific Easter egg by API level or stable id.
     * Provide at least one of apiLevel or eggId.
     *
     * @param apiLevel The Android API level of the egg (e.g., 34 for Android 14).
     * Required unless eggId is provided; 0 means not set and negative values are invalid.
     * @param eggId The stable id from EasterEggInfo. Required unless apiLevel is provided.
     * Takes precedence over apiLevel and selects a specific preview or beta egg when several
     * eggs share an API level.
     * @return The egg logo rendered at 192x192 pixels as a PNG EggIcon.
     * @throws AppFunctionInvalidArgumentException if both parameters are missing or apiLevel is
     * negative.
     * @throws AppFunctionElementNotFoundException if no egg matches apiLevel or eggId.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    internal suspend fun getEasterEggIcon(
        apiLevel: Int = 0,
        eggId: String? = null,
    ): EggIcon =
        withContext(Dispatchers.IO) {
            runAppFunction {
                val egg = resolveEgg(apiLevel, eggId)
                EggIcon(
                    mimeType = "image/png",
                    png = renderEggIcon(egg),
                )
            }
        }

    private fun resolveEgg(apiLevel: Int, eggId: String?): EasterEgg {
        if (apiLevel < 0) {
            throw AppFunctionInvalidArgumentException("apiLevel must not be negative.")
        }
        if (!eggId.isNullOrBlank()) {
            val egg = repository.pureEasterEggs.find { it.id == eggId }
                ?: throw AppFunctionElementNotFoundException("No Easter egg for id $eggId")
            if (egg.versions.none { it.apiLevel != null }) {
                throw AppFunctionElementNotFoundException(
                    "Easter egg $eggId has no public API level",
                )
            }
            return egg
        }
        if (apiLevel > 0) {
            return repository.findEggByPublicApiLevel(apiLevel)
                ?: throw AppFunctionElementNotFoundException(
                    "No Easter egg for API level $apiLevel",
                )
        }
        throw AppFunctionInvalidArgumentException("Provide apiLevel or eggId.")
    }

    private fun renderEggIcon(egg: EasterEgg): ByteArray {
        return try {
            requireDrawable(egg.iconRes).toBitmap(ICON_SIZE_PX, ICON_SIZE_PX).toPngBytes()
        } catch (e: Exception) {
            throw AppFunctionAppUnknownException(
                "Unable to render the logo for Easter egg ${egg.id}: " +
                    (e.message ?: e.javaClass.simpleName),
            )
        }
    }

    private inline fun <T> runAppFunction(block: () -> T): T {
        return try {
            block()
        } catch (e: AppFunctionException) {
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AppFunctionAppUnknownException(e.message ?: e.javaClass.simpleName)
        }
    }

    private fun createDeepLinkPendingIntent(uri: Uri, requestCode: Int): PendingIntent {
        val intent = Intent(applicationContext, EasterEggsActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .setData(uri)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val options = ActivityOptions.makeBasic()
            .setPendingIntentCreatorBackgroundActivityStartMode(
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS,
            )
        return PendingIntent.getActivity(
            applicationContext,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            options.toBundle(),
        )
    }

    private fun EasterEgg.requireEasterEggInfo(latestApiLevel: Int): EasterEggInfo {
        return toEasterEggInfoOrNull(latestApiLevel)
            ?: throw AppFunctionElementNotFoundException("Easter egg $id has no public API level")
    }

    private fun EasterEgg.toEasterEggInfoOrNull(latestApiLevel: Int): EasterEggInfo? {
        // NEXT has no public api level yet, so it is not listed via an API level.
        val apiLevels = versions.mapNotNull { it.apiLevel }.distinct().toIntArray()
        if (apiLevels.isEmpty()) {
            return null
        }
        val versionNames = versions.map { it.versionName }.distinct()
        return EasterEggInfo(
            id = this.id,
            apiLevels = apiLevels,
            versionNames = versionNames,
            nickname = getString(nicknameRes),
            isLatest = apiLevels.last() == latestApiLevel,
        )
    }

    private fun latestPlainApiLevel(): Int =
        repository.pureEasterEggs
            .flatMap { it.versions }
            .mapNotNull { it.apiLevel }
            .maxOrNull() ?: 0
}

private const val ICON_SIZE_PX = 192
private const val ROCKET_LAUNCHER_REQUEST_CODE = -1

// Do not recycle the bitmap: Drawable.toBitmap may return a BitmapDrawable's shared bitmap.
private fun Bitmap.toPngBytes(): ByteArray {
    return ByteArrayOutputStream().use { output ->
        check(compress(Bitmap.CompressFormat.PNG, 100, output)) {
            "Failed to encode the icon as PNG"
        }
        output.toByteArray()
    }
}
