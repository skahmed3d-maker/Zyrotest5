package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private val E164_PHONE_REGEX = Regex("^\\+[1-9]\\d{7,14}$")
private val OTP_SIX_DIGITS_REGEX = Regex("^\\d{6}$")

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveWebClientId(context: Context): String? =
    runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()?.takeIf { it.isNotBlank() }

fun normalizeE164PhoneNumber(raw: String): String =
    raw.trim().replace(Regex("[\\s\\-()]"), "")

fun isValidE164PhoneNumber(normalized: String): Boolean =
    E164_PHONE_REGEX.matches(normalized)

fun isValidOtpCode(raw: String): Boolean =
    OTP_SIX_DIGITS_REGEX.matches(raw.trim().replace(" ", ""))

private fun formatFirebaseAuthError(error: Throwable, provider: String): String {
    val authException = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseAuthException>()
        .firstOrNull()
    val errorCode = authException?.errorCode.orEmpty()
    val rawMessage = error.localizedMessage.orEmpty()

    return when {
        errorCode == "ERROR_OPERATION_NOT_ALLOWED" ||
            rawMessage.contains("17006") ||
            rawMessage.contains("operation-not-allowed", ignoreCase = true) ||
            rawMessage.contains("not enabled", ignoreCase = true) -> {
            when (provider) {
                "PHONE" -> "Phone Auth is disabled (code 17006). Enable it in Firebase Console → Authentication → Sign-in method → Phone, and check SMS region policy for your country code."
                "FACEBOOK" -> "Facebook Login is disabled (code 17006). Configure your Meta App ID and enable Facebook in Firebase Console → Authentication → Sign-in method."
                else -> "Google Sign-In is disabled (code 17006). Enable Google in Firebase Console → Authentication → Sign-in method."
            }
        }
        errorCode == "ERROR_INVALID_CERT_HASH" ||
            rawMessage.contains("INVALID_CERT_HASH", ignoreCase = true) ->
            "App signing certificate is not registered in Firebase (INVALID_CERT_HASH). Register this build's SHA-1 and SHA-256 fingerprints in Firebase Console → Project Settings → Your Apps, then replace app/google-services.json."
        errorCode == "ERROR_APP_NOT_AUTHORIZED" ||
            rawMessage.contains("app-not-authorized", ignoreCase = true) ||
            rawMessage.contains("app identifier", ignoreCase = true) ->
            "This build is not authorized for Firebase Phone Auth. Confirm package name, SHA-1, and SHA-256 match Firebase Console and Play Integrity / reCAPTCHA is allowed."
        errorCode == "ERROR_MISSING_CLIENT_IDENTIFIER" ->
            "Missing app verification token. Ensure SHA-1/SHA-256 are registered in Firebase Console and try again on a device with Google Play services."
        errorCode == "ERROR_CAPTCHA_CHECK_FAILED" ||
            rawMessage.contains("captcha", ignoreCase = true) ->
            "reCAPTCHA verification failed or was cancelled. Please try sending the OTP again."
        errorCode == "ERROR_INVALID_PHONE_NUMBER" ->
            "Invalid phone number format. Use country code + number (e.g., +923001234567)."
        errorCode == "ERROR_TOO_MANY_REQUESTS" ->
            "Too many requests from this device or number. Please wait before requesting another OTP."
        errorCode == "ERROR_QUOTA_EXCEEDED" ->
            "SMS quota exceeded for this Firebase project. Try again later or use a Firebase test phone number."
        errorCode == "ERROR_INVALID_VERIFICATION_CODE" ->
            "Incorrect 6-digit verification code. Please check the SMS and try again."
        errorCode == "ERROR_SESSION_EXPIRED" ->
            "Verification code expired. Please tap Resend OTP to get a new code."
        rawMessage.contains("DEVELOPER_ERROR", ignoreCase = true) ||
            rawMessage.contains("ApiException: 10", ignoreCase = true) ->
            "Google Sign-In configuration mismatch (DEVELOPER_ERROR). Ensure this build's SHA-1/SHA-256 and Web Client ID match Firebase Console."
        rawMessage.isNotBlank() -> rawMessage
        else -> when (provider) {
            "PHONE" -> "Phone verification failed. Please try again."
            "FACEBOOK" -> "Facebook Sign-In failed or was cancelled."
            else -> "Google Sign-In failed. Please try again."
        }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onUnauthenticated()
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    // Exactly one credential option per GetCredentialRequest (API 36 responsive sheet)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                if (token.isBlank()) {
                    onUnauthenticated()
                    return@launch
                }
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onAuthError("Firebase is not configured for this build (missing app/google-services.json). Enable Firebase setup to sign in.")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found. Provide app/google-services.json to enable sign-in.")
        return
    }
    // Exactly one credential option per GetCredentialRequest (API 36 responsive sheet)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                if (token.isBlank()) {
                    onAuthError("Received an empty Google ID token. Please try again.")
                    return@launch
                }
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed (check SHA-1/SHA-256 registration if no account sheet appeared): ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials available on device: ${e.message}", e)
            onAuthError("No Google account found on this device. Add a Google/Gmail account in Android Settings and try again.")
        } catch (e: GetCredentialUnsupportedException) {
            Log.w("Auth", "Credential Manager unsupported on device: ${e.message}", e)
            onAuthError("Google Sign-In requires Google Play services on this device.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error (${e.type})", e)
            onAuthError(formatFirebaseAuthError(e, "GOOGLE"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed (${e::class.java.simpleName})", e)
            onAuthError(formatFirebaseAuthError(e, "GOOGLE"))
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            isLoading = true
            val credentialManager = CredentialManager.create(context)
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .height(54.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = "Google account",
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Continue with Google",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

fun onFacebookSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onAuthError("Firebase is not configured yet for Facebook Sign-In.")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to open Facebook Sign-In without an Activity context.")
        return
    }
    val provider = OAuthProvider.newBuilder("facebook.com")
        .setScopes(listOf("email", "public_profile"))
        .build()
    val auth = Firebase.auth
    val pending = auth.pendingAuthResult
    if (pending != null) {
        pending.addOnSuccessListener { onAuthSuccess() }
            .addOnFailureListener { e ->
                onAuthError(formatFirebaseAuthError(e, "FACEBOOK"))
            }
        return
    }
    auth.startActivityForSignInWithProvider(activity, provider)
        .addOnSuccessListener { onAuthSuccess() }
        .addOnFailureListener { e ->
            onAuthError(formatFirebaseAuthError(e, "FACEBOOK"))
        }
}

fun startFirebasePhoneOtp(
    context: Context,
    phoneNumber: String,
    onCodeSent: (String) -> Unit,
    onAutoVerified: () -> Unit,
    onError: (String) -> Unit,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSentWithToken: ((String, PhoneAuthProvider.ForceResendingToken) -> Unit)? = null,
    onCodeAutoRetrievalTimeout: (() -> Unit)? = null
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onError("Firebase is not configured yet for Phone OTP.")
        return
    }
    val activity = context.findActivity() ?: run {
        onError("Unable to send OTP without an Activity context.")
        return
    }
    val normalized = normalizeE164PhoneNumber(phoneNumber)
    if (!isValidE164PhoneNumber(normalized)) {
        onError("Enter phone number with country code (e.g., +923001234567).")
        return
    }
    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            Firebase.auth.signInWithCredential(credential)
                .addOnSuccessListener { onAutoVerified() }
                .addOnFailureListener { e ->
                    Log.e("Auth", "Phone auto-verification sign-in failed (${e::class.java.simpleName})")
                    onError(formatFirebaseAuthError(e, "PHONE"))
                }
        }

        override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
            val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
            Log.e("Auth", "Phone verification failed (code=$code, type=${e::class.java.simpleName})")
            onError(formatFirebaseAuthError(e, "PHONE"))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId)
            onCodeSentWithToken?.invoke(verificationId, token)
        }

        override fun onCodeAutoRetrievalTimeOut(verificationId: String) {
            onCodeAutoRetrievalTimeout?.invoke()
        }
    }
    val optionsBuilder = PhoneAuthOptions.newBuilder(Firebase.auth)
        .setPhoneNumber(normalized)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)
    if (resendToken != null) {
        optionsBuilder.setForceResendingToken(resendToken)
    }
    PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
}

fun verifyFirebasePhoneOtp(
    verificationId: String,
    code: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (verificationId.isBlank()) {
        onError("Request an OTP code first.")
        return
    }
    val cleanCode = code.trim().replace(" ", "")
    if (!isValidOtpCode(cleanCode)) {
        onError("Enter the 6-digit numeric verification code.")
        return
    }
    val cred = PhoneAuthProvider.getCredential(verificationId, cleanCode)
    Firebase.auth.signInWithCredential(cred)
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { e ->
            val errCode = (e as? FirebaseAuthException)?.errorCode.orEmpty()
            Log.e("Auth", "Phone OTP sign-in failed (code=$errCode)")
            onError(formatFirebaseAuthError(e, "PHONE"))
        }
}
