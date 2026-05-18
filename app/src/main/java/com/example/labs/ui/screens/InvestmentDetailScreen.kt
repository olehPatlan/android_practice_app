package com.example.labs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.labs.model.Investment
import com.example.labs.security.BiometricManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentDetailScreen(
    navController: NavHostController,
    investment: Investment,
    actualPassword: String,
    transactions: List<Any>,
    biometricManager: BiometricManager,
    onTopUp: (Double) -> Unit,
    onWithdraw: (Double) -> Unit
) {
    var topUpAmountText by remember { mutableStateOf("") }
    var withdrawAmountText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(investment.title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Поточний баланс", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${investment.investedAmount} ${investment.currency}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text("Поповнити інвестицію", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = topUpAmountText,
                    onValueChange = { topUpAmountText = it },
                    label = { Text("Сума") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val amount = topUpAmountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            onTopUp(amount)
                            topUpAmountText = ""
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Додати")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Зняття коштів", style = MaterialTheme.typography.titleMedium, color = Color.Red)
            OutlinedTextField(
                value = withdrawAmountText,
                onValueChange = {
                    withdrawAmountText = it
                    errorMessage = ""
                },
                label = { Text("Сума для зняття") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            }

            WithdrawConfirmationSection(
                biometricManager = biometricManager,
                actualPassword = actualPassword,
                onWithdrawConfirmed = {
                    val amount = withdrawAmountText.toDoubleOrNull() ?: 0.0
                    when {
                        amount <= 0 -> errorMessage = "Введіть коректну суму"
                        amount > investment.investedAmount -> errorMessage = "Недостатньо коштів на балансі"
                        else -> {
                            onWithdraw(amount)
                            withdrawAmountText = ""
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Історія транзакцій", style = MaterialTheme.typography.titleMedium)

            if (transactions.isEmpty()) {
                Text(
                    text = "Транзакцій ще немає",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(transactions) { transaction ->
                        if (transaction is com.example.labs.model.Transaction) {
                            TransactionItem(transaction = transaction, currency = investment.currency)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItem(transaction: com.example.labs.model.Transaction, currency: String) {
    val isDeposit = transaction.type == com.example.labs.model.TransactionType.DEPOSIT
    val typeText = if (isDeposit) "Поповнення" else "Зняття"
    val amountPrefix = if (isDeposit) "+" else "-"
    val amountColor = if (isDeposit) MaterialTheme.colorScheme.primary else Color.Red

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column {
                Text(typeText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = transaction.date.toString().take(16).replace("T", " "),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Text(
                text = "$amountPrefix${transaction.amount} $currency",
                fontWeight = FontWeight.Bold,
                color = amountColor,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}