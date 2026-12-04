package com.dede.android_eggs.cat_editor.gallery

import androidx.compose.ui.graphics.Color
import com.dede.android_eggs.cat_editor.Cat
import com.dede.android_eggs.cat_editor.model.CatPartColors

internal const val CAT_KEY_PREFIX = "cat:"

internal sealed interface CatGallerySource {
    data object Favorite : CatGallerySource
    data class Egg(val source: NekoCatSource) : CatGallerySource
}

/**
 * Unified representation of a cat from either local editor favorites or a Neko Easter egg.
 */
internal data class NekoGalleryCat(
    val source: CatGallerySource,
    val seed: Long,
    val name: String,
    val cat: Cat,
    val bodyHue: Float,
    val favoriteId: Long? = null,
) {
    val isFavorite: Boolean
        get() = source is CatGallerySource.Favorite

    val itemKey: String
        get() = when (val s = source) {
            is CatGallerySource.Favorite -> "FAVORITE:${favoriteId ?: seed}"
            is CatGallerySource.Egg -> "${s.source.name}:$seed"
        }
}

/**
 * Computes the HSV hue in `[0f, 360f)` without relying on `android.graphics.Color`.
 */
internal fun rgbToHue(color: Color): Float {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    if (delta == 0f) {
        return 0f
    }
    val hue = when (max) {
        r -> ((g - b) / delta) % 6f
        g -> ((b - r) / delta) + 2f
        else -> ((r - g) / delta) + 4f
    } * 60f
    return if (hue < 0f) hue + 360f else hue
}

/**
 * Converts a persisted favorite [Cat] (preserving any custom colors) into a [NekoGalleryCat].
 */
internal fun favoriteToGalleryCat(
    cat: Cat,
    defaultNameProvider: (Long) -> String,
): NekoGalleryCat {
    val bodyColor = cat.colors.getOrElse(CatPartColors.INDEX_OF_BODY) { Color.Transparent }
    return NekoGalleryCat(
        source = CatGallerySource.Favorite,
        seed = cat.seed,
        name = defaultNameProvider(cat.seed),
        cat = cat,
        bodyHue = rgbToHue(bodyColor),
        favoriteId = cat.id,
    )
}

/**
 * Parses `cat:<seed>` entries from a Neko `SharedPreferences` snapshot.
 */
internal fun parseNekoCats(
    source: NekoCatSource,
    entries: Map<String, *>,
    defaultNameProvider: (Long) -> String,
): List<NekoGalleryCat> {
    val result = ArrayList<NekoGalleryCat>()
    for ((key, value) in entries) {
        if (!key.startsWith(CAT_KEY_PREFIX)) {
            continue
        }
        val seed = key.substring(CAT_KEY_PREFIX.length).toLongOrNull() ?: continue
        val name = (value as? String)?.takeIf { it.isNotBlank() } ?: defaultNameProvider(seed)
        val cat = Cat.createCat(seed = seed, colors = null)
        val bodyHue = rgbToHue(cat.colors[CatPartColors.INDEX_OF_BODY])
        result.add(
            NekoGalleryCat(
                source = CatGallerySource.Egg(source),
                seed = seed,
                name = name,
                cat = cat,
                bodyHue = bodyHue,
            )
        )
    }
    return result
}

internal fun sortNekoCats(cats: List<NekoGalleryCat>): List<NekoGalleryCat> {
    return cats.sortedWith(
        compareBy<NekoGalleryCat>(
            { if (it.isFavorite) 0 else 1 },
            { if (it.isFavorite) -(it.favoriteId ?: 0L) else 0L },
            { if (it.isFavorite) 0f else it.bodyHue },
            { (it.source as? CatGallerySource.Egg)?.source?.sortOrder ?: -1 },
            { it.seed },
        )
    )
}

internal fun filterNekoCats(
    cats: List<NekoGalleryCat>,
    query: String,
    selectedSource: CatGallerySource?,
): List<NekoGalleryCat> {
    val sourceFiltered = if (selectedSource != null) {
        cats.filter { it.source == selectedSource }
    } else {
        cats
    }
    val trimmed = query.trim()
    if (trimmed.isEmpty()) {
        return sourceFiltered
    }
    val seedQuery = if (trimmed.startsWith("#")) {
        trimmed.substring(1).trim()
    } else {
        ""
    }
    return sourceFiltered.filter { item ->
        if (item.name.contains(trimmed, ignoreCase = true)) {
            return@filter true
        }
        val seedText = item.seed.toString()
        if (seedText.contains(trimmed)) {
            return@filter true
        }
        seedQuery.isNotEmpty() && seedText.contains(seedQuery)
    }
}
