package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Lote não encontrado", color = Color.Gray, fontSize = 18.sp)
        }
        return
    }

    val statusColor = when (lote.status) {
        StatusLote.DISPONIVEL -> statusDisponivel
        StatusLote.EM_TRANSITO -> statusTransito
        StatusLote.CRITICO -> statusCritico
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Detalhe do Lote") },
            navigationIcon = { TextButton(onClick = onVoltar) { Text("< Voltar", color = accentBlue) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryDark,
                titleContentColor = Color.White))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                 colors = CardDefaults.cardColors(containerColor = primaryDark)) {
                Column(Modifier.padding(20.dp)) {
                    Text(lote.nomeMineral, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Missão: ${lote.missao}", color = Color.LightGray, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.2f)) {
                        Text("Status: ${lote.status.name.replace("_", " ")}",
                             modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                             color = statusColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    DetalheItem("Tipo", lote.tipo)
                    DetalheItem("Peso", "${lote.pesoKg} kg")
                    DetalheItem("Preço/kg", "$${String.format("%,.2f", lote.precoPorKg)}")
                    DetalheItem("Preço Total", "$${String.format("%,.2f", lote.precoTotal)} USD")
                    DetalheItem("Data Estimada", lote.dataEstimada)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Telemetria Simulada", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = goldAccent)
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                 colors = CardDefaults.cardColors(containerColor = primaryDark)) {
                Column(Modifier.padding(16.dp)) {
                    TelemetriaLinha("Temperatura", "-45°C")
                    TelemetriaLinha("Pressão Interna", "1.02 atm")
                    TelemetriaLinha("Distância da Terra", "384.400 km")
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = { mostrarDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = statusDisponivel),
                shape = RoundedCornerShape(12.dp),
                enabled = lote.status == StatusLote.DISPONIVEL) {
                Text(if (lote.status == StatusLote.DISPONIVEL) "Confirmar Compra"
                     else "Indisponível para compra",
                     fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (mostrarDialog) {
        AlertDialog(onDismissRequest = { mostrarDialog = false },
            title = { Text("Confirmar aquisição", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Resumo da aquisição:")
                    Spacer(Modifier.height(8.dp))
                    Text("• Mineral: ${lote.nomeMineral}")
                    Text("• Missão: ${lote.missao}")
                    Text("• Peso: ${lote.pesoKg} kg")
                    Text("• Valor: $${String.format("%,.2f", lote.precoTotal)} USD")
                }
            },
            confirmButton = { TextButton(onClick = { mostrarDialog = false }) { Text("Comprar", color = statusDisponivel) } },
            dismissButton = { TextButton(onClick = { mostrarDialog = false }) { Text("Cancelar", color = Color.Gray) } },
            containerColor = primaryDark, titleContentColor = Color.White,
            textContentColor = Color.LightGray)
    }
}

@Composable
private fun DetalheItem(label: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(valor, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun TelemetriaLinha(parametro: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(parametro, color = Color.LightGray, fontSize = 14.sp)
        Text("$valor • Operacional", color = statusDisponivel, fontSize = 14.sp)
    }
}
