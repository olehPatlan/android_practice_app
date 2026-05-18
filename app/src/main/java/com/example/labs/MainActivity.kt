package com.example.labs

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.room.Room
import com.example.labs.data.local.AppDatabase
import com.example.labs.data.remote.RetrofitClient
import com.example.labs.data.repository.InvestmentRepository
import com.example.labs.data.repository.UserRepository
import com.example.labs.ui.navigation.InvestmentApp
import com.example.labs.ui.theme.LabsTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "investment-database"
        ).build()
        val realInvestmentApi = RetrofitClient.investmentApi
        val realUserApi = RetrofitClient.userApi
        val investmentRepository = InvestmentRepository(
            localDb = db.investmentDao(),
            transactionDao = db.transactionDao(),
            apiService = realInvestmentApi
        )

        val userRepository = UserRepository(
            userDao = db.userDao(),
            apiService = realUserApi
        )
        setContent {
            LabsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    InvestmentApp(
                        repository = investmentRepository,
                        userRepository = userRepository
                    )
                }
            }
        }
    }
}