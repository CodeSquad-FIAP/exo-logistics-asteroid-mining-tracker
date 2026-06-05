package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.data.UserSession
import br.fiap.spacemining.data.api.AuthRepository
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { AuthRepository() }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(spaceBlack, spaceDark)))
                .padding(padding)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "ACESSAR",
                fontSize = 22.sp,
                fontWeight = FontWeight.Light,
                color = textPrimary,
                letterSpacing = 6.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Insira suas credenciais",
                fontSize = 12.sp,
                color = textTertiary
            )
            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF4488FF).copy(alpha = 0.6f),
                    unfocusedBorderColor = Color(0xFF1A2A4A),
                    focusedLabelColor = Color(0xFF4488FF),
                    unfocusedLabelColor = Color(0xFF6B7FA0),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF4488FF),
                    focusedContainerColor = Color(0xFF0D1B2A),
                    unfocusedContainerColor = Color(0xFF0D1B2A).copy(alpha = 0.5f)
                )
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it },
                label = { Text("Senha") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF4488FF).copy(alpha = 0.6f),
                    unfocusedBorderColor = Color(0xFF1A2A4A),
                    focusedLabelColor = Color(0xFF4488FF),
                    unfocusedLabelColor = Color(0xFF6B7FA0),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF4488FF),
                    focusedContainerColor = Color(0xFF0D1B2A),
                    unfocusedContainerColor = Color(0xFF0D1B2A).copy(alpha = 0.5f)
                )
            )
            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    if (email.isBlank() || senha.isBlank()) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Preencha todos os campos")
                        }
                    } else {
                        isLoading = true
                        coroutineScope.launch {
                            val result = repository.login(email.trim(), senha)
                            result.onSuccess { auth ->
                                UserSession.login(auth.id, email.trim(), auth.nome)
                                navController.navigate("marketplace") {
                                    popUpTo("welcome") { inclusive = true }
                                }
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(err.message ?: "Erro no login")
                            }
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4488FF),
                    contentColor = Color.White
                )
            ) {
                Text(
                    if (isLoading) "ENTRANDO..." else "ENTRAR",
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = { navController.navigate("forgot-password") }
            ) {
                Text(
                    "Esqueceu sua senha?",
                    color = Color(0xFF6B7FA0),
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(40.dp))

            TextButton(
                onClick = { navController.navigate("signup") }
            ) {
                Text(
                    "Nao tem conta? Criar agora",
                    color = Color(0xFF6B7FA0),
                    fontSize = 13.sp
                )
            }
        }
    }
}
