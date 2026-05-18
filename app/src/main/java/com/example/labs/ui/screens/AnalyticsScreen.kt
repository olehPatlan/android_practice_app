package com.example.labs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.labs.model.Investment

data class MarketRates(val usdToUah: Double = 40.0, val eurToUsd: Double = 1.08)

fun convertCurrency(amount: Double, fromCurrency: String, toCurrency: String, rates: MarketRates): Double {
    if (fromCurrency == toCurrency) return amount
    val amountInUsd = when (fromCurrency) {
        "UAH" -> amount / rates.usdToUah
        "EUR" -> amount * rates.eurToUsd
        else -> amount
    }
    return when (toCurrency) {
        "UAH" -> amountInUsd * rates.usdToUah
        "EUR" -> amountInUsd / rates.eurToUsd
        else -> amountInUsd
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(investments: List<Investment>, rates: MarketRates) {
    var displayCurrency by remember { mutableStateOf("UAH") }
    val availableCurrencies = listOf("UAH", "USD", "EUR")

    val totalPortfolioValue = investments.sumOf {
        convertCurrency(it.investedAmount, it.currency, displayCurrency, rates)
    }
    val totalPrincipal = investments.sumOf {
        convertCurrency(it.principalAmount, it.currency, displayCurrency, rates)
    }
    val totalProfit = totalPortfolioValue - totalPrincipal

    fun formatMoney(value: Double): String = String.format(java.util.Locale.US, "%,.2f", value)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Аналітика та Статистика") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Валюта відображення:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableCurrencies.forEach { currency ->
                    val isSelected = displayCurrency == currency
                    FilterChip(
                        selected = isSelected,
                        onClick = { displayCurrency = currency },
                        label = { Text(currency) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Загальна вартість портфеля", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${formatMoney(totalPortfolioValue)} $displayCurrency",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Вкладено", style = MaterialTheme.typography.bodyMedium)
                        Text("${formatMoney(totalPrincipal)} $displayCurrency", style = MaterialTheme.typography.titleMedium)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Чистий прибуток", style = MaterialTheme.typography.bodyMedium)
                        val profitColor = if (totalProfit >= 0) MaterialTheme.colorScheme.primary else Color.Red
                        Text(
                            text = "${formatMoney(totalProfit)} $displayCurrency",
                            style = MaterialTheme.typography.titleMedium,
                            color = profitColor
                        )
                    }
                }
            }

            Text("Розподіл активів у портфелі", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))

            investments.forEach { inv ->
                val invValueInDisplayCur = convertCurrency(inv.investedAmount, inv.currency, displayCurrency, rates)
                val percentage = if (totalPortfolioValue > 0) (invValueInDisplayCur / totalPortfolioValue).toFloat() else 0f

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(inv.title, fontWeight = FontWeight.Medium)
                        Text(
                            text = "${formatMoney(inv.investedAmount)} ${inv.currency} (${String.format("%.1f", percentage * 100)}%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                    LinearProgressIndicator(
                        progress = percentage,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}