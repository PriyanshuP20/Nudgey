package com.littlebridge.nudgey.core.data.sync

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import com.littlebridge.nudgey.core.common.TokenProvider
import com.littlebridge.nudgey.core.common.locale.LocaleTagProvider
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.core.domain.backup.CsvImportResult
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagSnapshot
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SyncCoordinatorGuestTest {
    @Test
    fun `local guest sessions perform zero sync network requests`() = runTest {
        var networkRequests = 0
        val http = HttpClient(
            MockEngine {
                networkRequests++
                respond(content = "{}", status = HttpStatusCode.InternalServerError)
            },
        ) {
            expectSuccess = true
        }
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        FocusDatabase.Schema.create(driver)
        val database = FocusDatabase(driver)
        val dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler))
        val clock = FixedClock()
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val store = SyncStore(database, dispatchers, clock, json)
        store.enqueueFocus(
            CompletedFocusSession(
                id = "guest-session-1",
                durationMillis = 1_500_000,
                startedAtEpochMillis = clock.epochMillis() - 1_500_000,
                completedAtEpochMillis = clock.epochMillis(),
                completedEpochDay = clock.localEpochDay(),
            ),
            "UTC",
        )
        assertEquals(1, store.pendingCount())
        val tokenProvider = GuestTokenProvider()
        val coordinator = SyncCoordinator(
            api = NudgeyApi(http, "https://sync.invalid"),
            store = store,
            database = database,
            tokenProvider = tokenProvider,
            deviceInfo = FakeDeviceInfo(),
            clock = clock,
            featureFlags = EnabledFlags(),
            notifications = FakeNotifications(),
            pushTokens = null,
            preferences = FakePreferences(),
            userData = FakeUserData(),
            dispatchers = dispatchers,
            json = json,
            localeTagProvider = FakeLocaleTagProvider(),
        )
        try {
            assertTrue(coordinator.syncNow())
            coordinator.requestSync()
            advanceTimeBy(5_000)
            runCurrent()

            assertEquals(0, networkRequests)
            assertEquals(1, store.pendingCount())
            assertEquals(0, tokenProvider.refreshCalls)
            assertNull(coordinator.status.value.lastError)
        } finally {
            coordinator.close()
            http.close()
            driver.close()
        }
    }

    private class GuestTokenProvider : TokenProvider {
        var refreshCalls = 0

        override fun accessToken(): String = "guest-token"

        override suspend fun refreshAccessToken(): String? {
            refreshCalls++
            return "guest-token"
        }

        override suspend fun onAuthenticationLost() = Unit

        override fun isGuestSession(): Boolean = true
    }

    private class TestDispatchers(private val dispatcher: CoroutineDispatcher) : AppDispatchers {
        override val main: CoroutineDispatcher = dispatcher
        override val io: CoroutineDispatcher = dispatcher
        override val default: CoroutineDispatcher = dispatcher
    }

    private class FixedClock : ActivityClock {
        override fun elapsedRealtimeMillis(): Long = 1_000_000L
        override fun epochMillis(): Long = 1_700_000_000_000L
        override fun localEpochDay(): Long = 19_675L
    }

    private class EnabledFlags : FeatureFlags {
        override val snapshot: StateFlow<FeatureFlagSnapshot> = MutableStateFlow(
            FeatureFlagSnapshot(
                values = mapOf(Feature.BACKEND.key to true, Feature.SYNC.key to true),
                overriddenKeys = emptySet(),
            ),
        )

        override suspend fun refresh(): ConfigRefreshResult = ConfigRefreshResult.NotModified
        override fun setOverride(feature: Feature, enabled: Boolean) = Unit
        override fun clearOverride(feature: Feature) = Unit
        override fun clearOverrides() = Unit
    }

    private class FakeDeviceInfo : DeviceInfoProvider {
        override val appVersion: String = "1.4.0"
        override val platform: String = "android"
        override val locale: String = "en-US"
        override val deviceModel: String? = "test"
        override val stableDeviceId: String = "device-1"
    }

    private class FakeNotifications : NotificationHistoryRepository {
        override fun observeAll(): Flow<List<AppNotification>> = emptyFlow()
        override suspend fun add(notification: AppNotification) = Unit
        override suspend fun setRead(id: String, read: Boolean) = Unit
        override suspend fun markAllRead() = Unit
        override suspend fun delete(id: String) = Unit
        override suspend fun clear(): List<AppNotification> = emptyList()
    }

    private class FakePreferences : FocusPreferencesRepository {
        override suspend fun load(): FocusPreferences = FocusPreferences()
        override suspend fun save(preferences: FocusPreferences) = Unit
        override suspend fun applyRemote(preferences: FocusPreferences) = Unit
        override suspend fun setDefaultDurationMinutes(minutes: Int) = Unit
        override suspend fun setKeepMeInFocus(enabled: Boolean) = Unit
    }

    private class FakeUserData : UserDataManager {
        override suspend fun exportJson(): String = "{}"
        override suspend fun exportCsv(): String = ""
        override suspend fun previewImport(content: String): CsvImportPreview = CsvImportPreview()
        override suspend fun importData(content: String): CsvImportResult = CsvImportResult(0, 0, 0, 0)
        override suspend fun deleteAll() = Unit
        override suspend fun progressSummary(): LocalProgressSummary = LocalProgressSummary()
    }

    private class FakeLocaleTagProvider : LocaleTagProvider {
        override fun currentTag(): String = "en"
    }
}
