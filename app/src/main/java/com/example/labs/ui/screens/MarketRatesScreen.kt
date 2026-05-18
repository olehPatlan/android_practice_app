package com.example.labs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.labs.data.remote.SocketManager
import com.example.labs.data.remote.SocketState
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketRatesScreen(socketManager: SocketManager) {
    val socketState by socketManager.state.collectAsState()
    val rawMessage by socketManager.messages.collectAsState()

    var uahRate by remember { mutableStateOf("Завантаження...") }
    var usdRate by remember { mutableStateOf("Завантаження...") }

    LaunchedEffect(Unit) {
        socketManager.connect("ws://10.0.2.2:8080/ws/market-rates")
    }

    LaunchedEffect(rawMessage) {
        rawMessage?.let {
            try {
                val json = JSONObject(it)
                uahRate = "${json.getDouble("UAH")} UAH"
                usdRate = "${json.getDouble("EUR_USD")} USD"
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Живий моніторинг ринку") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (socketState) {
                        SocketState.CONNECTED -> Color(0xFFE8F5E9)
                        SocketState.CONNECTING, SocketState.RECONNECTING -> Color(0xFFFFF3E0)
                        SocketState.DISCONNECTED -> Color(0xFFFFEBEE)
                    }
                )
            ) {
                Text(
                    text = "Статус: $socketState",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), // ВИПРАВЛЕНО
                    color = when (socketState) {
                        SocketState.CONNECTED -> Color(0xFF2E7D32)
                        SocketState.CONNECTING, SocketState.RECONNECTING -> Color(0xFFEF6C00)
                        SocketState.DISCONNECTED -> Color(0xFFC62828)
                    }
                )
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Курс USD / UAH (Готівковий)", style = MaterialTheme.typography.bodyMedium)
                    Text(uahRate, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                }
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Курс EUR / USD (Міжбанк)", style = MaterialTheme.typography.bodyMedium)
                    Text(usdRate, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Text(
                text = "Дані оновлюються автоматично кожні 4 секунди за допомогою WebSockets.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}