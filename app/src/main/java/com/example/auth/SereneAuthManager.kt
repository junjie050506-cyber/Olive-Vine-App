package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AuthSignInOutcome {
    data class Success(val user: FirebaseUser) : AuthSignInOutcome
    data object Cancelled : AuthSignInOutcome
    data class Error(val message: String) : AuthSignInOutcome
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Handles free-tier Firebase Authentication exclusively via Google Sign-In
 * powered by Jetpack Credential Manager.
 */
object SereneAuthManager {
    private const val TAG = "Auth"

    /**
     * Attempts a non-intrusive silent Google Sign-In for returning authorized accounts.
     * Uses a single-option GetCredentialRequest as required on Android 16 (API 36).
     */
    suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
        val existingUser = Firebase.auth.currentUser
        if (existingUser != null) return existingUser

        val activity = context.findActivity() ?: return null
        val webClientId = resolveWebClientId(context) ?: return null

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(
                request = request,
                context = activity,
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                authResult.user
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Silent Google Sign-In cancelled by user", e)
            null
        } catch (e: NoCredentialException) {
            Log.d(TAG, "No previously authorized Google credential found for silent sign-in")
            null
        } catch (e: Exception) {
            Log.w(TAG, "Silent Google Sign-In unavailable", e)
            null
        }
    }

    /**
     * Launches the interactive Google Sign-In account picker using GetSignInWithGoogleOption.
     */
    suspend fun signInWithGoogle(context: Context): AuthSignInOutcome {
        val activity = context.findActivity()
            ?: return AuthSignInOutcome.Error(context.getString(R.string.auth_error_generic))

        val webClientId = resolveWebClientId(context)
            ?: return AuthSignInOutcome.Error(context.getString(R.string.auth_error_generic))

        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        return try {
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(
                request = request,
                context = activity,
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                if (user != null) {
                    AuthSignInOutcome.Success(user)
                } else {
                    AuthSignInOutcome.Error(context.getString(R.string.auth_error_generic))
                }
            } else {
                Log.e(TAG, "Unexpected credential type: ${credential.type}")
                AuthSignInOutcome.Error(context.getString(R.string.auth_error_generic))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "User cancelled Google Sign-In", e)
            AuthSignInOutcome.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available for sign-in", e)
            AuthSignInOutcome.Error(context.getString(R.string.auth_error_no_account))
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Failed to parse Google ID token", e)
            AuthSignInOutcome.Error(context.getString(R.string.auth_error_generic))
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            AuthSignInOutcome.Error(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: context.getString(R.string.auth_error_generic),
            )
        }
    }

    /**
     * Clears Credential Manager state and signs out of Firebase Authentication atomically.
     */
    suspend fun signOut(context: Context) = withContext(NonCancellable) {
        val credentialManager = CredentialManager.create(context.applicationContext)
        runCatching {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }.onFailure { error ->
            Log.w(TAG, "Unable to clear Credential Manager state before sign out", error)
        }
        Firebase.auth.signOut()
    }

    private fun resolveWebClientId(context: Context): String? {
        return runCatching { context.getString(R.string.default_web_client_id) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
    }
}
