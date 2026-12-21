package com.littlebridge.nudgey

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.core.domain.backup.CsvImportResult
import com.littlebridge.nudgey.core.domain.backup.LocalProgressSummary
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.feature.auth.LoginScreen
import com.littlebridge.nudgey.feature.auth.LoginViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression for Google sign-in colliding with an existing email/password
 * account: the login screen must offer a one-time password link instead of a
 * dead-end error.
 */
@RunWith(AndroidJUnit4::class)
class GoogleLinkDialogTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val repository = FakeAuthRepository()

    @Test
    fun collisionOffersPasswordLinkAndConnectsGoogle() {
        repository.googleResult = ApiState.Error(
            AuthError.DifferentSignInMethod("person@example.com"),
        )
        repository.connectResult = ApiState.Success(
            GoogleLinkOutcome(
                session = AuthSession(
                    user = AuthUser(id = "uid-person", email = "person@example.com"),
                    accessToken = "token",
                ),
                googleLinked = true,
            ),
        )
        val viewModel = LoginViewModel(repository, FakeUserData(), AuthMode.PROVIDER)

        composeRule.setContent {
            AppTheme(ThemeChoice.OCEAN) {
                LoginScreen(viewModel = viewModel)
            }
        }
        composeRule.runOnIdle { viewModel.signInWithGoogle("google-token") }
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithTag("google_link_dialog", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("google_link_dialog", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("google_link_email", useUnmergedTree = true)
            .assertTextContains("person@example.com")
        composeRule.onNodeWithTag("google_link_password", useUnmergedTree = true)
            .performTextInput("correct horse")
        composeRule.onNodeWithTag("google_link_confirm", useUnmergedTree = true)
            .performClick()

        composeRule.waitUntil(15_000) { repository.connectCalls.isNotEmpty() }
        val call = repository.connectCalls.single()
        assertEquals("person@example.com", call.email)
        assertEquals("correct horse", call.password)
        assertEquals("google-token", call.idToken)
    }

    private data class ConnectCall(
        val email: String,
        val password: String,
        val idToken: String,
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
        var connectResult: ApiState<GoogleLinkOutcome> = ApiState.Error(AuthError.Unknown())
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

        override suspend fun sendPasswordReset(email: String): ApiState<Unit> =
            ApiState.Error(AuthError.Unknown())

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
            connectCalls += ConnectCall(email, password, idToken)
            return connectResult
        }

        override suspend fun updateDisplayName(displayName: String): ApiState<AuthSession> =
            ApiState.Error(AuthError.Unknown())

        override suspend fun linkWithEmail(
            displayName: String,
            email: String,
            password: String,
        ): ApiState<AuthSession> = ApiState.Error(AuthError.Unknown())

        override suspend fun linkWithGoogle(idToken: String): ApiState<AuthSession> =
            ApiState.Error(AuthError.Unknown())

        override suspend fun signOut() = Unit

        override fun accessToken(): String? = null

        override suspend fun refreshAccessToken(): String? = null

        override suspend fun onAuthenticationLost() = Unit
    }
}
