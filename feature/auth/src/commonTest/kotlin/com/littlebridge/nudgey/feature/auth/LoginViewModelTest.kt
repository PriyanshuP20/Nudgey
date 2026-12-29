package com.littlebridge.nudgey.feature.auth

import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.validation.ValidationError
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.core.domain.backup.CsvImportResult
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoginViewModelTest {

    @Test
    fun `google collision asks for the password and keeps the token`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                googleResult = ApiState.Error(
                    AuthError.DifferentSignInMethod("person@example.com"),
                )
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()

            viewModel.signInWithGoogle("google-token")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.googleLinkRequired)
            assertEquals("person@example.com", state.googleLinkEmail)
            assertEquals("person@example.com", state.email)
            assertNull(state.error)
            assertFalse(state.isLoading)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `google collision without an email falls back to the typed address`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                googleResult = ApiState.Error(AuthError.DifferentSignInMethod())
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()
            viewModel.onEmailChange("typed@example.com")

            viewModel.signInWithGoogle("google-token")
            advanceUntilIdle()

            assertEquals("typed@example.com", viewModel.uiState.value.googleLinkEmail)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `connecting google signs in with the password and links the token`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                googleResult = ApiState.Error(
                    AuthError.DifferentSignInMethod("person@example.com"),
                )
                connectResult = ApiState.Success(
                    GoogleLinkOutcome(
                        session = session("person@example.com"),
                        googleLinked = true,
                    ),
                )
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()
            viewModel.signInWithGoogle("google-token", GuestProgressPolicy.MERGE)
            advanceUntilIdle()

            viewModel.onPasswordChange("correct horse")
            viewModel.connectGoogleToPasswordAccount()
            advanceUntilIdle()

            assertEquals(
                listOf(
                    ConnectCall(
                        email = "person@example.com",
                        password = "correct horse",
                        idToken = "google-token",
                        guestProgressPolicy = GuestProgressPolicy.MERGE,
                    ),
                ),
                repository.connectCalls,
            )
            val state = viewModel.uiState.value
            assertTrue(state.completed)
            assertFalse(state.googleLinkRequired)
            assertEquals("", state.password)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `a wrong password keeps the link prompt open with a typed error`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                googleResult = ApiState.Error(
                    AuthError.DifferentSignInMethod("person@example.com"),
                )
                connectResult = ApiState.Error(AuthError.InvalidCredentials)
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()
            viewModel.signInWithGoogle("google-token")
            advanceUntilIdle()

            viewModel.onPasswordChange("wrong")
            viewModel.connectGoogleToPasswordAccount()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.googleLinkRequired)
            assertEquals(AuthError.InvalidCredentials, state.error)
            assertFalse(state.completed)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `other google failures do not open the link prompt`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                googleResult = ApiState.Error(AuthError.Network())
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()

            viewModel.signInWithGoogle("google-token")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.googleLinkRequired)
            assertIs<AuthError.Network>(state.error)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `cancelling the link prompt clears the pending password`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                googleResult = ApiState.Error(
                    AuthError.DifferentSignInMethod("person@example.com"),
                )
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()
            viewModel.signInWithGoogle("google-token")
            advanceUntilIdle()
            viewModel.onPasswordChange("secret")

            viewModel.cancelGoogleLink()

            val state = viewModel.uiState.value
            assertFalse(state.googleLinkRequired)
            assertNull(state.googleLinkEmail)
            assertEquals("", state.password)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `guest email collision opens the account choice instead of the generic error`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                linkWithEmailResult = ApiState.Error(
                    AuthError.DifferentSignInMethod("person@example.com"),
                )
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()
            viewModel.onNameChange("Person")
            viewModel.onEmailChange("person@example.com")
            viewModel.onPasswordChange("secret123")

            viewModel.createLinkedAccount()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.linkCollision)
            assertNull(state.error)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun viewModel(repository: AuthRepository) = LoginViewModel(
        authRepository = repository,
        userDataManager = FakeUserData(),
        authMode = AuthMode.PROVIDER,
    )

    private fun session(email: String) = AuthSession(
        user = AuthUser(id = "uid-$email", email = email),
        accessToken = "token",
    )

    private data class ConnectCall(
        val email: String,
        val password: String,
        val idToken: String,
        val guestProgressPolicy: GuestProgressPolicy,
    )

    private class FakeUserData : UserDataManager {
        override suspend fun exportJson(): String = "{}"
        override suspend fun exportCsv(): String = ""
        override suspend fun previewImport(content: String): CsvImportPreview = CsvImportPreview()
        override suspend fun importData(content: String): CsvImportResult =
            CsvImportResult(0, 0, 0, 0)
        override suspend fun deleteAll() = Unit
        override suspend fun progressSummary(): LocalProgressSummary = LocalProgressSummary()
    }

    private class FakeAuthRepository : AuthRepository {
        override val authState: StateFlow<AuthState> =
            MutableStateFlow(AuthState.Unauthenticated)
        var googleResult: ApiState<AuthSession> = ApiState.Error(AuthError.Unknown())
        var linkWithEmailResult: ApiState<AuthSession> = ApiState.Error(AuthError.Unknown())
        var connectResult: ApiState<GoogleLinkOutcome> = ApiState.Error(AuthError.Unknown())
        var resetResult: ApiState<Unit> = ApiState.Success(Unit)
        val resetEmails = mutableListOf<String>()
        val connectCalls = mutableListOf<ConnectCall>()

        override suspend fun restore() = Unit

        override suspend fun signIn(
            email: String,
            password: String,
            guestProgressPolicy: GuestProgressPolicy,
        ): ApiState<AuthSession> = ApiState.Error(AuthError.Unknown())

        override suspend fun signUp(
            displayName: String,
            email: String,
            password: String,
        ): ApiState<AuthSession> = ApiState.Error(AuthError.Unknown())

        override suspend fun signInAsGuest(): ApiState<AuthSession> =
            ApiState.Error(AuthError.Unknown())

        override suspend fun sendPasswordReset(email: String): ApiState<Unit> {
            resetEmails += email
            return resetResult
        }

        override suspend fun signInWithGoogle(
            idToken: String,
            guestProgressPolicy: GuestProgressPolicy,
        ): ApiState<AuthSession> = googleResult

        override suspend fun connectGoogle(
            email: String,
            password: String,
            idToken: String,
            guestProgressPolicy: GuestProgressPolicy,
        ): ApiState<GoogleLinkOutcome> {
            connectCalls += ConnectCall(email, password, idToken, guestProgressPolicy)
            return connectResult
        }

        override suspend fun updateDisplayName(displayName: String): ApiState<AuthSession> =
            ApiState.Error(AuthError.Unknown())

        override suspend fun linkWithEmail(
            displayName: String,
            email: String,
            password: String,
        ): ApiState<AuthSession> = linkWithEmailResult

        override suspend fun linkWithGoogle(idToken: String): ApiState<AuthSession> =
            ApiState.Error(AuthError.Unknown())

        override suspend fun signOut() = Unit

        override fun accessToken(): String? = null

        override suspend fun refreshAccessToken(): String? = null

        override suspend fun onAuthenticationLost() = Unit
    }
    @Test
    fun `google prompt is single-instance and cancellable`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = viewModel(FakeAuthRepository())
            advanceUntilIdle()

            assertTrue(viewModel.beginGooglePrompt())
            assertEquals(LoginAction.GOOGLE, viewModel.uiState.value.action)
            assertFalse(viewModel.beginGooglePrompt())

            viewModel.onGoogleCancelled()
            assertNull(viewModel.uiState.value.action)
        } finally {
            Dispatchers.resetMain()
        }
    }
    @Test
    fun `password reset validates the email and confirms success`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository()
            val viewModel = viewModel(repository)
            advanceUntilIdle()

            viewModel.requestPasswordReset()
            advanceUntilIdle()
            assertEquals(ValidationError.BLANK, viewModel.uiState.value.emailError)
            assertTrue(repository.resetEmails.isEmpty())

            viewModel.onEmailChange("person@example.com")
            viewModel.requestPasswordReset()
            advanceUntilIdle()
            assertEquals(listOf("person@example.com"), repository.resetEmails)
            assertTrue(viewModel.uiState.value.resetSent)
            assertNull(viewModel.uiState.value.error)
            assertFalse(viewModel.uiState.value.isLoading)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `password reset surfaces repository errors without claiming success`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeAuthRepository().apply {
                resetResult = ApiState.Error(AuthError.Network())
            }
            val viewModel = viewModel(repository)
            advanceUntilIdle()
            viewModel.onEmailChange("person@example.com")

            viewModel.requestPasswordReset()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.resetSent)
            assertTrue(viewModel.uiState.value.error is AuthError.Network)
            assertFalse(viewModel.uiState.value.isLoading)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `submit exposes field errors before calling auth`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = viewModel(FakeAuthRepository())
            advanceUntilIdle()

            viewModel.submit(signUp = true)
            advanceUntilIdle()

            assertEquals(ValidationError.BLANK, viewModel.uiState.value.nameError)
            assertEquals(ValidationError.BLANK, viewModel.uiState.value.emailError)
            assertEquals(ValidationError.BLANK, viewModel.uiState.value.passwordError)
            assertFalse(viewModel.uiState.value.isLoading)
        } finally {
            Dispatchers.resetMain()
        }
    }

}
