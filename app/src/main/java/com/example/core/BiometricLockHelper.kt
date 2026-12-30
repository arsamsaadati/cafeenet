package com.example.core

import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat

enum class BiometricCheckResult {
    AUTHENTICATED,
    NOT_AVAILABLE,
    FAILED,
    CANCELLED,
}

object BiometricLockHelper {
    fun findActivity(context: Context): ComponentActivity? {
        var cur = context
        while (cur is ContextWrapper) {
            if (cur is ComponentActivity) return cur
            cur = cur.baseContext
        }
        return null
    }

    fun isDeviceLockAvailable(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (km?.isDeviceSecure == true) return true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bm = context.getSystemService(BiometricManager::class.java)
            val can = bm?.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            return can == BiometricManager.BIOMETRIC_SUCCESS
        }
        return false
    }

    fun authenticate(
        context: Context,
        titleFa: String = "باز کردن بخش امن کافی نت آرسام",
        subtitleFa: String = "برای مشاهده مدارک یا کیف پول، هویت خود را تأیید کنید.",
        onResult: (BiometricCheckResult) -> Unit,
    ) {
        if (!isDeviceLockAvailable(context)) {
            onResult(BiometricCheckResult.NOT_AVAILABLE)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val executor = ContextCompat.getMainExecutor(context)
            val cancellationSignal = CancellationSignal()
            val builder = BiometricPrompt.Builder(context)
                .setTitle(titleFa)
                .setSubtitle(subtitleFa)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                builder.setDeviceCredentialAllowed(true)
            }

            runCatching {
                builder.build().authenticate(
                    cancellationSignal,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            onResult(BiometricCheckResult.AUTHENTICATED)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                                errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                            ) {
                                onResult(BiometricCheckResult.CANCELLED)
                            } else {
                                onResult(BiometricCheckResult.FAILED)
                            }
                        }

                        override fun onAuthenticationFailed() {
                            // Wait for user retry within system dialog
                        }
                    },
                )
            }.onFailure {
                onResult(BiometricCheckResult.NOT_AVAILABLE)
            }
        } else {
            onResult(BiometricCheckResult.NOT_AVAILABLE)
        }
    }
}
