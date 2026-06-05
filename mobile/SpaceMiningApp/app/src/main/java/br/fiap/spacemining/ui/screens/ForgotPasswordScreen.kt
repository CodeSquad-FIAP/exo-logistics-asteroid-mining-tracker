package br.fiap.spacemining.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.data.api.AuthRepository
import br.fiap.spacemining.ui.components.*
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(navController: NavController) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { AuthRepository() }
    var email by remember { mutableStateOf("") }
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
                    Text("RECUPERAR ACESSO", fontSize = 20.sp, fontWeight = FontWeight.Light,
                        color = textPrimary, letterSpacing = 4.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Informe seu email cadastrado", fontSize = 12.sp, color = textTertiary)
                    Spacer(Modifier.height(20.dp))
                    PremiumTextField(value = email, onValueChange = { email = it },
                        label = "Email", keyboardType = androidx.compose.ui.text.input.KeyboardType.Email)
                    Spacer(Modifier.height(20.dp))
                    PremiumButton(onClick = {
                        if (email.isBlank()) coroutineScope.launch { snackbarHostState.showSnackbar("Informe seu email") }
                        else {
                            isLoading = true
                            coroutineScope.launch {
                                repository.forgotPassword(email).fold(
                                    onSuccess = { msg ->
                                        isLoading = false
                                        snackbarHostState.showSnackbar(msg)
                                    },
                                    onFailure = { e ->
                                        isLoading = false
                                        snackbarHostState.showSnackbar(e.message ?: "Erro")
                                    }
                                )
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth(), text = "ENVIAR", enabled = !isLoading)
                }
                Spacer(Modifier.weight(0.5f))
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Voltar ao login", color = cosmicBlue, fontSize = 13.sp)
                }
            }
        }
    }
}
