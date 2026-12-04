package com.dede.android_eggs.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import com.dede.android_eggs.local_provider.noLocalProvidedFor

val LocalResultStore = compositionLocalOf<ResultStore> {
    noLocalProvidedFor("LocalResultStore")
}

@Composable
fun rememberResultStore(): ResultStore {
    return rememberSaveable(saver = resultStoreSaver()) {
        ResultStore()
    }
}

/**
 * Saveable key-value store for returning lightweight results across Navigation 3 destinations.
 * Values must be compatible with `rememberSaveable` / `Bundle`.
 */
@Stable
class ResultStore {

    internal val resultStateMap: MutableMap<String, MutableState<Any?>> = mutableMapOf()

    @Suppress("UNCHECKED_CAST")
    fun <T> getResultState(resultKey: String): T? {
        return resultStateMap[resultKey]?.value as? T
    }

    fun <T> setResult(resultKey: String, result: T) {
        val state = resultStateMap.getOrPut(resultKey) { mutableStateOf(null) }
        state.value = result
    }

    fun removeResult(resultKey: String) {
        resultStateMap.remove(resultKey)
    }
}

private fun resultStoreSaver(): Saver<ResultStore, Any> = mapSaver(
    save = { store ->
        store.resultStateMap.mapValues { (_, state) -> state.value }
    },
    restore = { savedMap ->
        ResultStore().apply {
            savedMap.forEach { (key, value) ->
                resultStateMap[key] = mutableStateOf(value)
            }
        }
    },
)

/**
 * Consumes a one-shot result stored under [resultKey] in [resultStore] and clears it.
 */
@Composable
inline fun <reified T> ResultEffect(
    resultKey: String,
    resultStore: ResultStore = LocalResultStore.current,
    crossinline onResult: suspend (T) -> Unit,
) {
    val result = resultStore.getResultState<T>(resultKey)
    LaunchedEffect(result) {
        if (result != null) {
            resultStore.removeResult(resultKey)
            onResult(result)
        }
    }
}
