package com.dede.android_eggs.navigation

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultStoreTest {

    @Test
    fun store_setGetOverwriteAndRemove() {
        val store = ResultStore()

        assertNull(store.getResultState<String>("key"))

        store.setResult("key", "first")
        assertEquals("first", store.getResultState<String>("key"))

        store.setResult("key", "second")
        assertEquals("second", store.getResultState<String>("key"))

        store.removeResult("key")
        assertNull(store.getResultState<String>("key"))
    }

    @Test
    fun resultEffect_completesSuspendingCallbackAfterRemovingResult() = runComposeTest {
        val store = ResultStore()
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val completed = mutableListOf<String>()

        setContent {
            ResultEffect<String>("result_key", resultStore = store) { value ->
                started.complete(Unit)
                gate.await()
                completed.add(value)
            }
        }

        store.setResult("result_key", "cat-1")
        advanceFrames(3)

        withTimeout(2_000) {
            started.await()
        }
        assertNull("Result should be removed immediately before callback suspends", store.getResultState<String>("result_key"))

        // Trigger multiple recomposition frames while onResult is suspended.
        advanceFrames(5)
        assertTrue("Callback should still be suspended before gate completes", completed.isEmpty())

        gate.complete(Unit)
        advanceFrames(3)

        assertEquals(listOf("cat-1"), completed)
    }

    @Test
    fun resultEffect_consumesResultOnlyOnceAcrossRecompositions() = runComposeTest {
        val store = ResultStore()
        val delivered = mutableListOf<String>()
        var triggerRecomposition by mutableStateOf(0)

        setContent {
            @Suppress("UNUSED_EXPRESSION")
            triggerRecomposition
            ResultEffect<String>("result_key", resultStore = store) { value ->
                delivered.add(value)
            }
        }

        store.setResult("result_key", "once")
        advanceFrames(3)

        repeat(3) {
            triggerRecomposition++
            advanceFrames(2)
        }

        assertEquals(listOf("once"), delivered)
        assertNull(store.getResultState<String>("result_key"))
    }

    @Test
    fun resultEffect_deliversRepeatedIdenticalResults() = runComposeTest {
        val store = ResultStore()
        val delivered = mutableListOf<String>()

        setContent {
            ResultEffect<String>("result_key", resultStore = store) { value ->
                delivered.add(value)
            }
        }

        store.setResult("result_key", "same")
        advanceFrames(3)

        store.setResult("result_key", "same")
        advanceFrames(3)

        assertEquals(listOf("same", "same"), delivered)
    }

    @Test
    fun resultEffect_usesLatestOnResultLambda() = runComposeTest {
        val store = ResultStore()
        val delivered = mutableListOf<String>()
        var prefix by mutableStateOf("v1")

        setContent {
            val currentPrefix = prefix
            ResultEffect<String>("result_key", resultStore = store) { value ->
                delivered.add("$currentPrefix:$value")
            }
        }

        prefix = "v2"
        advanceFrames(2)

        store.setResult("result_key", "cat")
        advanceFrames(3)

        assertEquals(listOf("v2:cat"), delivered)
    }

    private fun runComposeTest(block: suspend ComposeTestScope.() -> Unit) = runBlocking {
        val clock = BroadcastFrameClock()
        val effectContext = coroutineContext + clock
        val recomposer = Recomposer(effectContext)
        val recomposerJob = launch(effectContext, start = CoroutineStart.UNDISPATCHED) {
            recomposer.runRecomposeAndApplyChanges()
        }
        val composition = Composition(NoOpApplier(), recomposer)
        val scope = ComposeTestScope(clock, composition)
        try {
            scope.block()
        } finally {
            composition.dispose()
            recomposer.cancel()
            recomposerJob.join()
        }
    }

    private class ComposeTestScope(
        private val clock: BroadcastFrameClock,
        private val composition: Composition,
    ) {
        private var frameTimeNanos = 0L

        suspend fun setContent(content: @Composable () -> Unit) {
            composition.setContent(content)
            advanceFrames(2)
        }

        suspend fun advanceFrames(count: Int = 1) {
            repeat(count) {
                Snapshot.sendApplyNotifications()
                frameTimeNanos += 16_000_000L
                clock.sendFrame(frameTimeNanos)
                yield()
            }
        }
    }

    private class NoOpApplier : AbstractApplier<Unit>(Unit) {
        override fun insertTopDown(index: Int, instance: Unit) = Unit
        override fun insertBottomUp(index: Int, instance: Unit) = Unit
        override fun remove(index: Int, count: Int) = Unit
        override fun move(from: Int, to: Int, count: Int) = Unit
        override fun onClear() = Unit
    }
}
