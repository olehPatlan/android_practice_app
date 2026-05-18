package com.example.labs.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.labs.security.BiometricManager
import com.example.labs.security.BiometricState
import com.example.labs.security.BiometricType

@Composable
fun WithdrawConfirmationSection(
    biometricManager: BiometricManager,
    actualPassword: String,
    onWithdrawConfirmed: () -> Unit
) {
    val authState by biometricManager.authState.collectAsState()

    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    val useBiometrics = remember {
        biometricManager.isEnabledByUser() && biometricManager.checkAvailability() == BiometricType.SUPPORTED
    }

    LaunchedEffect(authState) {
        if (authState == BiometricState.Success) {
            biometricManager.resetState()
            onWithdrawConfirmed()
        }
    }

    Button(
        onClick = {
            if (useBiometrics) {
                biometricManager.authenticate("Підтвердження зняття коштів")
            } else {
                showPasswordDialog = true
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
    ) {
        Icon(
            imageVector = if (useBiometrics) Icons.Default.CheckCircle else Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text("Підтвердити та зняти")
    }
    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
                passwordError = false
                passwordInput = ""
            },
            title = { Text("Перевірка безпеки") },
            text = {
                Column {
                    Text("Введіть ваш майстер-пароль для зняття коштів:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            passwordError = false
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = passwordError,
                        label = { Text("Майстер-пароль") }
                    )
                    if (passwordError) {
                        Text(
                            "Невірний пароль",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (passwordInput == actualPassword) {
                        showPasswordDialog = false
                        passwordInput = ""
                        onWithdrawConfirmed()
                    } else {
                        passwordError = true
                    }
                }) {
                    Text("Підтвердити")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPasswordDialog = false
                    passwordError = false
                    passwordInput = ""
                }) {
                    Text("Скасувати")
                }
            }
        )
    }
    if (authState == BiometricState.Failed) {
        Text(
            text = "Біометрія не розпізнана. Спробуйте ще раз.",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}