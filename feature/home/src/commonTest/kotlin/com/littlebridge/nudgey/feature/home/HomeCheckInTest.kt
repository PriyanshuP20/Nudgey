package com.littlebridge.nudgey.feature.home

import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.DailyMoodRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeCheckInTest {

    @Test
    fun `low mood puts calmer activities first`() {
        assertEquals(
            listOf("listen-to-music", "read-a-book", "stretch", "go-for-a-walk"),
            personalizedActivityOrder(defaultIds, DailyMood.LOW),
        )
    }

    @Test
    fun `high mood puts movement first`() {
        assertEquals(
            listOf("go-for-a-walk", "stretch", "listen-to-music", "read-a-book"),
            personalizedActivityOrder(defaultIds, DailyMood.HIGH),
        )
    }

    @Test
    fun `steady or unknown mood keeps the server order`() {
        assertEquals(defaultIds, personalizedActivityOrder(defaultIds, DailyMood.STEADY))
        assertEquals(defaultIds, personalizedActivityOrder(defaultIds, null))
    }

    @Test
    fun `unknown activities stay at the end in their original order`() {
        val ids = listOf("new-one", "listen-to-music", "another-new", "read-a-book")
        assertEquals(
            listOf("listen-to-music", "read-a-book", "new-one", "another-new"),
            personalizedActivityOrder(ids, DailyMood.LOW),
        )
    }

    @Test
    fun `home check-in loads the saved mood for today`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeDailyMoodRepository().apply {
                moods[42L] = DailyMood.STEADY
            }
            val viewModel = HomeCheckInViewModel(repository, FakeDay(42L))
            advanceUntilIdle()

            assertEquals(42L, viewModel.state.value.epochDay)
            assertEquals(DailyMood.STEADY, viewModel.state.value.mood)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `tapping a mood saves it for today`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeDailyMoodRepository()
            val viewModel = HomeCheckInViewModel(repository, FakeDay(7L))
            advanceUntilIdle()

            viewModel.checkIn(DailyMood.HIGH)
            advanceUntilIdle()

            assertEquals(DailyMood.HIGH, viewModel.state.value.mood)
            assertEquals(7L, viewModel.state.value.epochDay)
            assertEquals(DailyMood.HIGH, repository.moods[7L])
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `refresh moves to the new day check-in`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeDailyMoodRepository().apply {
                moods[7L] = DailyMood.LOW
                moods[8L] = DailyMood.HIGH
            }
            val day = FakeDay(7L)
            val viewModel = HomeCheckInViewModel(repository, day)
            advanceUntilIdle()
            assertEquals(DailyMood.LOW, viewModel.state.value.mood)

            day.day = 8L
            viewModel.refresh()
            advanceUntilIdle()

            assertEquals(8L, viewModel.state.value.epochDay)
            assertEquals(DailyMood.HIGH, viewModel.state.value.mood)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeDay(var day: Long) : CurrentDayProvider {
        override fun currentEpochDay(): Long = day
        override fun localHourOfDay(epochMillis: Long): Int = 9
    }

    private class FakeDailyMoodRepository : DailyMoodRepository {
        val moods = mutableMapOf<Long, DailyMood>()

        override suspend fun mood(epochDay: Long): DailyMood? = moods[epochDay]

        override suspend fun save(epochDay: Long, mood: DailyMood) {
            moods[epochDay] = mood
        }
    }

    private companion object {
        val defaultIds = listOf(
            "go-for-a-walk",
            "read-a-book",
            "listen-to-music",
            "stretch",
        )
    }
}
