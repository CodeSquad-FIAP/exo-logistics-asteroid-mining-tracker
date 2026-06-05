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
import br.fiap.spacemining.ui.components.GlassCard
import br.fiap.spacemining.ui.components.SpaceBackground
import br.fiap.spacemining.ui.theme.*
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(spaceBlack, spaceDark)))
    ) {
        SpaceBackground()

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GlassCard(modifier = Modifier.widthIn(max = 400.dp)) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "CRIAR CONTA",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Light,
                        color = textPrimary,
                        letterSpacing = 6.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Junte-se ao mercado espacial",
                        fontSize = 12.sp,
                        color = textTertiary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = nome, onValueChange = { nome = it },
                        label = { Text("Nome completo") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cosmicBlue.copy(alpha = 0.6f),
                            unfocusedBorderColor = glassBorder,
                            focusedLabelColor = cosmicBlue,
                            unfocusedLabelColor = textTertiary,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            cursorColor = cosmicBlue,
                            focusedContainerColor = spaceCard,
                            unfocusedContainerColor = spaceCard.copy(alpha = 0.5f)
                        )
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cosmicBlue.copy(alpha = 0.6f),
                            unfocusedBorderColor = glassBorder,
                            focusedLabelColor = cosmicBlue,
                            unfocusedLabelColor = textTertiary,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            cursorColor = cosmicBlue,
                            focusedContainerColor = spaceCard,
                            unfocusedContainerColor = spaceCard.copy(alpha = 0.5f)
                        )
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = senha, onValueChange = { senha = it },
                        label = { Text("Senha") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cosmicBlue.copy(alpha = 0.6f),
                            unfocusedBorderColor = glassBorder,
                            focusedLabelColor = cosmicBlue,
                            unfocusedLabelColor = textTertiary,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            cursorColor = cosmicBlue,
                            focusedContainerColor = spaceCard,
                            unfocusedContainerColor = spaceCard.copy(alpha = 0.5f)
                        )
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmSenha, onValueChange = { confirmSenha = it },
                        label = { Text("Confirmar senha") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cosmicBlue.copy(alpha = 0.6f),
                            unfocusedBorderColor = glassBorder,
                            focusedLabelColor = cosmicBlue,
                            unfocusedLabelColor = textTertiary,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            cursorColor = cosmicBlue,
                            focusedContainerColor = spaceCard,
                            unfocusedContainerColor = spaceCard.copy(alpha = 0.5f)
                        )
                    )
                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Preencha todos os campos") }
                            } else if (senha != confirmSenha) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Senhas nao conferem") }
                            } else if (senha.length < 6) {
                                coroutineScope.launch { snackbarHostState.showSnackbar("Senha deve ter no minimo 6 caracteres") }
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
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cosmicBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            if (isLoading) "CADASTRANDO..." else "CADASTRAR",
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    TextButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Ja tem conta? Fazer login", color = textTertiary, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
