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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.StatusLote
import br.fiap.spacemining.ui.theme.*
import br.fiap.spacemining.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoteDetalheScreen(loteId: String, onVoltar: () -> Unit,
                      viewModel: MarketplaceViewModel) {
    var lote by remember { mutableStateOf<Lote?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var mostrarDialog by remember { mutableStateOf(false) }

    // Carrega o lote do ViewModel (que busca da API ou fallback MockData)
    LaunchedEffect(loteId) {
        isLoading = true
        // Primeiro tenta no cache do ViewModel
        val cached = viewModel.lotesFiltrados.value.find { it.id == loteId }
        if (cached != null) {
            lote = cached
            isLoading = false
        } else {
            // Tenta buscar via API
            viewModel.buscarLotePorId(loteId) { resultado ->
                lote = resultado
                isLoading = false
            }
        }
    }

    when {
        isLoading -> {
            Box(Modifier.fillMaxSize().background(primaryDark), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = accentCyan, strokeWidth = 2.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("CARREGANDO...", color = textSecondary, fontSize = 12.sp, letterSpacing = 2.sp)
                }
            }
        }
        lote == null -> {
            Box(Modifier.fillMaxSize().background(primaryDark), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Text("⚠️", fontSize = 40.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Lote não encontrado", color = textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("ID: $loteId", color = textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onVoltar,
                        colors = ButtonDefaults.buttonColors(containerColor = accentBlue)) {
                        Text("VOLTAR", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        else -> {
            val loteAtual = lote!!
            val statusColor = when (loteAtual.status) {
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

                    // Card principal
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                         colors = CardDefaults.cardColors(containerColor = cardDark)) {
                        Column(Modifier.padding(20.dp)) {
                            Text(loteAtual.nomeMineral, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                                color = textPrimary, letterSpacing = 1.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("Missão: ${loteAtual.missao}", color = textSecondary, fontSize = 14.sp)
                            Spacer(Modifier.height(16.dp))
                            Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.15f)) {
                                Text("STATUS: ${statusText(loteAtual.status)}",
                                     modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                     color = statusColor, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                     letterSpacing = 1.sp)
                            }
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
                            Spacer(Modifier.height(12.dp))

                            DetalheItem("Tipo", loteAtual.tipo)
                            DetalheItem("Peso", "%,.1f".format(loteAtual.pesoKg) + " kg")
                            DetalheItem("Preço/kg", "$ " + "%,.2f".format(loteAtual.precoPorKg))
                            DetalheItem("Preço Total", "$ " + "%,.2f".format(loteAtual.precoTotal) + " USD")
                            DetalheItem("Data Estimada", loteAtual.dataEstimada)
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
                        enabled = loteAtual.status == StatusLote.DISPONIVEL) {
                        Text(if (loteAtual.status == StatusLote.DISPONIVEL) "CONFIRMAR COMPRA"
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
                            Text("• Mineral: ${loteAtual.nomeMineral}", color = textPrimary)
                            Text("• Missão: ${loteAtual.missao}", color = textPrimary)
                            Text("• Peso: ${"%,.1f".format(loteAtual.pesoKg)} kg", color = textPrimary)
                            Text("• Valor: $" + "%,.2f".format(loteAtual.precoTotal) + " USD",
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

private fun statusText(status: StatusLote): String = when (status) {
    StatusLote.DISPONIVEL -> "DISPONÍVEL"
    StatusLote.EM_TRANSITO -> "EM TRÂNSITO"
    StatusLote.CRITICO -> "CRÍTICO"
}
