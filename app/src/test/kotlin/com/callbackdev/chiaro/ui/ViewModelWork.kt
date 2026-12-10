package com.callbackdev.chiaro.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Ends the work of each of [viewModels] and waits for it, for a test that runs them on real
 * threads (real stores, a real database) under a `Dispatchers.Main` of its own: called first
 * thing in `@After`, while that Main is still in place and before the database is closed.
 *
 * A view model's work outlives the test's last check: a store writes on its own thread, the
 * flow the view model shares reads it again there and comes back to Main to emit. Main reset
 * at that moment fails the test, «Dispatchers.Main is used concurrently with setting it»,
 * however right everything it checked was, and the test after it too (`PlacesViewModelTest` on
 * CI, 12 nov and 5 dic 2026: red once, green on the same commit). Cancelled and waited for,
 * nothing is left to come back.
 *
 * The minute is not a measure: work that does not end is a hang, and a test that fails on the
 * reset says so sooner than a job that never finishes.
 */
internal fun endWork(viewModels: Iterable<ViewModel>) {
    runBlocking {
        withTimeoutOrNull(60_000) {
            viewModels.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() }
        }
    }
}
