package com.jashanpreet.nexmeet

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import java.util.concurrent.Executor
import java.util.concurrent.TimeUnit

class AuthManager(
    private val context: Context,
    private val activity: FragmentActivity
) {

    private val auth = Firebase.auth
    private val TAG = "AuthManager"

    // Google
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleLauncher: ActivityResultLauncher<Intent>

    // Biometric
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var executor: Executor

    private var biometricSuccess: (() -> Unit)? = null
    private var biometricError: ((String) -> Unit)? = null

    init {
        setupGoogle()
        setupBiometric()
    }

    // ================= GOOGLE LOGIN =================

    private fun setupGoogle() {

        val gso = GoogleSignInOptions.Builder(
            GoogleSignInOptions.DEFAULT_SIGN_IN
        )
            .requestEmail()
            .requestIdToken(
                context.getString(R.string.default_web_client_id)
            )
            .build()

        googleSignInClient = GoogleSignIn.getClient(context, gso)
    }

    fun setGoogleLauncher(
        launcher: ActivityResultLauncher<Intent>
    ) {
        googleLauncher = launcher
    }

    fun loginWithGoogle() {

        val intent = googleSignInClient.signInIntent
        googleLauncher.launch(intent)

    }

    fun handleGoogleResult(
        data: Intent?,
        onSuccess: (FirebaseUser?) -> Unit,
        onError: (String) -> Unit
    ) {

        val task = GoogleSignIn.getSignedInAccountFromIntent(data)

        try {

            val account = task.getResult(ApiException::class.java)

            firebaseAuthWithGoogle(
                account.idToken ?: "",
                onSuccess,
                onError
            )

        } catch (e: ApiException) {

            Log.e(TAG, "Google login failed", e)
            onError(e.message ?: "Google login failed")

        }

    }

    private fun firebaseAuthWithGoogle(
        token: String,
        onSuccess: (FirebaseUser?) -> Unit,
        onError: (String) -> Unit
    ) {

        val credential = GoogleAuthProvider.getCredential(token, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(activity) {

                if (it.isSuccessful) {

                    onSuccess(auth.currentUser)

                } else {

                    onError(it.exception?.message ?: "Auth failed")

                }

            }

    }

    // ================= OTP LOGIN =================

    fun sendOTP(
        phone: String,
        onCodeSent: (String) -> Unit,
        onError: (String) -> Unit
    ) {

        val callbacks =
            object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                override fun onVerificationCompleted(
                    credential: PhoneAuthCredential
                ) {

                    auth.signInWithCredential(credential)

                }

                override fun onVerificationFailed(
                    e: FirebaseException
                ) {

                    Log.e(TAG, "OTP failed", e)
                    onError(e.message ?: "OTP verification failed")

                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {

                    onCodeSent(verificationId)

                }
            }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)

    }

    fun verifyOTP(
        verificationId: String,
        code: String,
        onSuccess: (FirebaseUser?) -> Unit,
        onError: (String) -> Unit
    ) {

        val credential =
            PhoneAuthProvider.getCredential(
                verificationId,
                code
            )

        auth.signInWithCredential(credential)
            .addOnCompleteListener(activity) {

                if (it.isSuccessful) {

                    onSuccess(auth.currentUser)

                } else {

                    onError("OTP login failed")

                }

            }

    }

    // ================= BIOMETRIC LOGIN =================

    private fun setupBiometric() {

        executor = ContextCompat.getMainExecutor(context)

        biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {

                    Log.d(TAG, "Biometric success")
                    biometricSuccess?.invoke()

                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {

                    Log.e(TAG, errString.toString())
                    biometricError?.invoke(errString.toString())

                }
            }
        )

    }

    fun biometricLogin(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        val manager = BiometricManager.from(context)

        if (
            manager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
            == BiometricManager.BIOMETRIC_SUCCESS
        ) {

            biometricSuccess = onSuccess
            biometricError = onError

            val promptInfo =
                BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Biometric Login")
                    .setSubtitle("Authenticate with fingerprint or face")
                    .setNegativeButtonText("Cancel")
                    .build()

            biometricPrompt.authenticate(promptInfo)

        } else {

            onError("Biometric not available")

        }

    }

    // ================= DEVICE LOCK =================

    fun deviceLockLogin() {

        val keyguardManager =
            context.getSystemService(Context.KEYGUARD_SERVICE)
                    as KeyguardManager

        if (keyguardManager.isDeviceSecure) {

            val intent =
                keyguardManager.createConfirmDeviceCredentialIntent(
                    "Unlock Device",
                    "Confirm your identity"
                )

            activity.startActivityForResult(
                intent,
                DEVICE_LOCK_REQUEST
            )

        } else {

            Log.e(TAG, "Device lock not enabled")

        }

    }

    // ================= LOGOUT =================

    fun logout() {

        auth.signOut()
        googleSignInClient.signOut()

    }

    fun currentUser(): FirebaseUser? {

        return auth.currentUser

    }

    companion object {

        const val DEVICE_LOCK_REQUEST = 1001

    }
}