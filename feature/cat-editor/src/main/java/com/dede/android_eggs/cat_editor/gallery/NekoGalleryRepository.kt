package com.dede.android_eggs.cat_editor.gallery

import android.content.Context
import android.content.SharedPreferences
import com.dede.android_eggs.cat_editor.CatRepository
import com.dede.android_eggs.cat_editor.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

/**
 * Aggregates read-only Neko Easter egg cats and user-favorited cats from [CatRepository].
 */
@Singleton
internal class NekoGalleryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val catRepository: CatRepository,
) {

    fun observeCats(): Flow<List<NekoGalleryCat>> {
        return combine(
            observeEggCats(),
            catRepository.observeAllCats(),
        ) { eggCats, favoriteCats ->
            val favorites = favoriteCats.map { cat ->
                favoriteToGalleryCat(cat, ::defaultCatName)
            }
            sortNekoCats(favorites + eggCats)
        }.flowOn(Dispatchers.Default)
    }

    suspend fun deleteFavorite(favoriteId: Long) {
        catRepository.forgetById(favoriteId)
    }

    private fun defaultCatName(seed: Long): String {
        return context.getString(R.string.default_cat_name, seed % 1000)
    }

    private fun observeEggCats(): Flow<List<NekoGalleryCat>> = callbackFlow {
        val prefsList = NekoCatSource.entries.map { source ->
            source to context.getSharedPreferences(source.prefFileName, Context.MODE_PRIVATE)
        }
        var snapshotJob: Job? = null

        fun emitSnapshot() {
            snapshotJob?.cancel()
            snapshotJob = launch(Dispatchers.IO) {
                val cats = prefsList.flatMap { (source, prefs) ->
                    parseNekoCats(source, prefs.all, ::defaultCatName)
                }
                trySend(cats)
            }
        }

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            emitSnapshot()
        }
        prefsList.forEach { (_, prefs) ->
            prefs.registerOnSharedPreferenceChangeListener(listener)
        }
        emitSnapshot()

        awaitClose {
            snapshotJob?.cancel()
            prefsList.forEach { (_, prefs) ->
                prefs.unregisterOnSharedPreferenceChangeListener(listener)
            }
        }
    }.flowOn(Dispatchers.IO)
}
