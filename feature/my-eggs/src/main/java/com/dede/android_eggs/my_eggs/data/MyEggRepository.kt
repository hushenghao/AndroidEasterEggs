package com.dede.android_eggs.my_eggs.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.exifinterface.media.ExifInterface
import com.dede.android_eggs.composable.egg_stage.EggBackgroundMode
import com.dede.android_eggs.composable.egg_stage.EggImageCropMode
import com.dede.android_eggs.composable.egg_stage.EggRevealEffect
import com.dede.android_eggs.my_eggs.model.MyEgg
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

private const val DATA_STORE_NAME = "my_eggs"
private const val IMAGE_DIR_NAME = "my_eggs"
private const val MAX_IMAGE_EDGE = 1600
private const val WEBP_QUALITY = 90

private val Context.myEggsDataStore by preferencesDataStore(name = DATA_STORE_NAME)

/**
 * Stores user-created eggs in a dedicated Preferences DataStore and their images
 * under `files/my_eggs/`, so existing backup export/import covers both automatically.
 */
@Singleton
class MyEggRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val eggsKey = stringPreferencesKey("my_eggs")

    /** Null until the stored list has been read once, avoiding an empty-state flash. */
    val eggs: StateFlow<List<MyEgg>?> = context.myEggsDataStore.data
        .map { preferences -> decodeEggs(preferences[eggsKey]) }
        .stateIn(scope, SharingStarted.Eagerly, null)

    suspend fun getById(id: String): MyEgg? = withContext(Dispatchers.IO) {
        val loaded = eggs.value
        if (loaded != null) {
            return@withContext loaded.find { it.id == id }
        }
        val preferences = context.myEggsDataStore.data.first()
        decodeEggs(preferences[eggsKey]).find { it.id == id }
    }

    suspend fun create(
        name: String,
        message: String,
        pickedImageUri: Uri?,
        presetSource: String?,
        effect: EggRevealEffect,
        backgroundMode: EggBackgroundMode,
        backgroundColor: Int?,
        cropMode: EggImageCropMode,
    ): MyEgg = withContext(Dispatchers.IO) {
        val id = "custom_${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        var savedFile: File? = null
        val imageSource = if (pickedImageUri != null) {
            val fileName = "$id.webp"
            val target = imageFile(fileName)
            writeSampledWebp(pickedImageUri, target)
            savedFile = target
            fileName
        } else {
            presetSource ?: throw IllegalArgumentException("Either pickedImageUri or presetSource is required")
        }

        val egg = MyEgg(
            id = id,
            name = name.trim(),
            message = message.trim(),
            imageSource = imageSource,
            effect = effect,
            backgroundMode = backgroundMode,
            backgroundColor = backgroundColor,
            cropMode = cropMode,
            createdAt = now,
            updatedAt = now,
        )
        try {
            context.myEggsDataStore.edit { preferences ->
                val current = decodeEggs(preferences[eggsKey])
                preferences[eggsKey] = encodeEggs(current + egg)
            }
        } catch (exception: Exception) {
            savedFile?.delete()
            throw exception
        }
        egg
    }

    suspend fun update(
        id: String,
        name: String,
        message: String,
        pickedImageUri: Uri?,
        presetSource: String?,
        effect: EggRevealEffect,
        backgroundMode: EggBackgroundMode,
        backgroundColor: Int?,
        cropMode: EggImageCropMode,
    ): MyEgg? = withContext(Dispatchers.IO) {
        val existing = getById(id) ?: return@withContext null
        var newSavedFile: File? = null
        var oldFileToDelete: File? = null

        val imageSource = when {
            pickedImageUri != null -> {
                val fileName = "custom_${UUID.randomUUID()}.webp"
                val target = imageFile(fileName)
                writeSampledWebp(pickedImageUri, target)
                newSavedFile = target
                if (!existing.isPresetImage) {
                    oldFileToDelete = imageFile(existing.imageSource)
                }
                fileName
            }
            presetSource != null -> {
                if (!existing.isPresetImage && existing.imageSource != presetSource) {
                    oldFileToDelete = imageFile(existing.imageSource)
                }
                presetSource
            }
            else -> existing.imageSource
        }

        val updated = existing.copy(
            name = name.trim(),
            message = message.trim(),
            imageSource = imageSource,
            effect = effect,
            backgroundMode = backgroundMode,
            backgroundColor = backgroundColor,
            cropMode = cropMode,
            updatedAt = System.currentTimeMillis(),
        )
        try {
            context.myEggsDataStore.edit { preferences ->
                val current = decodeEggs(preferences[eggsKey])
                val next = current.map { item -> if (item.id == id) updated else item }
                preferences[eggsKey] = encodeEggs(next)
            }
        } catch (exception: Exception) {
            newSavedFile?.delete()
            throw exception
        }
        if (oldFileToDelete != null && oldFileToDelete != newSavedFile) {
            oldFileToDelete.delete()
        }
        updated
    }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        var deleted: MyEgg? = null
        context.myEggsDataStore.edit { preferences ->
            val current = decodeEggs(preferences[eggsKey])
            deleted = current.find { it.id == id }
            preferences[eggsKey] = encodeEggs(current.filterNot { it.id == id })
        }
        val removed = deleted
        if (removed != null && !removed.isPresetImage) {
            imageFile(removed.imageSource).delete()
        }
    }

    fun imageFile(fileName: String): File {
        val dir = File(context.filesDir, IMAGE_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return File(dir, fileName)
    }

    private fun writeSampledWebp(source: Uri, target: File) {
        val bitmap = decodeSampledImage(context.contentResolver, source, MAX_IMAGE_EDGE)
            ?: throw IOException("Unable to decode image from $source")
        try {
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            target.outputStream().use { out ->
                if (!bitmap.compress(format, WEBP_QUALITY, out)) {
                    throw IOException("Failed to compress image to $target")
                }
            }
        } finally {
            bitmap.recycle()
        }
    }
}

internal fun myEggImageFile(context: Context, egg: MyEgg): File {
    return File(File(context.filesDir, IMAGE_DIR_NAME), egg.imageSource)
}

internal fun decodeSampledImage(file: File, maxEdge: Int): Bitmap? {
    if (!file.exists()) {
        return null
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        return null
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxEdge)
    }
    return BitmapFactory.decodeFile(file.absolutePath, options)
}

internal fun decodeSampledImage(resolver: ContentResolver, source: Uri, maxEdge: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(source)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        return null
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxEdge)
    }
    val decoded = resolver.openInputStream(source)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    } ?: return null

    val orientation = resolver.openInputStream(source)?.use { stream ->
        ExifInterface(stream).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
        )
    } ?: ExifInterface.ORIENTATION_NORMAL

    return applyExifOrientation(decoded, orientation)
}

private fun calculateInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
    var sampleSize = 1
    val largest = max(width, height)
    while (largest / sampleSize > maxEdge) {
        sampleSize *= 2
    }
    return sampleSize
}

private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.setRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.setRotate(-90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        else -> return bitmap
    }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) {
        bitmap.recycle()
    }
    return rotated
}

private fun encodeEggs(eggs: List<MyEgg>): String {
    val array = JSONArray()
    for (egg in eggs) {
        val obj = JSONObject().apply {
            put("id", egg.id)
            put("name", egg.name)
            put("message", egg.message)
            put("imageSource", egg.imageSource)
            put("effect", egg.effect.name)
            put("backgroundMode", egg.backgroundMode.name)
            if (egg.backgroundColor != null) {
                put("backgroundColor", egg.backgroundColor)
            }
            put("cropMode", egg.cropMode.name)
            put("createdAt", egg.createdAt)
            put("updatedAt", egg.updatedAt)
        }
        array.put(obj)
    }
    return array.toString()
}

private fun decodeEggs(raw: String?): List<MyEgg> {
    if (raw.isNullOrBlank()) {
        return emptyList()
    }
    return try {
        val array = JSONArray(raw)
        val result = ArrayList<MyEgg>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            val name = obj.optString("name")
            val imageSource = obj.optString("imageSource")
            if (id.isBlank() || name.isBlank() || imageSource.isBlank()) {
                continue
            }
            val effect = enumValueOrDefault(obj.optString("effect"), EggRevealEffect.BOUNCE_ZOOM)
            val backgroundMode = enumValueOrDefault(
                obj.optString("backgroundMode"),
                EggBackgroundMode.WALLPAPER,
            )
            val backgroundColor = if (obj.has("backgroundColor") && !obj.isNull("backgroundColor")) {
                obj.optInt("backgroundColor")
            } else {
                null
            }
            val cropMode = enumValueOrDefault(obj.optString("cropMode"), EggImageCropMode.FIT)
            val createdAt = obj.optLong("createdAt", 0L)
            val updatedAt = obj.optLong("updatedAt", createdAt)
            result.add(
                MyEgg(
                    id = id,
                    name = name,
                    message = obj.optString("message", ""),
                    imageSource = imageSource,
                    effect = effect,
                    backgroundMode = backgroundMode,
                    backgroundColor = backgroundColor,
                    cropMode = cropMode,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                )
            )
        }
        result
    } catch (_: Exception) {
        emptyList()
    }
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, defaultValue: T): T {
    if (name.isBlank()) {
        return defaultValue
    }
    return try {
        enumValueOf<T>(name)
    } catch (_: IllegalArgumentException) {
        defaultValue
    }
}
