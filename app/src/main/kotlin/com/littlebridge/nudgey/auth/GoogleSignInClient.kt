package com.littlebridge.nudgey.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/**
 * Android Credential Manager bridge. Returns a Google ID token that can be
 * exchanged for a Firebase credential; null means the user cancelled.
 */
class GoogleSignInClient(
    private val context: Context,
) {
    suspend fun idToken(): String? {
        val activity = context.findActivity() ?: return null
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(GoogleAuthConfig.WEB_CLIENT_ID)
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (
                credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenCredential.createFrom(credential.data).idToken
            } else {
                null
            }
        } catch (_: GetCredentialCancellationException) {
            null
        } catch (error: NoCredentialException) {
            Log.w(TAG, "No Google credential is available on this device", error)
            null
        } catch (error: GetCredentialException) {
            // Provider unavailable or an interrupted flow: recoverable, and it
            // must not crash the login screen.
            Log.w(TAG, "Google credential request failed: ${error.javaClass.simpleName}", error)
            null
        } catch (error: Exception) {
            Log.w(TAG, "Google credential request failed unexpectedly", error)
            null
        }
    }

    private companion object {
        const val TAG = "GoogleSignInClient"
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
