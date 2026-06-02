package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.data.MockData
import br.fiap.spacemining.data.StatusLote
import br.fiap.spacemining.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoteDetalheScreen(loteId: String, onVoltar: () -> Unit) {
    val lote = MockData.lotes.find { it.id == loteId }
    var mostrarDialog by remember { mutableStateOf(false) }

    if (lote == null) {
        Box(Modifier.fillMaxSize().background(primaryDark), contentAlignment = Alignment.Center) {
            Text("Lote não encontrado", color = textSecondary, fontSize = 18.sp)
        }
        return
    }

    val statusColor = when (lote.status) {
        StatusLote.DISPONIVEL -> statusDisponivel
        StatusLote.EM_TRANSITO -> statusTransito
        StatusLote.CRITICO -> statusCritico
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("DETALHE DO LOTE", fontWeight = FontWeight.Bold, letterSpacing = 2.sp) },
            navigationIcon = {
                TextButton(onClick = onVoltar) { Text("  < VOLTAR", color = accentCyan, fontWeight = FontWeight.Bold) }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryDark, titleContentColor = textPrimary))
    }) { padding ->
        Column(Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(primaryDark, surfaceDark)))
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)) {

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                 colors = CardDefaults.cardColors(containerColor = cardDark)) {
                Column(Modifier.padding(20.dp)) {
                    Text(lote.nomeMineral, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                        color = textPrimary, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Missão: ${lote.missao}", color = textSecondary, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.15f)) {
                        Text("STATUS: ${lote.status.name.replace("_", " ")}",
                             modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                             color = statusColor, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                             letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
                    Spacer(Modifier.height(12.dp))

                    DetalheItem("Tipo", lote.tipo)
                    DetalheItem("Peso", "${lote.pesoKg} kg")
                    DetalheItem("Preço/kg", "$${String.format("%,.2f", lote.precoPorKg)}")
                    DetalheItem("Preço Total", "$${String.format("%,.2f", lote.precoTotal)} USD")
                    DetalheItem("Data Estimada", lote.dataEstimada)
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("TELEMETRIA SIMULADA", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                color = accentCyan, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                 colors = CardDefaults.cardColors(containerColor = cardDark)) {
                Column(Modifier.padding(16.dp)) {
                    TelemetriaLinha("Temperatura", "-45°C", "Operacional")
                    TelemetriaLinha("Pressão Interna", "1.02 atm", "Estável")
                    TelemetriaLinha("Distância da Terra", "384.400 km", "Nominal")
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = { mostrarDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = neonGreen),
                shape = RoundedCornerShape(14.dp),
                enabled = lote.status == StatusLote.DISPONIVEL) {
                Text(if (lote.status == StatusLote.DISPONIVEL) "CONFIRMAR COMPRA"
                     else "INDISPONÍVEL", fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                     color = primaryDark)
            }
        }
    }

    if (mostrarDialog) {
        AlertDialog(onDismissRequest = { mostrarDialog = false },
            title = { Text("CONFIRMAR AQUISIÇÃO", fontWeight = FontWeight.Bold, color = textPrimary,
                letterSpacing = 1.sp) },
            text = {
                Column {
                    Text("Resumo da aquisição:", color = textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Text("• Mineral: ${lote.nomeMineral}", color = textPrimary)
                    Text("• Missão: ${lote.missao}", color = textPrimary)
                    Text("• Peso: ${lote.pesoKg} kg", color = textPrimary)
                    Text("• Valor: $${String.format("%,.2f", lote.precoTotal)} USD",
                        color = goldAccent, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarDialog = false }) {
                    Text("COMPRAR", color = neonGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialog = false }) {
                    Text("CANCELAR", color = textSecondary)
                }
            },
            containerColor = cardDark, titleContentColor = textPrimary,
            textContentColor = textSecondary)
    }
}

@Composable
private fun DetalheItem(label: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label.uppercase(), color = textSecondary, fontSize = 12.sp, letterSpacing = 1.sp)
        Text(valor, color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun TelemetriaLinha(parametro: String, valor: String, status: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(parametro, color = textSecondary, fontSize = 13.sp)
        Text("$valor • $status", color = neonGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
