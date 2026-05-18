package com.example.labs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.labs.security.BiometricManager
import com.example.labs.security.BiometricState
import com.example.labs.security.BiometricType
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    biometricManager: BiometricManager,
    onLoginSuccess: () -> Unit
) {
    var password by remember { mutableStateOf("") }

    val authState by biometricManager.authState.collectAsState()
    var shouldNavigate by remember { mutableStateOf(false) }
    val showBiometricButton = remember {
        biometricManager.isEnabledByUser() && biometricManager.checkAvailability() == BiometricType.SUPPORTED
    }
    LaunchedEffect(Unit) {
        delay(500)
        if (showBiometricButton) {
            biometricManager.authenticate("Вхід у систему")
        }
    }

    LaunchedEffect(authState) {
        if (authState == BiometricState.Success) {
            biometricManager.resetState()
            shouldNavigate = true
        }
    }

    LaunchedEffect(shouldNavigate) {
        if (shouldNavigate) {
            onLoginSuccess()
            shouldNavigate = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Авторизація") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Майстер-пароль") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (password.isNotBlank()) {
                            onLoginSuccess()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Увійти")
                }

                if (showBiometricButton) {
                    IconButton(
                        onClick = { biometricManager.authenticate("Вхід у систему") },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Біометрія"
                        )
                    }
                }
            }

            if (authState == BiometricState.Failed) {
                Text(
                    text = "Не вдалося розпізнати біометрію. Спробуйте ще раз або введіть пароль.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}