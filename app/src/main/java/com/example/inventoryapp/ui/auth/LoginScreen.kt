package com.example.inventoryapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

private val Magenta = Color(0xFFE91E63)
private val MagentaDark = Color(0xFFC2185B)

@Composable
fun LoginScreen(
    vm: LoginViewModel,
    onSuccess: () -> Unit
) {
    val st by vm.state.collectAsState()

    LaunchedEffect(st.success) {
        if (st.success) onSuccess()
    }

    val bg = Brush.verticalGradient(
        colors = listOf(
            Color.White,
            Magenta.copy(alpha = 0.10f),
            Color.White
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        if (st.checkingSession) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Magenta)
                Spacer(Modifier.height(10.dp))
                Text("Cargando sesión...", color = Color(0xFF6B6B6B))
            }
            return@Box
        }

        LoginCard(
            email = st.email,
            password = st.password,
            emailError = st.emailError,
            passwordError = st.passwordError,
            loading = st.loading,
            globalError = st.error,
            onEmailChange = vm::setEmail,
            onPasswordChange = vm::setPassword,
            onSubmit = vm::submit
        )
    }
}

@Composable
private fun LoginCard(
    email: String,
    password: String,
    emailError: String?,
    passwordError: String?,
    loading: Boolean,
    globalError: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    var showPass by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header (sin "Inventory")
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Bienvenido",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = "Inicia sesión para continuar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6B6B6B)
                )
            }

            Spacer(Modifier.height(2.dp))

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Correo") },
                singleLine = true,
                isError = emailError != null,
                supportingText = { if (emailError != null) Text(emailError) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Magenta,
                    unfocusedBorderColor = Color(0xFFE6E6E6),
                    focusedLabelColor = Magenta,
                    cursorColor = Magenta
                )
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Contraseña") },
                singleLine = true,
                isError = passwordError != null,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPass = !showPass }) {
                        Icon(
                            imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Color(0xFF6B6B6B)
                        )
                    }
                },
                supportingText = { if (passwordError != null) Text(passwordError) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Magenta,
                    unfocusedBorderColor = Color(0xFFE6E6E6),
                    focusedLabelColor = Magenta,
                    cursorColor = Magenta
                )
            )

            if (globalError != null) {
                Surface(
                    color = Magenta.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = globalError,
                        modifier = Modifier.padding(12.dp),
                        color = MagentaDark,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Botón principal
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                onClick = onSubmit,
                enabled = !loading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Magenta,
                    contentColor = Color.White,
                    disabledContainerColor = Magenta.copy(alpha = 0.55f),
                    disabledContentColor = Color.White
                )
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Ingresando...")
                } else {
                    Text("Iniciar sesión")
                }
            }

            // Footer pequeño (opcional)
            Text(
                text = "Tu sesión se mantiene activa en este dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8A8A8A)
            )
        }
    }
}
