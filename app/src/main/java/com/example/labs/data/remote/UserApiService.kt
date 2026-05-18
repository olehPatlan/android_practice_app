package com.example.labs.data.remote

import com.example.labs.ui.navigation.User
import retrofit2.http.Body
import retrofit2.http.POST

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginRequest(val email: String, val password: String)

interface UserApiService {
    @POST("api/users/register")
    suspend fun registerUser(@Body request: RegisterRequest): User

    @POST("api/users/login")
    suspend fun loginUser(@Body request: LoginRequest): User
}