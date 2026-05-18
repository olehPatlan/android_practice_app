package com.example.labs.data.repository

import com.example.labs.data.local.UserDao
import com.example.labs.data.local.UserEntity
import com.example.labs.data.remote.RegisterRequest
import com.example.labs.data.remote.UserApiService
import com.example.labs.ui.navigation.User
import com.example.labs.ui.navigation.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.IOException

class UserRepository(
    private val userDao: UserDao,
    private val apiService: UserApiService
) {
    fun getUserFlow(): Flow<UserEntity?> = userDao.getUser()

    /**
     * Реєстрація користувача
     */
    suspend fun registerUser(user: User) {
        withContext(Dispatchers.IO) {
            userDao.insertUser(user.toEntity())

            try {
                val registerRequest = RegisterRequest(
                    name = user.name,
                    email = user.email,
                    password = user.password
                )

                apiService.registerUser(registerRequest)
            } catch (e: IOException) {
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Перевірка пароля при вході
     */
    suspend fun loginLocal(password: String, cachedUser: User): Boolean {
        return cachedUser.password == password
    }
}