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
import br.fiap.spacemining.data.api.AuthRepository
import br.fiap.spacemining.ui.theme.*
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(navController: NavController) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { AuthRepository() }

    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmSenha by remember { mutableStateOf("") }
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

                    Text("CRIAR CONTA", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                        color = accentCyan, letterSpacing = 4.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Junte-se ao mercado espacial", fontSize = 13.sp, color = textSecondary)
                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(value = nome, onValueChange = { nome = it },
                        label = { Text("Nome completo") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors())

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = email, onValueChange = { email = it },
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors())

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = senha, onValueChange = { senha = it },
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors())

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = confirmSenha, onValueChange = { confirmSenha = it },
                        label = { Text("Confirmar senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors())

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Preencha todos os campos") }
                            } else if (senha != confirmSenha) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Senhas não conferem") }
                            } else if (senha.length < 6) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Senha deve ter no mínimo 6 caracteres") }
                            } else {
                                isLoading = true
                                coroutineScope.launch {
                                    val result = repository.register(nome, email, senha)
                                    isLoading = false
                                    result.fold(
                                        onSuccess = {
                                            snackbarHostState.showSnackbar("Conta criada com sucesso!")
                                            navController.navigate("marketplace") { popUpTo("welcome") { inclusive = true } }
                                        },
                                        onFailure = { e ->
                                            snackbarHostState.showSnackbar(e.message ?: "Erro ao cadastrar")
                                        }
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentPurple),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("CADASTRAR", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Já tem conta? Fazer login", color = accentCyan, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentCyan, unfocusedBorderColor = glassBorder,
    focusedLabelColor = accentCyan, unfocusedLabelColor = textSecondary,
    focusedTextColor = textPrimary, unfocusedTextColor = textPrimary,
    cursorColor = accentCyan
)
