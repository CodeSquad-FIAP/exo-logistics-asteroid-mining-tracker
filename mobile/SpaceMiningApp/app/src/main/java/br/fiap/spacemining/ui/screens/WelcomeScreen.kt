package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.ui.theme.*
import kotlin.random.Random

@Composable
fun WelcomeScreen(navController: NavController) {
    val stars = remember {
        List(60) {
            Pair(
                Random.nextFloat(),
                Random.nextFloat()
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(primaryDark)) {
        // Static stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEach { (x, y) ->
                drawCircle(
                    color = Color.White.copy(alpha = Random.nextFloat() * 0.5f + 0.2f),
                    radius = Random.nextFloat() * 2.5f + 0.5f,
                    center = Offset(size.width * x, size.height * y)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(0.8f))

            Text(
                text = "SPACE MINING",
                fontSize = 40.sp, fontWeight = FontWeight.Bold,
                color = accentCyan, textAlign = TextAlign.Center,
                letterSpacing = 8.sp
            )

            Text(
                text = "EXO-LOGISTICS", fontSize = 14.sp,
                color = goldAccent, letterSpacing = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Plataforma de Mineracao e Leilao Espacial",
                fontSize = 13.sp, color = textSecondary,
                textAlign = TextAlign.Center, letterSpacing = 2.sp
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { navController.navigate("login") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("ENTRAR", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = { navController.navigate("signup") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accentCyan),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.horizontalGradient(listOf(accentCyan, accentPurple))
                )
            ) {
                Text("CRIAR CONTA", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            }

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = { navController.navigate("forgot-password") }) {
                Text("Esqueceu sua senha?", color = textSecondary, fontSize = 13.sp)
            }

            Spacer(Modifier.weight(0.3f))

            Text(
                text = "Global Solution 2026/1 • FIAP",
                fontSize = 11.sp, color = textSecondary.copy(alpha = 0.5f),
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
