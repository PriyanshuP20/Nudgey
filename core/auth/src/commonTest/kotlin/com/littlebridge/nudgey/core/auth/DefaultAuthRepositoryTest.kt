package com.littlebridge.nudgey.core.auth

import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.AuthIds
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.provider.AuthProviderException
import com.littlebridge.nudgey.core.auth.repository.DefaultAuthRepository
import com.littlebridge.nudgey.core.auth.session.SessionStore
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.SessionDataCleaner
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAuthRepositoryTest {

    private val provider = FakeAuthProvider()
    private val store = InMemorySessionStore()
    private val repository = DefaultAuthRepository(provider, store, TestDispatchers())

    @Test
    fun restoreWithoutStoredSessionIsUnauthenticated() = runTest {
        repository.restore()
        assertEquals(AuthState.Unauthenticated, repository.authState.value)
    }

    @Test
    fun restoreNeverCreatesAnAnonymousIdentityImplicitly() = runTest {
        // A first launch must stay local; an anonymous/cloud identity is only
        // created by an explicit signInAsGuest() opt-in. Use a provider that
        // CAN create an anonymous identity: if restore() still bootstrapped
        // silently, this test would see Authenticated instead of Unauthenticated.
        val guestSession = AuthSession(
            user = AuthUser(id = AuthIds.opaque("guest@local"), email = "guest@local"),
            accessToken = "token-guest@local",
        )
        val anonymousProvider = object : AuthProvider by provider {
            override suspend fun signInAnonymously(): AuthSession = guestSession
        }
        val anonymousRepo = DefaultAuthRepository(anonymousProvider, store, TestDispatchers())
        anonymousRepo.restore()
        assertEquals(AuthState.Unauthenticated, anonymousRepo.authState.value)
        assertNull(store.stored)

        // Explicit opt-in still creates the identity and starts the session.
        val result = anonymousRepo.signInAsGuest()
        assertIs<ApiState.Success<AuthSession>>(result)
        assertIs<AuthState.Authenticated>(anonymousRepo.authState.value)
    }

    @Test
    fun signInSuccessPersistsAndAuthenticates() = runTest {
        repository.restore()

        val result = repository.signIn("user@example.com", "password")

        assertIs<ApiState.Success<AuthSession>>(result)
        assertIs<AuthState.Authenticated>(repository.authState.value)
        assertEquals("token-user@example.com", store.stored?.accessToken)
        assertEquals("token-user@example.com", repository.accessToken())
    }

    @Test
    fun signInFailureReturnsTypedErrorAndStaysUnauthenticated() = runTest {
        provider.failWith = AuthProviderException(AuthError.InvalidCredentials)
        repository.restore()

        val result = repository.signIn("user@example.com", "wrong")

        assertEquals(AuthError.InvalidCredentials, assertIs<ApiState.Error>(result).error)
        assertEquals(AuthState.Unauthenticated, repository.authState.value)
        assertNull(store.stored)
    }

    @Test
    fun signInForwardsGuestProgressPolicyToDataCleaner() = runTest {
        val cleaner = RecordingSessionDataCleaner()
        val repository = DefaultAuthRepository(provider, store, TestDispatchers(), cleaner)

        repository.signIn("user@example.com", "password", GuestProgressPolicy.MERGE)

        assertEquals(AuthIds.opaque("user@example.com"), cleaner.userId)
        assertEquals(GuestProgressPolicy.MERGE, cleaner.policy)
    }

    @Test
    fun connectGooglePublishesOnlyTheLinkedSession() = runTest {
        provider.connectGoogleOutcome = GoogleLinkOutcome(
            session = AuthSession(
                user = AuthUser(id = "linked-uid", email = "user@example.com"),
                accessToken = "linked-token",
            ),
            googleLinked = true,
        )
        repository.restore()

        val result = repository.connectGoogle(
            email = "user@example.com",
            password = "secret",
            idToken = "google-token",
            guestProgressPolicy = GuestProgressPolicy.MERGE,
        )

        assertIs<ApiState.Success<GoogleLinkOutcome>>(result)
        assertEquals(
            Triple("user@example.com", "secret", "google-token"),
            provider.connectGoogleCall,
        )
        assertEquals("linked-token", store.stored?.accessToken)
        assertEquals("linked-token", repository.accessToken())
        assertIs<AuthState.Authenticated>(repository.authState.value)
    }

    @Test
    fun connectGoogleFailureStaysUnauthenticated() = runTest {
        provider.failWith = AuthProviderException(AuthError.DifferentSignInMethod())
        repository.restore()

        val result = repository.connectGoogle("user@example.com", "secret", "google-token")

        assertEquals(
            AuthError.DifferentSignInMethod(),
            assertIs<ApiState.Error>(result).error,
        )
        assertEquals(AuthState.Unauthenticated, repository.authState.value)
        assertNull(store.stored)
    }

    @Test
    fun signOutClearsSessionAndToken() = runTest {
        repository.restore()
        repository.signIn("user@example.com", "password")

        repository.signOut()

        assertEquals(AuthState.Unauthenticated, repository.authState.value)
        assertNull(store.stored)
        assertNull(repository.accessToken())
    }

    @Test
    fun refreshFailureLeadsToAuthenticationLoss() = runTest {
        repository.restore()
        repository.signIn("user@example.com", "password")

        provider.failRefresh = true
        assertNull(repository.refreshAccessToken())

        repository.onAuthenticationLost()
        assertTrue(repository.authState.value is AuthState.Unauthenticated)
    }

    private class FakeAuthProvider : AuthProvider {
        override val id: String = "fake"
        var failWith: Throwable? = null
        var failRefresh: Boolean = false

        override suspend fun signIn(email: String, password: String): AuthSession {
            failWith?.let { throw it }
            return session(email)
        }

        override suspend fun signUp(displayName: String, email: String, password: String): AuthSession =
            session(email)
        var connectGoogleCall: Triple<String, String, String>? = null
        var connectGoogleOutcome: GoogleLinkOutcome? = null

        override suspend fun connectGoogle(
            email: String,
            password: String,
            idToken: String,
        ): GoogleLinkOutcome? {
            connectGoogleCall = Triple(email, password, idToken)
            failWith?.let { throw it }
            return connectGoogleOutcome
        }


        override suspend fun refresh(session: AuthSession): AuthSession {
            if (failRefresh) throw AuthProviderException(AuthError.SessionExpired)
            return session.copy(accessToken = "refreshed-${session.accessToken}")
        }

        override suspend fun signOut(session: AuthSession?) = Unit

        private fun session(email: String) = AuthSession(
            user = AuthUser(id = AuthIds.opaque(email), email = email),
            accessToken = "token-$email",
        )
    }

    private class InMemorySessionStore : SessionStore {
        var stored: AuthSession? = null
        var signedOut = false

        override suspend fun load(): AuthSession? = stored
        override suspend fun save(session: AuthSession) {
            stored = session
            signedOut = false
        }
        override suspend fun clear() { stored = null }
        override suspend fun markSignedOut() {
            stored = null
            signedOut = true
        }
        override suspend fun isSignedOut(): Boolean = signedOut
    }

    private class RecordingSessionDataCleaner : SessionDataCleaner {
        var userId: String? = null
        var policy: GuestProgressPolicy? = null

        override suspend fun onAuthenticated(
            userId: String,
            guestProgressPolicy: GuestProgressPolicy,
        ) {
            this.userId = userId
            this.policy = guestProgressPolicy
        }
    }

    private class TestDispatchers : AppDispatchers {
        override val main: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val io: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val default: CoroutineDispatcher = UnconfinedTestDispatcher()
    }
}
