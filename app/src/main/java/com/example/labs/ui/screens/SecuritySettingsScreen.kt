package com.example.labs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.labs.security.BiometricManager
import com.example.labs.security.BiometricType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsScreen(biometricManager: BiometricManager) {
    var isBiometryEnabled by remember { mutableStateOf(biometricManager.isEnabledByUser()) }
    val availability = biometricManager.checkAvailability()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Налаштування безпеки") }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Вхід за біометрією", style = MaterialTheme.typography.titleMedium)
                        val statusText = if (availability == BiometricType.SUPPORTED)
                            "Датчик знайдено (Touch ID / Face ID)" else "Датчик відсутній на пристрої"
                        Text(statusText, style = MaterialTheme.typography.bodyMedium)
                    }

                    Switch(
                        checked = isBiometryEnabled,
                        onCheckedChange = { enabled ->
                            if (availability == BiometricType.SUPPORTED) {
                                biometricManager.setEnabledByUser(enabled)
                                isBiometryEnabled = enabled
                            }
                        },
                        enabled = availability == BiometricType.SUPPORTED
                    )
                }
            }
        }
    }
}