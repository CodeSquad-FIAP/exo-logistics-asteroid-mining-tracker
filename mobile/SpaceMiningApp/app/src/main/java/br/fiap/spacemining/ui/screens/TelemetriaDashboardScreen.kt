package br.fiap.spacemining.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import br.fiap.spacemining.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelemetriaDashboardScreen(loteId: String, loteNome: String, onVoltar: () -> Unit) {
    val repo = remember { TelemetriaRepository() }
    var leituras by remember { mutableStateOf<List<TelemetriaResponse>>(emptyList()) }
    var isPolling by remember { mutableStateOf(true) }
    var refreshTrigger by remember { mutableStateOf(0) }
    val idNum = loteId.toIntOrNull() ?: 1

    // Polling a cada 3 segundos
    LaunchedEffect(refreshTrigger) {
        // Primeira carga imediata
        val initialResult = repo.getUltimasLeituras(idNum, 20)
        initialResult.onSuccess { leituras = it }

        while (isPolling) {
            delay(3000)
            val result = repo.getUltimasLeituras(idNum, 20)
            result.onSuccess { leituras = it }
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("TELEMETRIA EM TEMPO REAL", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
            navigationIcon = {
                TextButton(onClick = { isPolling = false; onVoltar() }) {
                    Text("  < VOLTAR", color = accentCyan, fontWeight = FontWeight.Bold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryDark, titleContentColor = textPrimary))
    }) { padding ->
        Column(Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(primaryDark, surfaceDark)))
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)) {

            // Header
            Text(loteNome, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            Spacer(Modifier.height(4.dp))
            Text("Lote #$loteId | Atualizando a cada 3s", fontSize = 12.sp, color = textSecondary)
            Spacer(Modifier.height(20.dp))

            if (leituras.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(350.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = accentCyan, strokeWidth = 2.dp)
                        Spacer(Modifier.height(12.dp))
                        Text("Aguardando dados do sensor...", color = textSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Execute o simulador IoT:", color = textSecondary, fontSize = 11.sp)
                        Text("python iot/sensor_simulator.py --stream --api http://localhost:5198",
                            color = accentCyan, fontSize = 11.sp)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { refreshTrigger++ }, colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                            shape = RoundedCornerShape(10.dp)) {
                            Text("TENTAR NOVAMENTE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            } else {
                val ultima = leituras.last()

                // ── Card de Status Atual ──
                StatusAtualCard(ultima)
                Spacer(Modifier.height(16.dp))

                // ── Cards lado a lado ──
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IntegridadeCard(ultima, Modifier.weight(1f))
                    AltitudeCard(ultima, Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))

                // ── Grafico de Temperatura ──
                TemperaturaChart(leituras)
                Spacer(Modifier.height(16.dp))

                // ── Legenda ──
                Text("HISTORICO DE LEITURAS", fontSize = 11.sp, color = textSecondary, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                leituras.reversed().forEach { leitura ->
                    LeituraRow(leitura)
                }
            }
        }
    }
}

@Composable
private fun StatusAtualCard(leitura: TelemetriaResponse) {
    val status = leitura.statusSensor ?: "NOMINAL"
    val statusColor = when (status) {
        "CRITICO" -> statusCritico
        "ATENCAO" -> statusTransito
        else -> neonGreen
    }
    val animatedColor by animateColorAsState(targetValue = statusColor, label = "statusColor")

    val temp = leitura.temperaturaCelsius ?: 0.0
    val tempColor = when {
        temp > 1650 -> statusCritico
        temp > 1200 -> statusTransito
        else -> neonGreen
    }

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
         colors = CardDefaults.cardColors(containerColor = cardDark),
         border = androidx.compose.foundation.BorderStroke(1.dp, animatedColor.copy(alpha = 0.4f))) {
        Column(Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("STATUS DO SENSOR", fontSize = 10.sp, color = textSecondary, letterSpacing = 3.sp)
            Spacer(Modifier.height(8.dp))
            Text(status, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                 color = animatedColor, letterSpacing = 4.sp)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ColunaValor("TEMPERATURA", "${"%,.0f".format(temp)}°C", tempColor)
                ColunaValor("INTEGRIDADE", "${"%.1f".format(leitura.integridadeEstruturalPct ?: 0.0)}%",
                    if ((leitura.integridadeEstruturalPct ?: 100.0) < 30) statusCritico else neonGreen)
                ColunaValor("ALTITUDE", "${"%,.0f".format(leitura.altitudeKm ?: 0.0)} km", accentCyan)
            }
        }
    }
}

@Composable
private fun ColunaValor(label: String, valor: String, cor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = textSecondary, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = cor)
    }
}

@Composable
private fun IntegridadeCard(leitura: TelemetriaResponse, modifier: Modifier) {
    val integridade = (leitura.integridadeEstruturalPct ?: 100.0).toFloat() / 100f
    val animIntegridade by animateFloatAsState(targetValue = max(0f, min(1f, integridade)),
        animationSpec = tween(500), label = "integridade")
    val cor = when {
        animIntegridade < 0.3f -> statusCritico
        animIntegridade < 0.7f -> statusTransito
        else -> neonGreen
    }

    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = cardDark)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("INTEGRIDADE", fontSize = 10.sp, color = textSecondary, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                Canvas(Modifier.size(100.dp)) {
                    val sweep = animIntegridade * 360f
                    // Fundo
                    drawArc(color = glassBorder, startAngle = -90f, sweepAngle = 360f,
                        useCenter = false, style = Stroke(width = 10f, cap = StrokeCap.Round))
                    // Valor
                    drawArc(color = cor, startAngle = -90f, sweepAngle = sweep,
                        useCenter = false, style = Stroke(width = 10f, cap = StrokeCap.Round))
                }
                Text("${"%.0f".format(animIntegridade * 100)}%",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = cor)
            }
        }
    }
}

@Composable
private fun AltitudeCard(leitura: TelemetriaResponse, modifier: Modifier) {
    val altMax = 400f
    val altitude = (leitura.altitudeKm ?: 0.0).toFloat()
    val animAlt by animateFloatAsState(targetValue = max(0f, min(altMax, altitude)),
        animationSpec = tween(500), label = "altitude")

    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = cardDark)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ALTITUDE", fontSize = 10.sp, color = textSecondary, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))
            Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.size(100.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val barHeight = size.height * (animAlt / altMax)
                    drawRect(color = glassBorder, topLeft = Offset.Zero, size = size)
                    drawRect(color = accentCyan.copy(alpha = 0.7f),
                        topLeft = Offset(size.width * 0.2f, size.height - barHeight),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.6f, barHeight))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("${"%,.0f".format(animAlt.toDouble())} km",
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = accentCyan)
        }
    }
}

@Composable
private fun TemperaturaChart(leituras: List<TelemetriaResponse>) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
         colors = CardDefaults.cardColors(containerColor = cardDark)) {
        Column(Modifier.padding(16.dp)) {
            Text("TEMPERATURA — ULTIMAS LEITURAS", fontSize = 10.sp,
                color = textSecondary, letterSpacing = 2.sp)
            Spacer(Modifier.height(12.dp))

            val temps = leituras.map { it.temperaturaCelsius ?: 0.0 }
            val maxTemp = 1800.0
            val minTemp = 800.0

            Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                val stepX = size.width / max(1, temps.size - 1)
                val range = maxTemp - minTemp

                // Grade
                for (i in 0..4) {
                    val y = size.height * i / 4
                    drawLine(color = glassBorder, start = Offset(0f, y), end = Offset(size.width, y),
                        strokeWidth = 0.5f)
                }

                // Linha critica
                val criticoY = size.height * (1f - ((1650.0 - minTemp) / range)).toFloat()
                drawLine(color = statusCritico.copy(alpha = 0.3f),
                    start = Offset(0f, criticoY), end = Offset(size.width, criticoY), strokeWidth = 1f)

                if (temps.size >= 2) {
                    val path = Path()
                    temps.forEachIndexed { i, temp ->
                        val x = (i * stepX).toFloat()
                        val y = size.height * (1f - ((temp - minTemp) / range)).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    // Sombra
                    val shadowPath = Path()
                    shadowPath.addPath(path)
                    shadowPath.lineTo(((temps.size - 1) * stepX).toFloat(), size.height)
                    shadowPath.lineTo(0f, size.height)
                    shadowPath.close()
                    drawPath(shadowPath, Brush.verticalGradient(
                        listOf(accentCyan.copy(alpha = 0.2f), accentCyan.copy(alpha = 0.0f))))

                    // Linha
                    drawPath(path, color = accentCyan, style = Stroke(width = 2.5f, cap = StrokeCap.Round))

                    // Pontos
                    temps.forEachIndexed { i, temp ->
                        val x = (i * stepX).toFloat()
                        val y = size.height * (1f - ((temp - minTemp) / range)).toFloat()
                        val cor = if (temp > 1650) statusCritico else accentCyan
                        drawCircle(cor, radius = 3f, center = Offset(x, y))
                    }
                }
            }

            // Labels
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("800°C", fontSize = 9.sp, color = textSecondary)
                Text("1650°C (critico)", fontSize = 9.sp, color = statusCritico.copy(alpha = 0.6f))
                Text("1800°C", fontSize = 9.sp, color = textSecondary)
            }
        }
    }
}

@Composable
private fun LeituraRow(leitura: TelemetriaResponse) {
    val status = leitura.statusSensor ?: "NOMINAL"
    val statusColor = when (status) {
        "CRITICO" -> statusCritico
        "ATENCAO" -> statusTransito
        else -> neonGreen
    }

    Card(Modifier.fillMaxWidth().padding(vertical = 2.dp), shape = RoundedCornerShape(8.dp),
         colors = CardDefaults.cardColors(containerColor = cardDark.copy(alpha = 0.5f))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text(formatarTimestamp(leitura.dtLeitura), color = textSecondary, fontSize = 11.sp)
            Text("${"%,.0f".format(leitura.temperaturaCelsius ?: 0.0)}°C",
                color = if ((leitura.temperaturaCelsius ?: 0.0) > 1650) statusCritico else textPrimary,
                fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("${"%.1f".format(leitura.integridadeEstruturalPct ?: 0.0)}%",
                color = textPrimary, fontSize = 12.sp)
            Text("${"%,.0f".format(leitura.altitudeKm ?: 0.0)}km",
                color = textPrimary, fontSize = 12.sp)
            Surface(shape = RoundedCornerShape(4.dp), color = statusColor.copy(alpha = 0.2f)) {
                Text(status, fontSize = 9.sp, color = statusColor, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }
    }
}

private fun formatarTimestamp(iso: String): String {
    return try {
        iso.substring(11, 19)
    } catch (e: Exception) {
        iso.take(16)
    }
}
