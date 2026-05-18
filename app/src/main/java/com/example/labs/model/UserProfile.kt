package com.example.labs.model

import java.time.LocalDate

data class UserProfile(
    val username: String,
    val targetGoal: Int,
    val targetCurrency: String,
    val isNotificationsOn: Boolean,
    val joinDate: LocalDate
)