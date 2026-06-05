package br.fiap.spacemining.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.data.api.TelemetriaRepository
import br.fiap.spacemining.data.api.TelemetriaResponse
import br.fiap.spacemining.ui.components.*
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelemetriaDashboardScreen(loteId: String, loteNome: String, onVoltar: () -> Unit) {
    val repo = remember { TelemetriaRepository() }
    var leituras by remember { mutableStateOf<List<TelemetriaResponse>>(emptyList()) }
    var refreshTrigger by remember { mutableStateOf(0) }
    val idNum = loteId.toIntOrNull() ?: 1

    LaunchedEffect(refreshTrigger) {
        val initial = repo.getUltimasLeituras(idNum, 20)
        initial.onSuccess { leituras = it }
        while (true) {
            delay(3000)
            val r = repo.getUltimasLeituras(idNum, 20)
            r.onSuccess { leituras = it }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(spaceBlack, spaceDark)))) {
        SpaceBackground()

        Column(Modifier.fillMaxSize()) {
            // Top
            Surface(color = spaceDark.copy(alpha = 0.9f)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onVoltar) { Text("← Voltar", color = cosmicBlue, fontSize = 13.sp) }
                    Spacer(Modifier.weight(1f))
                    Text("TELEMETRIA", fontWeight = FontWeight.Light, color = textPrimary, letterSpacing = 3.sp, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(80.dp))
                }
            }

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
                // Header
                Text(loteNome, fontSize = 22.sp, fontWeight = FontWeight.Light, color = textPrimary, letterSpacing = 1.sp)
                Text("Lote #$loteId  ·  Atualizando a cada 3s", fontSize = 11.sp, color = textTertiary)
                Spacer(Modifier.height(16.dp))

                if (leituras.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = cosmicCyan, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Aguardando dados do sensor...", color = textSecondary, fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Execute: python sensor_simulator.py --stream --api http://localhost:5198",
                                color = cosmicCyan, fontSize = 11.sp, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            PremiumButton(onClick = { refreshTrigger++ }, text = "TENTAR NOVAMENTE")
                        }
                    }
                } else {
                    val ultima = leituras.last()

                    // Status Card
                    val status = ultima.statusSensor ?: "NOMINAL"
                    val stCol = when (status) { "CRITICO" -> stRed; "ATENCAO" -> stOrange; else -> stGreen }
                    val animatedColor by animateColorAsState(targetValue = stCol, label = "st")

                    GlassCard(Modifier.fillMaxWidth(), borderColor = animatedColor.copy(alpha = 0.3f)) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("STATUS DO SENSOR", fontSize = 9.sp, color = textTertiary, letterSpacing = 3.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(status, fontSize = 28.sp, fontWeight = FontWeight.Light, color = animatedColor, letterSpacing = 4.sp)
                            Spacer(Modifier.height(16.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                HolographicValue("TEMPERATURA", "${"%,.0f".format(ultima.temperaturaCelsius ?: 0.0)}°C",
                                    if ((ultima.temperaturaCelsius ?: 0.0) > 1650) stRed else if ((ultima.temperaturaCelsius ?: 0.0) > 1200) stOrange else stGreen)
                                HolographicValue("INTEGRIDADE", "${"%.1f".format(ultima.integridadeEstruturalPct ?: 0.0)}%",
                                    if ((ultima.integridadeEstruturalPct ?: 100.0) < 30) stRed else stGreen)
                                HolographicValue("ALTITUDE", "${"%,.0f".format(ultima.altitudeKm ?: 0.0)} km", cosmicCyan)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Charts row
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Integridade ring
                        GlassCard(Modifier.weight(1f)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text("INTEGRIDADE", fontSize = 9.sp, color = textTertiary, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(12.dp))
                                val integridade = ((ultima.integridadeEstruturalPct ?: 100.0).toFloat() / 100f)
                                val animInt by animateFloatAsState(targetValue = max(0f, min(1f, integridade)), animationSpec = tween(500), label = "int")
                                val intCol = when { animInt < 0.3f -> stRed; animInt < 0.7f -> stOrange; else -> stGreen }
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                                    Canvas(Modifier.size(90.dp)) {
                                        drawArc(color = glassBorder, startAngle = -90f, sweepAngle = 360f,
                                            useCenter = false, style = Stroke(width = 8f, cap = StrokeCap.Round))
                                        drawArc(color = intCol, startAngle = -90f, sweepAngle = animInt * 360f,
                                            useCenter = false, style = Stroke(width = 8f, cap = StrokeCap.Round))
                                    }
                                    Text("${"%.0f".format(animInt * 100)}%", fontSize = 20.sp, fontWeight = FontWeight.Light, color = intCol)
                                }
                            }
                        }
                        // Altitude bar
                        GlassCard(Modifier.weight(1f)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text("ALTITUDE", fontSize = 9.sp, color = textTertiary, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(12.dp))
                                val altMax = 400f; val alt = (ultima.altitudeKm ?: 0.0).toFloat()
                                val animAlt by animateFloatAsState(targetValue = max(0f, min(altMax, alt)), animationSpec = tween(500), label = "alt")
                                Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.size(90.dp)) {
                                    Canvas(Modifier.fillMaxSize()) {
                                        val barH = size.height * (animAlt / altMax)
                                        drawRect(color = glassBorder, topLeft = Offset.Zero, size = size)
                                        drawRect(color = cosmicCyan.copy(alpha = 0.6f),
                                            topLeft = Offset(size.width * 0.25f, size.height - barH),
                                            size = androidx.compose.ui.geometry.Size(size.width * 0.5f, barH))
                                    }
                                    Text("${"%,.0f".format(animAlt.toDouble())} km", fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium, color = cosmicCyan)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Temperature chart
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text("TEMPERATURA", fontSize = 9.sp, color = textTertiary, letterSpacing = 2.sp)
                        Spacer(Modifier.height(12.dp))
                        val temps = leituras.map { it.temperaturaCelsius ?: 0.0 }
                        Canvas(Modifier.fillMaxWidth().height(140.dp)) {
                            val stepX = size.width / max(1, temps.size - 1)
                            val range = 1800.0 - 800.0
                            for (i in 0..4) { val y = size.height * i / 4; drawLine(color = glassBorder, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 0.5f) }
                            val criticoY = size.height * (1f - ((1650.0 - 800.0) / range)).toFloat()
                            drawLine(color = stRed.copy(alpha = 0.25f), start = Offset(0f, criticoY), end = Offset(size.width, criticoY), strokeWidth = 1f)

                            if (temps.size >= 2) {
                                val p = Path()
                                temps.forEachIndexed { i, t ->
                                    val x = (i * stepX).toFloat(); val y = size.height * (1f - ((t - 800.0) / range)).toFloat()
                                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                                }
                                val sp = Path().apply { addPath(p); lineTo(((temps.size - 1) * stepX).toFloat(), size.height); lineTo(0f, size.height); close() }
                                drawPath(sp, Brush.verticalGradient(listOf(cosmicCyan.copy(alpha = 0.15f), cosmicCyan.copy(alpha = 0.0f))))
                                drawPath(p, color = cosmicCyan, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                                temps.forEachIndexed { i, t ->
                                    val x = (i * stepX).toFloat(); val y = size.height * (1f - ((t - 800.0) / range)).toFloat()
                                    drawCircle(if (t > 1650) stRed else cosmicCyan, radius = 3f, center = Offset(x, y))
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("800°C", fontSize = 8.sp, color = textTertiary)
                            Text("1650°C critico", fontSize = 8.sp, color = stRed.copy(alpha = 0.5f))
                            Text("1800°C", fontSize = 8.sp, color = textTertiary)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // History
                    SectionTitle("HISTORICO (${leituras.size})")
                    Spacer(Modifier.height(8.dp))
                    leituras.reversed().forEach { le ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            .background(glassWhite, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(le.dtLeitura.substring(11, 19), color = textTertiary, fontSize = 10.sp)
                            Text("${"%,.0f".format(le.temperaturaCelsius ?: 0.0)}°C", color = if ((le.temperaturaCelsius ?: 0.0) > 1650) stRed else textPrimary, fontSize = 12.sp)
                            Text("${"%.1f".format(le.integridadeEstruturalPct ?: 0.0)}%", color = textPrimary, fontSize = 12.sp)
                            Text("${"%,.0f".format(le.altitudeKm ?: 0.0)}km", color = textPrimary, fontSize = 12.sp)
                            Surface(shape = RoundedCornerShape(3.dp), color = (when (le.statusSensor) { "CRITICO" -> stRed; "ATENCAO" -> stOrange; else -> stGreen }).copy(alpha = 0.15f)) {
                                Text(le.statusSensor ?: "", fontSize = 8.sp, fontWeight = FontWeight.SemiBold,
                                    color = when (le.statusSensor) { "CRITICO" -> stRed; "ATENCAO" -> stOrange; else -> stGreen },
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}
