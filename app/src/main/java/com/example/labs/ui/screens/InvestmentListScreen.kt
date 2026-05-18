package com.example.labs.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.labs.model.Investment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentListScreen(navController: NavHostController, investments: List<Investment>) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Мої інвестиції") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("add_investment") }) {
                Icon(Icons.Default.Add, contentDescription = "Додати інвестицію")
            }
        }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(investments) { inv ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { navController.navigate("detail/${inv.id}") }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = inv.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = "Вкладено: ${inv.investedAmount} ${inv.currency}")
                    }
                }
            }
        }
    }
}