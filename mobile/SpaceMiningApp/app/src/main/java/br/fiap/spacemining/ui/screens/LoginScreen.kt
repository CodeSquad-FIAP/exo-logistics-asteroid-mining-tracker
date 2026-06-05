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

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(primaryDark, cardDark)))
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.widthIn(max = 400.dp).padding(20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceDark.copy(alpha = 0.9f))
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally) {

                    Text("ENTRAR", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                        color = accentCyan, letterSpacing = 4.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Acesse sua conta", fontSize = 13.sp, color = textSecondary)
                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(value = email, onValueChange = { email = it },
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentCyan, unfocusedBorderColor = glassBorder,
                            focusedLabelColor = accentCyan, unfocusedLabelColor = textSecondary,
                            focusedTextColor = textPrimary, unfocusedTextColor = textPrimary,
                            cursorColor = accentCyan))

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = senha, onValueChange = { senha = it },
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentCyan, unfocusedBorderColor = glassBorder,
                            focusedLabelColor = accentCyan, unfocusedLabelColor = textSecondary,
                            focusedTextColor = textPrimary, unfocusedTextColor = textPrimary,
                            cursorColor = accentCyan))

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (email.isBlank() || senha.isBlank()) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Preencha todos os campos") }
                            } else {
                                isLoading = true
                                coroutineScope.launch {
                                    val result = repository.login(email, senha)
                                    isLoading = false
                                    result.fold(
                                        onSuccess = { auth ->
                                            UserSession.login(auth.id, auth.email, auth.nome)
                                            navController.navigate("marketplace") {
                                                popUpTo("welcome") { inclusive = true }
                                            }
                                        },
                                        onFailure = { e ->
                                            snackbarHostState.showSnackbar(e.message ?: "Erro ao fazer login")
                                        }
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("ENTRAR", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    TextButton(onClick = { navController.navigate("forgot-password") }) {
                        Text("Esqueceu sua senha?", color = textSecondary, fontSize = 13.sp)
                    }

                    TextButton(onClick = { navController.navigate("signup") }) {
                        Text("Não tem conta? Criar agora", color = accentCyan, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
