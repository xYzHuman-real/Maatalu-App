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
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface GoogleAuthResult {
    data class Success(val displayName: String, val email: String) : GoogleAuthResult
    data object Cancelled : GoogleAuthResult
    data object NotConfigured : GoogleAuthResult
    data class Error(val detail: String) : GoogleAuthResult
}

/**
 * Genuine Google Sign-In controller backed by Jetpack Credential Manager
 * (`GetSignInWithGoogleOption`) and Firebase Authentication.
 *
 * Strictly uses Google Sign-In exclusively (never anonymous or email/password auth)
 * and never fabricates a successful login if Google Sign-In is unavailable or unconfigured.
 */
object GoogleAuthController {

    private const val TAG = "Auth"

    fun isFirebaseInitialized(context: Context): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    fun isGoogleSignInConfigured(context: Context): Boolean {
        if (!isFirebaseInitialized(context)) return false
        return resolveWebClientId(context) != null
    }

    fun currentSignedInUser(context: Context): FirebaseUser? {
        if (!isFirebaseInitialized(context)) return null
        return runCatching { Firebase.auth.currentUser }.getOrNull()
    }

    private fun resolveWebClientId(context: Context): String? {
        return runCatching {
            val id = context.getString(R.string.default_web_client_id).trim()
            id.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    private fun Context.findActivity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }

    suspend fun signInWithGoogle(context: Context): GoogleAuthResult {
        if (!isFirebaseInitialized(context)) {
            Log.w(TAG, "Google Sign-In unavailable: FirebaseApp is not initialized.")
            return GoogleAuthResult.NotConfigured
        }
        val clientId = resolveWebClientId(context)
        if (clientId == null) {
            Log.w(TAG, "Google Sign-In configuration missing: default_web_client_id not found.")
            return GoogleAuthResult.NotConfigured
        }
        val activity = context.findActivity()
        if (activity == null) {
            Log.e(TAG, "Unable to resolve Activity context for Credential Manager.")
            return GoogleAuthResult.Error("Unable to open Google account chooser on this screen.")
        }

        // One credential option per GetCredentialRequest keeps the bottom sheet responsive on API 36
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val credentialManager = CredentialManager.create(activity)

        return try {
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                GoogleAuthResult.Success(
                    displayName = user?.displayName
                        ?: googleIdTokenCredential.displayName
                        ?: "",
                    email = user?.email
                        ?: googleIdTokenCredential.id
                )
            } else {
                Log.w(TAG, "Unexpected credential type received: ${credential.type}")
                GoogleAuthResult.Error("Unexpected sign-in credential returned by device.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            GoogleAuthResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available on device: ${e.message}", e)
            GoogleAuthResult.Error(e.localizedMessage ?: "No Google account found on this device.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            GoogleAuthResult.Error(e.localizedMessage ?: "Google Sign-In could not be completed.")
        }
    }

    fun signOut(
        context: Context,
        scope: CoroutineScope,
        onComplete: () -> Unit
    ) {
        val credentialManager = CredentialManager.create(context)
        scope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to clear Credential Manager state: ${e.message}")
                } finally {
                    if (isFirebaseInitialized(context)) {
                        runCatching { Firebase.auth.signOut() }
                    }
                    onComplete()
                }
            }
        }
    }
}
