package br.fiap.spacemining.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WelcomeScreen(navController: NavController) {
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val starPhase by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "starPhase"
    )

    Box(modifier = Modifier.fillMaxSize().background(primaryDark)) {
        // Star field
        val stars = remember {
            List(80) {
                Star(
                    x = Random.nextFloat(),
                    y = Random.nextFloat(),
                    size = Random.nextFloat() * 3f + 1f,
                    alpha = Random.nextFloat() * 0.7f + 0.3f,
                    speed = Random.nextFloat() * 2f + 0.5f
                )
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEach { star ->
                val offsetX = size.width * star.x
                val offsetY = size.height * star.y
                val flicker = sin(starPhase * star.speed + star.alpha * 10).toFloat() * 0.3f + 0.7f
                drawCircle(
                    color = Color.White.copy(alpha = star.alpha * flicker),
                    radius = star.size * (1f + sin(starPhase * star.speed).toFloat() * 0.3f),
                    center = Offset(offsetX, offsetY)
                )
            }
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(0.8f))

            // Title glow effect
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SPACE MINING",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentCyan,
                    textAlign = TextAlign.Center,
                    letterSpacing = 8.sp
                )
            }

            Text(
                text = "EXO-LOGISTICS",
                fontSize = 14.sp,
                color = goldAccent,
                letterSpacing = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Plataforma de Mineração e Leilão Espacial",
                fontSize = 13.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.weight(1f))

            // Login Button
            Button(
                onClick = { navController.navigate("login") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("ENTRAR", fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            }

            Spacer(Modifier.height(16.dp))

            // Sign Up Button
            OutlinedButton(
                onClick = { navController.navigate("signup") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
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
                fontSize = 11.sp,
                color = textSecondary.copy(alpha = 0.5f),
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

private data class Star(val x: Float, val y: Float, val size: Float, val alpha: Float, val speed: Float)
