package com.littlebridge.nudgey.update

import android.app.Activity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AppUpdateProviderTest {

    @Test
    fun `force requests immediate and soft requests flexible`() = runTest {
        val provider = FakeAppUpdateProvider()

        assertEquals(
            AppUpdateResult.Started,
            provider.start(activity = null, flow = AppUpdateFlow.IMMEDIATE),
        )
        assertEquals(
            AppUpdateResult.Started,
            provider.start(activity = null, flow = AppUpdateFlow.FLEXIBLE),
        )
        assertEquals(
            listOf(AppUpdateFlow.IMMEDIATE, AppUpdateFlow.FLEXIBLE),
            provider.flows,
        )
    }

    @Test
    fun `unavailable provider propagates the fallback signal`() = runTest {
        val provider = FakeAppUpdateProvider(result = AppUpdateResult.Unavailable)

        assertEquals(
            AppUpdateResult.Unavailable,
            provider.start(activity = null, flow = AppUpdateFlow.FLEXIBLE),
        )
    }
}

/** Test double: no Play Console or Play Store needed. */
class FakeAppUpdateProvider(
    private val result: AppUpdateResult = AppUpdateResult.Started,
) : AppUpdateProvider {
    val flows = mutableListOf<AppUpdateFlow>()

    override suspend fun start(activity: Activity?, flow: AppUpdateFlow): AppUpdateResult {
        flows += flow
        return result
    }
}
