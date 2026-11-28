package com.littlebridge.nudgey

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class AppGateRepositoryTest {

    private val repository: AppGateRepository
        get() = GlobalContext.get().get()

    @After
    fun tearDown() = runBlocking {
        repository.delete(PACKAGE)
    }

    @Test
    fun ruleUsageAndEventsRoundTrip() = runBlocking {
        val repository = repository
        repository.upsert(
            AppLimitRule(
                id = PACKAGE,
                packageName = PACKAGE,
                appLabel = "Test app",
                mode = AppLimitMode.PREVENT,
                dailyLimitMinutes = 25,
                openPauseSeconds = 5,
                createdAtEpochMillis = 1L,
            ),
        )
        val loaded = repository.rule(PACKAGE)!!
        assertEquals(AppLimitMode.PREVENT, loaded.mode)
        assertEquals(25, loaded.dailyLimitMinutes)
        assertEquals(5, loaded.openPauseSeconds)

        repository.setEnabled(PACKAGE, false)
        assertEquals(false, repository.rule(PACKAGE)!!.enabled)
        repository.setSnooze(PACKAGE, 9_999L)
        assertEquals(9_999L, repository.rule(PACKAGE)!!.snoozeUntilEpochMillis)

        repository.saveUsage(20_000L, PACKAGE, 17)
        assertEquals(17, repository.usageFor(20_000L)[PACKAGE])

        repository.recordEvent(
            AppGateEvent(
                packageName = PACKAGE,
                type = AppGateEventType.LIMIT_NUDGE_SHOWN,
                timestampEpochMillis = 123L,
                epochDay = 20_000L,
            ),
        )
        assertTrue(repository.events().any { it.type == AppGateEventType.LIMIT_NUDGE_SHOWN })
    }

    private companion object {
        const val PACKAGE = "com.littlebridge.nudgey.testtarget"
    }
}
