package com.dede.android_eggs.cat_editor.gallery

import androidx.compose.ui.graphics.Color
import com.dede.android_eggs.cat_editor.Cat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NekoGalleryCatTest {

    @Test
    fun parseNekoCats_parsesValidEntriesAndIgnoresInvalidKeys() {
        val entries = mapOf(
            "food" to 1,
            "water" to 0.5f,
            "cat:123456" to "Milo",
            "cat:-987654" to "",
            "cat:not_a_number" to "Broken",
            "cat:42" to null,
        )

        val parsed = parseNekoCats(
            source = NekoCatSource.TIRAMISU,
            entries = entries,
            defaultNameProvider = { seed -> "Cat #$seed" },
        ).sortedBy { it.seed }

        assertEquals(3, parsed.size)
        assertEquals(-987654L, parsed[0].seed)
        assertEquals("Cat #-987654", parsed[0].name)
        assertEquals(42L, parsed[1].seed)
        assertEquals("Cat #42", parsed[1].name)
        assertEquals(123456L, parsed[2].seed)
        assertEquals("Milo", parsed[2].name)
        assertTrue(parsed.all { it.source == CatGallerySource.Egg(NekoCatSource.TIRAMISU) })
    }

    @Test
    fun filterNekoCats_supportsNameSeedHashFavoriteAndEggSourceFiltering() {
        val eggCats = listOf(
            NekoCatSource.NOUGAT to ("cat:1001" to "Whiskers"),
            NekoCatSource.R to ("cat:2002" to "Snowball"),
            NekoCatSource.TIRAMISU to ("cat:1003" to "Shadow"),
        ).flatMap { (source, pair) ->
            parseNekoCats(source, mapOf(pair.first to pair.second)) { "Cat #$it" }
        }
        val favoriteCat = favoriteToGalleryCat(
            cat = Cat(id = 7L, seed = 3003L, colors = List(27) { Color.White }),
            defaultNameProvider = { "Cat #$it" },
        )
        val cats = eggCats + favoriteCat

        assertEquals(4, filterNekoCats(cats, "", null).size)

        val byName = filterNekoCats(cats, "whis", null)
        assertEquals(listOf(1001L), byName.map { it.seed })

        val bySeed = filterNekoCats(cats, "200", null)
        assertEquals(listOf(2002L), bySeed.map { it.seed })

        val byHashSeed = filterNekoCats(cats, "#1003", null)
        assertEquals(listOf(1003L), byHashSeed.map { it.seed })

        val byEggSource = filterNekoCats(cats, "", CatGallerySource.Egg(NekoCatSource.NOUGAT))
        assertEquals(listOf(1001L), byEggSource.map { it.seed })

        val byFavorite = filterNekoCats(cats, "", CatGallerySource.Favorite)
        assertEquals(listOf(7L), byFavorite.map { it.favoriteId })

        val combined = filterNekoCats(cats, "100", CatGallerySource.Egg(NekoCatSource.TIRAMISU))
        assertEquals(listOf(1003L), combined.map { it.seed })
    }

    @Test
    fun sortNekoCats_placesFavoritesFirstByIdDescThenEggCats() {
        val nougat = parseNekoCats(NekoCatSource.NOUGAT, mapOf("cat:1" to "N1")) { "Cat #$it" }
        val tiramisu = parseNekoCats(NekoCatSource.TIRAMISU, mapOf("cat:1" to "T1")) { "Cat #$it" }
        val favOld = favoriteToGalleryCat(Cat(id = 2L, seed = 10L, colors = List(27) { Color.Black })) { "Cat #$it" }
        val favNew = favoriteToGalleryCat(Cat(id = 9L, seed = 20L, colors = List(27) { Color.Black })) { "Cat #$it" }

        val sorted = sortNekoCats(nougat + favOld + tiramisu + favNew)

        assertEquals(4, sorted.size)
        assertEquals(9L, sorted[0].favoriteId)
        assertEquals(2L, sorted[1].favoriteId)
        assertEquals(CatGallerySource.Egg(NekoCatSource.TIRAMISU), sorted[2].source)
        assertEquals(CatGallerySource.Egg(NekoCatSource.NOUGAT), sorted[3].source)
    }
}
