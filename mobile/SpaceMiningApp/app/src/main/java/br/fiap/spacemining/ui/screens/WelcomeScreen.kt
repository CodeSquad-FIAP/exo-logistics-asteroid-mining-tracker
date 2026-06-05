package br.fiap.spacemining.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.ui.components.*
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(navController: NavController) {
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(400)
        showContent = true
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(spaceBlack, spaceDark, spaceMid)))
    ) {
        SpaceBackground()

        val fadeAnim by animateFloatAsState(
            targetValue = if (showContent) 1f else 0f,
            animationSpec = tween(800), label = "fadeIn"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(fadeAnim)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))

            // Logo / Brand
            Text("STELLAR", fontSize = 42.sp, fontWeight = FontWeight.Light,
                color = textPrimary, letterSpacing = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("RESOURCES", fontSize = 13.sp, fontWeight = FontWeight.Medium,
                color = cosmicBlue, letterSpacing = 8.sp)

            Spacer(Modifier.height(16.dp))

            // Tagline
            Text("Plataforma de mineracao e leilao espacial",
                fontSize = 13.sp, color = textSecondary,
                textAlign = TextAlign.Center, letterSpacing = 1.sp)

            Spacer(Modifier.weight(1f))

            // Actions
            PremiumButton(
                onClick = { navController.navigate("login") },
                modifier = Modifier.fillMaxWidth(),
                text = "ACESSAR PLATAFORMA"
            )

            Spacer(Modifier.height(12.dp))

            GlassOutlinedButton(
                onClick = { navController.navigate("signup") },
                modifier = Modifier.fillMaxWidth(),
                text = "CRIAR CONTA",
                color = textSecondary
            )

            Spacer(Modifier.height(24.dp))

            Text("Global Solution 2026/1 — FIAP",
                fontSize = 10.sp, color = textTertiary,
                letterSpacing = 2.sp)
        }
    }
}
