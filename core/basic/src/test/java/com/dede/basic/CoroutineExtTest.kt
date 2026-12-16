package com.dede.basic

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoroutineExtTest {

    @Test
    fun `launchCatchable executes block normally`() = runBlocking {
        val executed = CompletableDeferred<Boolean>()
        launchCatchable {
            executed.complete(true)
        }
        assertTrue(executed.await())
    }

    @Test
    fun `launchCatchable catches non-cancellation throwable without failing parent scope`() = runBlocking {
        var siblingCompleted = false
        launchCatchable(start = CoroutineStart.UNDISPATCHED) {
            throw IllegalStateException("expected failure")
        }
        launch {
            siblingCompleted = true
        }.join()
        assertTrue(siblingCompleted)
    }

    @Test
    fun `launchCatchable rethrows CancellationException`() = runBlocking {
        var caughtCancellation = false
        var reachedAfterDelay = false
        val started = CompletableDeferred<Unit>()
        val parentJob = Job()
        val child = launch(parentJob) {
            launchCatchable {
                try {
                    started.complete(Unit)
                    delay(10_000)
                    reachedAfterDelay = true
                } catch (e: CancellationException) {
                    caughtCancellation = true
                    throw e
                }
            }
        }
        started.await()
        parentJob.cancel()
        child.join()
        assertTrue(caughtCancellation)
        assertFalse(reachedAfterDelay)
        assertTrue(child.isCancelled)
    }
}
