package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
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
import br.fiap.spacemining.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(primaryDark, accentBlue.copy(alpha = 0.6f))))
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Card(modifier = Modifier.widthIn(max = 400.dp).padding(24.dp),
                 shape = RoundedCornerShape(16.dp),
                 colors = CardDefaults.cardColors(containerColor = primaryDark.copy(alpha = 0.85f))) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(),
                       horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Space Mining", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = goldAccent)
                    Spacer(Modifier.height(8.dp))
                    Text("Acesse o mercado espacial", fontSize = 14.sp, color = Color.LightGray)
                    Spacer(Modifier.height(32.dp))

                    OutlinedTextField(value = email, onValueChange = { email = it },
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = goldAccent,
                            unfocusedBorderColor = Color.Gray, focusedLabelColor = goldAccent,
                            unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White))
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(value = senha, onValueChange = { senha = it },
                        label = { Text("Senha") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = goldAccent,
                            unfocusedBorderColor = Color.Gray, focusedLabelColor = goldAccent,
                            unfocusedLabelColor = Color.Gray, focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White))
                    Spacer(Modifier.height(24.dp))

                    Button(onClick = {
                        if (email.isBlank() || senha.isBlank()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Preencha todos os campos",
                                    duration = SnackbarDuration.Short)
                            }
                        } else {
                            navController.navigate("marketplace") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth().height(50.dp),
                       colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                       shape = RoundedCornerShape(12.dp)) {
                        Text("Entrar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
