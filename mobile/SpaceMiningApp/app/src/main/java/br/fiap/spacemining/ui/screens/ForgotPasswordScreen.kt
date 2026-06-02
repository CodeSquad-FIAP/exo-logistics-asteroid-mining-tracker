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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.data.api.AuthRepository
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(navController: NavController) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { AuthRepository() }

    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var emailEnviado by remember { mutableStateOf(false) }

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

                    if (!emailEnviado) {
                        Text("RECUPERAR SENHA", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            color = goldAccent, letterSpacing = 3.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Digite seu email para receber instruções", fontSize = 13.sp, color = textSecondary)
                        Spacer(Modifier.height(24.dp))

                        OutlinedTextField(value = email, onValueChange = { email = it },
                            label = { Text("Email") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = goldAccent, unfocusedBorderColor = glassBorder,
                                focusedLabelColor = goldAccent, unfocusedLabelColor = textSecondary,
                                focusedTextColor = textPrimary, unfocusedTextColor = textPrimary,
                                cursorColor = goldAccent))

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (email.isBlank()) {
                                    coroutineScope.launch { snackbarHostState.showSnackbar("Digite seu email") }
                                } else {
                                    isLoading = true
                                    coroutineScope.launch {
                                        val result = repository.forgotPassword(email)
                                        isLoading = false
                                        result.fold(
                                            onSuccess = { msg ->
                                                emailEnviado = true
                                                snackbarHostState.showSnackbar(msg)
                                            },
                                            onFailure = { e ->
                                                snackbarHostState.showSnackbar(e.message ?: "Email não encontrado")
                                            }
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = goldAccent),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isLoading
                        ) {
                            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            else Text("ENVIAR", fontWeight = FontWeight.Bold, color = primaryDark)
                        }
                    } else {
                        Text("EMAIL ENVIADO!", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            color = neonGreen, letterSpacing = 3.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Verifique sua caixa de entrada para redefinir sua senha.",
                            fontSize = 14.sp, color = textSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { navController.navigate("login") { popUpTo("welcome") } },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = neonGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("VOLTAR AO LOGIN", fontWeight = FontWeight.Bold, color = primaryDark) }
                    }

                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Voltar", color = textSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
