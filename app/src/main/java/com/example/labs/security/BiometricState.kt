package com.example.labs.security

enum class BiometricState {
    Idle,
    Authenticating,
    Success,
    Failed,
    Unavailable
}

enum class BiometricType {
    SUPPORTED, NONE
}