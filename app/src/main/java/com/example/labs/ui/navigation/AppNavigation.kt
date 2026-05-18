package com.example.labs.ui.navigation

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

import com.example.labs.model.Investment
import com.example.labs.model.Transaction
import com.example.labs.model.TransactionType
import com.example.labs.ui.screens.AddInvestmentScreen
import com.example.labs.ui.screens.InvestmentDetailScreen
import com.example.labs.ui.screens.InvestmentListScreen
import com.example.labs.ui.screens.ProfileScreen
import com.example.labs.ui.screens.RegistrationScreen
import com.example.labs.ui.screens.LoginScreen

import com.example.labs.data.local.InvestmentEntity
import com.example.labs.data.local.TransactionEntity
import com.example.labs.data.local.UserEntity
import com.example.labs.data.local.SyncStatus
import com.example.labs.data.remote.SocketManager
import com.example.labs.data.repository.InvestmentRepository
import com.example.labs.data.repository.UserRepository
import com.example.labs.security.AndroidBiometricManager
import com.example.labs.ui.screens.AnalyticsScreen
import com.example.labs.ui.screens.MarketRates
import com.example.labs.ui.screens.MarketRatesScreen
import com.example.labs.ui.screens.SecuritySettingsScreen
import okhttp3.OkHttpClient

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val registrationDate: LocalDateTime
)

fun UserEntity.toDomainModel() = User(
    id = this.id,
    name = this.name,
    email = this.email,
    password = this.password,
    registrationDate = LocalDateTime.parse(this.registrationDate)
)

fun User.toEntity() = UserEntity(
    id = this.id,
    name = this.name,
    email = this.email,
    password = this.password,
    registrationDate = this.registrationDate.toString()
)

fun InvestmentEntity.toDomainModel(): Investment {
    return Investment(
        id = this.id,
        userId = this.userId,
        title = this.title,
        investedAmount = this.investedAmount,
        principalAmount = this.principalAmount,
        currency = this.currency,
        isCompoundInterest = this.isCompoundInterest,
        creationDate = try {
            LocalDate.parse(this.creationDate)
        } catch (e: Exception) {
            LocalDate.now()
        }
    )
}

fun Investment.toEntity(): InvestmentEntity {
    return InvestmentEntity(
        id = this.id,
        userId = this.userId,
        title = this.title,
        investedAmount = this.investedAmount,
        principalAmount = this.principalAmount,
        currency = this.currency,
        isCompoundInterest = this.isCompoundInterest,
        creationDate = this.creationDate.toString(),
        syncStatus = SyncStatus.SYNCED
    )
}

fun TransactionEntity.toDomainModel(): Transaction {
    return Transaction(
        id = this.id,
        investmentId = this.investmentId,
        amount = this.amount,
        type = TransactionType.valueOf(this.type),
        date = LocalDateTime.parse(this.date)
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        investmentId = this.investmentId,
        amount = this.amount,
        type = this.type.name,
        date = this.date.toString()
    )
}


@Composable
fun InvestmentApp(
    repository: InvestmentRepository,
    userRepository: UserRepository
) {
    val navController = rememberNavController()
    var isLoading by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf<User?>(null) }

    var isAuthenticated by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf(false) }
    val socketManager = remember { SocketManager(OkHttpClient()) }
    DisposableEffect(Unit) {
        onDispose {
            socketManager.disconnect()
        }
    }
    val rawMessage by socketManager.messages.collectAsState()
    val context = LocalActivity.current as FragmentActivity
    val activity = remember(context) { context.findFragmentActivity() }
    val biometricManager = remember(activity) {
        AndroidBiometricManager(activity)
    }

    var currentRates by remember { mutableStateOf(MarketRates()) }

    LaunchedEffect(rawMessage) {
        rawMessage?.let {
            try {
                val json = org.json.JSONObject(it)
                currentRates = MarketRates(
                    usdToUah = json.getDouble("UAH"),
                    eurToUsd = json.getDouble("EUR_USD")
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        userRepository.getUserFlow().collect { userEntity ->
            currentUser = userEntity?.toDomainModel()
            isLoading = false
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (currentUser == null) {
        RegistrationScreen(
            onRegister = { name, email, password ->
                coroutineScope.launch {
                    val newUser = User(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        email = email,
                        password = password,
                        registrationDate = LocalDateTime.now()
                    )
                    userRepository.registerUser(newUser)
                    isAuthenticated = true
                }
            }
        )
        return
    }


    if (!isAuthenticated) {
        LoginScreen(
            biometricManager = biometricManager,
            onLoginSuccess = {
                isAuthenticated = true
            }
        )
        return
    }



    val dbInvestments by repository.getInvestmentsForUser(currentUser!!.id).collectAsState(initial = emptyList())
    val investmentsList = dbInvestments.map { it.toDomainModel() }

    Scaffold(
        bottomBar = { AppBottomNavigation(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "list",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("list") {
                InvestmentListScreen(navController, investmentsList)
            }
            composable("security_settings") {
                SecuritySettingsScreen(biometricManager = biometricManager)
            }
            composable("detail/{investmentId}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("investmentId")
                val investment = investmentsList.find { it.id == id }

                if (investment != null) {
                    val dbTransactions by repository.getTransactions(investment.id)
                        .collectAsState(initial = emptyList())
                    val realTransactionsList = dbTransactions.map { it.toDomainModel() }

                    InvestmentDetailScreen(
                        navController = navController,
                        investment = investment,
                        transactions = realTransactionsList,
                        actualPassword = currentUser!!.password,
                        biometricManager = biometricManager,
                        onTopUp = { topUpAmount ->
                            coroutineScope.launch {
                                val updatedInvestment = investment.copy(
                                    investedAmount = investment.investedAmount + topUpAmount,
                                    principalAmount = investment.principalAmount + topUpAmount
                                )
                                repository.updateInvestment(updatedInvestment)

                                val newTransaction = Transaction(
                                    id = UUID.randomUUID().toString(),
                                    investmentId = investment.id,
                                    amount = topUpAmount,
                                    type = TransactionType.DEPOSIT,
                                    date = LocalDateTime.now()
                                )
                                repository.addTransaction(newTransaction.toEntity())
                            }
                        },
                        onWithdraw = { withdrawAmount ->
                            if (investment.investedAmount >= withdrawAmount) {
                                coroutineScope.launch {
                                    val updatedInvestment = investment.copy(
                                        investedAmount = investment.investedAmount - withdrawAmount,
                                        principalAmount = investment.principalAmount - withdrawAmount
                                    )
                                    repository.updateInvestment(updatedInvestment)

                                    val newTransaction = Transaction(
                                        id = UUID.randomUUID().toString(),
                                        investmentId = investment.id,
                                        amount = withdrawAmount,
                                        type = TransactionType.WITHDRAWAL,
                                        date = LocalDateTime.now()
                                    )
                                    repository.addTransaction(newTransaction.toEntity())
                                }
                            }
                        }
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            composable("add_investment") {
                AddInvestmentScreen(
                    navController = navController,
                    onAddInvestment = { newInvestment ->
                        coroutineScope.launch {
                            val investmentWithUser = newInvestment.copy(userId = currentUser!!.id)
                            repository.addInvestment(investmentWithUser)
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable("market") {
                MarketRatesScreen(socketManager = socketManager)
            }

            composable("analytics") {
                AnalyticsScreen(investments = investmentsList,
                            rates = currentRates)
            }

            composable("profile") {
                ProfileScreen(
                    user = currentUser!!,
                    onNavigateToSecurity = { navController.navigate("security_settings") }
                )
            }
        }
    }
}

@Composable
fun AppBottomNavigation(navController: NavHostController) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Список") },
            label = { Text("Інвестиції") },
            selected = false,
            onClick = { navController.navigate("list") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Ринок") },
            label = { Text("Ринок") },
            selected = false,
            onClick = { navController.navigate("market") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Star, contentDescription = "Аналітика") },
            label = { Text("Аналітика") },
            selected = false,
            onClick = { navController.navigate("analytics") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Профіль") },
            label = { Text("Профіль") },
            selected = false,
            onClick = { navController.navigate("profile") }
        )
    }
}
fun Context.findFragmentActivity(): FragmentActivity {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is FragmentActivity) {
            return currentContext
        }
        currentContext = currentContext.baseContext
    }
    throw IllegalStateException("FragmentActivity не знайдено. Перевір MainActivity!")
}