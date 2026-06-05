package br.fiap.spacemining.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ── Space Background with Stars + Nebula ──
@Composable
fun SpaceBackground(modifier: Modifier = Modifier) {
    val stars = remember {
        List(80) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = Random.nextFloat() * 2f + 0.3f,
                alpha = Random.nextFloat() * 0.5f + 0.1f,
                twinkleSpeed = Random.nextFloat() * 3f + 1f
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Nebula glow - subtle purple/blue orbs
        drawCircle(color = cosmicPurple.copy(alpha = 0.03f), radius = size.width * 0.4f,
            center = Offset(size.width * 0.2f, size.height * 0.3f))
        drawCircle(color = cosmicBlue.copy(alpha = 0.04f), radius = size.width * 0.5f,
            center = Offset(size.width * 0.8f, size.height * 0.7f))
        drawCircle(color = cosmicCyan.copy(alpha = 0.02f), radius = size.width * 0.3f,
            center = Offset(size.width * 0.5f, size.height * 0.5f))

        // Stars
        stars.forEach { star ->
            val alpha = star.alpha * (0.5f + 0.5f * sin(twinkle * Math.PI.toFloat() * star.twinkleSpeed))
            drawCircle(color = Color.White.copy(alpha = alpha), radius = star.radius,
                center = Offset(size.width * star.x, size.height * star.y))
        }
    }
}

private data class Star(val x: Float, val y: Float, val radius: Float, val alpha: Float, val twinkleSpeed: Float)

// ── Premium Glass Card ──
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = glassBorder,
    gradient: List<Color> = listOf(spaceCard, spaceCardLight),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(gradient))
                .background(glassWhite)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(20.dp), content = content)
            // Subtle border overlay
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, borderColor)
            ) {}
        }
    }
}

// ── Premium Button ──
@Composable
fun PremiumButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    color: Color = cosmicBlue,
    enabled: Boolean = true
) {
    val rippleAlpha by rememberInfiniteTransition(label = "ripple").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse),
        label = "rippleAlpha"
    )

    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            disabledContainerColor = color.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        ),
        enabled = enabled
    ) {
        Box {
            Text(text, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp,
                fontSize = 13.sp, color = Color.White)
        }
    }
}

// ── Glass Outlined Button ──
@Composable
fun GlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    color: Color = cosmicBlue
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, color.copy(alpha = 0.4f))
    ) {
        Text(text, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 1.sp)
    }
}

// ── Section Title ──
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier,
        fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        color = textTertiary, letterSpacing = 2.5.sp)
}

// ── Value Display (holographic style) ──
@Composable
fun HolographicValue(
    label: String,
    value: String,
    color: Color = cosmicCyan,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = textTertiary, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color,
            letterSpacing = 0.5.sp)
    }
}

// ── Stat Item ──
@Composable
fun StatItem(label: String, value: String, color: Color = textPrimary, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label.uppercase(), color = textTertiary, fontSize = 11.sp, letterSpacing = 1.sp)
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ── Premium TextField ──
@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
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
}
