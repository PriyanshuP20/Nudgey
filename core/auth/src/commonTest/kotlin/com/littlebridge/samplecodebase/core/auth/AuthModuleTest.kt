package com.littlebridge.samplecodebase.core.auth

import com.littlebridge.samplecodebase.core.auth.model.AuthSession
import com.littlebridge.samplecodebase.core.auth.model.AuthUser
import com.littlebridge.samplecodebase.core.auth.provider.AuthProvider
import com.littlebridge.samplecodebase.core.auth.session.SessionStore
import com.littlebridge.samplecodebase.core.auth.di.authModule
import com.littlebridge.samplecodebase.core.common.AppDispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

/**
 * Verifies the auth DI graph is satisfiable for every mode, so misconfigured
 * bindings fail in CI rather than at runtime.
 */
@OptIn(ExperimentalCoroutinesApi::class, KoinExperimentalAPI::class)
class AuthModuleTest {

    @Test
    fun providerModeGraphIsValid() {
        verifyGraph(AuthMode.PROVIDER)
    }

    @Test
    fun onDeviceModeGraphIsValid() {
        verifyGraph(AuthMode.ON_DEVICE)
    }

    @Test
    fun openModeGraphIsValid() {
        verifyGraph(AuthMode.OPEN)
    }

    private fun verifyGraph(mode: AuthMode) {
        val graph: Module = module {
            includes(
                authModule(mode),
                module {
                    single<AuthProvider> { FakeProvider() }
                    single<SessionStore> { FakeStore() }
                    single<AppDispatchers> { TestDispatchers() }
                },
            )
        }
        graph.verify()
    }

    private class FakeProvider : AuthProvider {
        override val id: String = "fake"
        override suspend fun signIn(email: String, password: String) = session(email)
        override suspend fun signUp(displayName: String, email: String, password: String) = session(email)
        override suspend fun refresh(session: AuthSession) = session
        override suspend fun signOut(session: AuthSession?) = Unit
        private fun session(email: String) =
            AuthSession(AuthUser(id = AuthIds.opaque(email), email = email), accessToken = "token")
    }

    private class FakeStore : SessionStore {
        override suspend fun load(): AuthSession? = null
        override suspend fun save(session: AuthSession) = Unit
        override suspend fun clear() = Unit
    }

    private class TestDispatchers : AppDispatchers {
        override val main: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val io: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val default: CoroutineDispatcher = UnconfinedTestDispatcher()
    }
}
