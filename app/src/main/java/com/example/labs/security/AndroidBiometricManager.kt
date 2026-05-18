package com.example.labs.security

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.biometric.BiometricManager as AndroidXBiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AndroidBiometricManager(
    private val activity: FragmentActivity
) : BiometricManager {

    private val prefs: SharedPreferences = activity.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)

    private val _authState = MutableStateFlow(BiometricState.Idle)
    override val authState: StateFlow<BiometricState> = _authState

    override fun checkAvailability(): BiometricType {
        val manager = AndroidXBiometricManager.from(activity)
        return when (manager.canAuthenticate(AndroidXBiometricManager.Authenticators.BIOMETRIC_STRONG or AndroidXBiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            AndroidXBiometricManager.BIOMETRIC_SUCCESS -> BiometricType.SUPPORTED
            else -> BiometricType.NONE
        }
    }

    override fun authenticate(reason: String) {
        if (checkAvailability() == BiometricType.NONE) {
            _authState.value = BiometricState.Unavailable
            return
        }

        _authState.value = BiometricState.Authenticating

        // --- ДОДАЄМО ЗАПОБІЖНИК ДЛЯ ЕМУЛЯТОРА ---
        val isEmulator = Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")

        if (isEmulator) {
            android.util.Log.d("SECURITY", "Емулятор виявлено: імітуємо успішну біометрію!")
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                _authState.value = BiometricState.Success
            }, 500)
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    _authState.value = BiometricState.Failed

                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    _authState.value = BiometricState.Success
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    _authState.value = BiometricState.Failed
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Біометрична автентифікація")
            .setSubtitle(reason)
            .setNegativeButtonText("Скасувати")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    override fun isEnabledByUser(): Boolean {
        return prefs.getBoolean("use_biometrics", false)
    }

    override fun setEnabledByUser(enabled: Boolean) {
        prefs.edit().putBoolean("use_biometrics", enabled).apply()
    }

    override fun resetState() {
        _authState.value = BiometricState.Idle
    }
}