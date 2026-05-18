package com.example.labs.security

import kotlinx.coroutines.flow.StateFlow

interface BiometricManager {
    val authState: StateFlow<BiometricState>

    fun checkAvailability(): BiometricType
    fun authenticate(reason: String)
    fun isEnabledByUser(): Boolean
    fun setEnabledByUser(enabled: Boolean)
    fun resetState()
}