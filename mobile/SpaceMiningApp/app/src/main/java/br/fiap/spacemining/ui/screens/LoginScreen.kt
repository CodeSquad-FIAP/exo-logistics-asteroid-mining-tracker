package br.fiap.spacemining.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.data.UserSession
import br.fiap.spacemining.data.api.AuthRepository
import br.fiap.spacemining.ui.components.*
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.delay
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
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { delay(300); showContent = true }
    val fadeAnim by animateFloatAsState(targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(600), label = "fade")

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(spaceBlack, spaceDark)))
            .padding(padding)) {

            SpaceBackground()

            Column(Modifier.fillMaxSize().alpha(fadeAnim).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {

                Spacer(Modifier.weight(0.5f))

                GlassCard(Modifier.widthIn(max = 400.dp)) {
                    Spacer(Modifier.height(12.dp))
                    Text("ACESSAR", fontSize = 22.sp, fontWeight = FontWeight.Light,
                        color = textPrimary, letterSpacing = 6.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Insira suas credenciais", fontSize = 12.sp, color = textTertiary)
                    Spacer(Modifier.height(24.dp))

                    PremiumTextField(value = email, onValueChange = { email = it },
                        label = "Email", keyboardType = KeyboardType.Email)
                    Spacer(Modifier.height(12.dp))
                    PremiumTextField(value = senha, onValueChange = { senha = it },
                        label = "Senha", isPassword = true)

                    Spacer(Modifier.height(24.dp))
                    PremiumButton(onClick = {
                        if (email.isBlank() || senha.isBlank())
                            coroutineScope.launch { snackbarHostState.showSnackbar("Preencha todos os campos") }
                        else {
                            isLoading = true
                            coroutineScope.launch {
                                repository.login(email, senha).fold(
                                    onSuccess = { auth ->
                                        UserSession.login(auth.id, auth.email, auth.nome)
                                        navController.navigate("marketplace") {
                                            popUpTo("welcome") { inclusive = true }
                                        }
                                    },
                                    onFailure = { e ->
                                        isLoading = false
                                        snackbarHostState.showSnackbar(e.message ?: "Erro ao fazer login")
                                    }
                                )
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth(), text = "ENTRAR", enabled = !isLoading)

                    Spacer(Modifier.height(16.dp))

                    TextButton(onClick = { navController.navigate("forgot-password") },
                        modifier = Modifier.fillMaxWidth()) {
                        Text("Esqueceu sua senha?", color = textTertiary, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.weight(0.5f))

                TextButton(onClick = { navController.navigate("signup") }) {
                    Text("Nao tem conta? ", color = textTertiary, fontSize = 13.sp) +
                    Text("Criar agora", color = cosmicBlue, fontSize = 13.sp)
                }
            }
        }
    }
}
