package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.StatusLote
import br.fiap.spacemining.data.UserSession
import br.fiap.spacemining.data.api.LanceResponse
import br.fiap.spacemining.ui.theme.*
import br.fiap.spacemining.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoteDetalheScreen(loteId: String, onVoltar: () -> Unit,
                      viewModel: MarketplaceViewModel,
                      onAbrirDashboard: (String, String) -> Unit = { _, _ -> }) {
    var lote by remember { mutableStateOf<Lote?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var mostrarDialog by remember { mutableStateOf(false) }
    var mostrarLanceDialog by remember { mutableStateOf(false) }
    var valorLance by remember { mutableStateOf("") }
    var snackbarMsg by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val lances by viewModel.lancesAtuais.collectAsState()
    val maiorLance by viewModel.maiorLance.collectAsState()

    // Carrega o lote
    LaunchedEffect(loteId) {
        isLoading = true
        val cached = viewModel.lotesFiltrados.value.find { it.id == loteId }
        if (cached != null) {
            lote = cached
            isLoading = false
            val idNum = cached.id.toIntOrNull()
            if (idNum != null && cached.status == StatusLote.EM_LEILAO) {
                viewModel.carregarLances(idNum)
            }
        } else {
            viewModel.buscarLotePorId(loteId) { resultado ->
                lote = resultado
                isLoading = false
                val idNum = resultado?.id?.toIntOrNull()
                if (idNum != null && resultado?.status == StatusLote.EM_LEILAO) {
                    viewModel.carregarLances(idNum)
                }
            }
        }
    }

    // Snackbar para mensagens
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMsg = null
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { scaffoldPadding ->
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
                        Text("Lote nao encontrado", color = textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onVoltar, colors = ButtonDefaults.buttonColors(containerColor = accentBlue)) {
                            Text("VOLTAR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            else -> {
                val loteAtual = lote!!
                val statusColor = when (loteAtual.status) {
                    StatusLote.DISPONIVEL -> statusDisponivel
                    StatusLote.EM_LEILAO -> accentPurple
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

                        // Card do Lote
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                             colors = CardDefaults.cardColors(containerColor = cardDark)) {
                            Column(Modifier.padding(20.dp)) {
                                Text(loteAtual.nomeMineral, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                                    color = textPrimary, letterSpacing = 1.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("Missao: ${loteAtual.missao}", color = textSecondary, fontSize = 14.sp)
                                Spacer(Modifier.height(16.dp))
                                Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.15f)) {
                                    Text(statusText(loteAtual.status),
                                         modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                         color = statusColor, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                         letterSpacing = 1.sp)
                                }
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
                                Spacer(Modifier.height(12.dp))

                                DetalheItem("Tipo", loteAtual.tipo)
                                DetalheItem("Peso", "%,.1f".format(loteAtual.pesoKg) + " kg")
                                DetalheItem("Preco/kg", "$ " + "%,.2f".format(loteAtual.precoPorKg))
                                DetalheItem("Preco Total", "$ " + "%,.2f".format(loteAtual.precoTotal) + " USD")
                                DetalheItem("Data Estimada", loteAtual.dataEstimada)
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // ── TELEMETRIA EM TEMPO REAL ──
                        Text("TELEMETRIA EM TEMPO REAL", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                            color = accentCyan, letterSpacing = 2.sp)
                        Spacer(Modifier.height(8.dp))

                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                             colors = CardDefaults.cardColors(containerColor = cardDark)) {
                            Row(Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("Monitoramento ao vivo", color = textPrimary, fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium)
                                    Text("Temperatura, integridade, altitude", color = textSecondary, fontSize = 12.sp)
                                }
                                Button(onClick = { onAbrirDashboard(loteAtual.id, loteAtual.nomeMineral) },
                                    colors = ButtonDefaults.buttonColors(containerColor = accentCyan),
                                    shape = RoundedCornerShape(10.dp)) {
                                    Text("ABRIR DASHBOARD", fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp, color = primaryDark)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))

                        // ── SECAO DE LEILAO ──
                        if (loteAtual.status == StatusLote.EM_LEILAO) {
                            Text("LEILAO ATIVO", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                color = accentPurple, letterSpacing = 2.sp)
                            Spacer(Modifier.height(8.dp))

                            // Maior lance em destaque
                            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                                 colors = CardDefaults.cardColors(containerColor = cardDark),
                                 border = androidx.compose.foundation.BorderStroke(1.dp, accentPurple.copy(alpha = 0.3f))) {
                                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("MAIOR LANCE", fontSize = 11.sp, color = textSecondary, letterSpacing = 2.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        if (maiorLance != null) "$ " + "%,.2f".format(maiorLance!!.valor) + " USD"
                                        else "Nenhum lance ainda",
                                        fontSize = 24.sp, fontWeight = FontWeight.Bold,
                                        color = if (maiorLance != null) goldAccent else textSecondary
                                    )
                                    if (maiorLance != null) {
                                        Text("por ${maiorLance!!.nomeInvestidor ?: "desconhecido"}",
                                            fontSize = 12.sp, color = textSecondary)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("Lance minimo: $ " + "%,.2f".format(loteAtual.precoTotal) + " USD",
                                        fontSize = 11.sp, color = textSecondary)
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Lista de lances
                            if (lances.isNotEmpty()) {
                                Text("HISTORICO DE LANCES (${lances.size})", fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold, color = textSecondary, letterSpacing = 1.sp)
                                Spacer(Modifier.height(8.dp))
                                lances.forEach { lance ->
                                    Card(Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                         shape = RoundedCornerShape(10.dp),
                                         colors = CardDefaults.cardColors(containerColor = cardDark.copy(alpha = 0.7f))) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(lance.nomeInvestidor ?: "Investidor", color = textPrimary,
                                                    fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                                Text(formatarData(lance.dtLance), color = textSecondary, fontSize = 11.sp)
                                            }
                                            Text("$ " + "%,.2f".format(lance.valor) + " USD",
                                                color = goldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Botoes de leilao
                            if (UserSession.isLoggedIn) {
                                Button(onClick = { mostrarLanceDialog = true },
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = accentPurple),
                                    shape = RoundedCornerShape(14.dp)) {
                                    Text("DAR LANCE", fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                                        color = Color.White)
                                }
                            } else {
                                Text("Faça login para dar lances", color = textSecondary, fontSize = 12.sp,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }

                            // Botao finalizar (simulado - qualquer usuario logado pode finalizar para demonstracao)
                            if (lances.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = {
                                    val idNum = loteAtual.id.toIntOrNull()
                                    if (idNum != null) {
                                        viewModel.finalizarLeilao(idNum) { ok, msg ->
                                            snackbarMsg = msg
                                            if (ok) {
                                                lote = loteAtual.copy(status = StatusLote.EM_TRANSITO)
                                            }
                                        }
                                    }
                                },
                                    modifier = Modifier.fillMaxWidth().height(44.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = statusCritico),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, statusCritico.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(14.dp)) {
                                    Text("ENCERRAR LEILAO", fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                                        fontSize = 12.sp)
                                }
                            }
                        }

                        // ── BOTAO DE COMPRA (para lotes DISPONIVEL) ──
                        if (loteAtual.status == StatusLote.DISPONIVEL) {
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { mostrarDialog = true },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = neonGreen),
                                shape = RoundedCornerShape(14.dp)) {
                                Text("CONFIRMAR COMPRA", fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                                    color = primaryDark)
                            }
                        }
                    }
                }

                // Dialog de confirmacao de compra
                if (mostrarDialog) {
                    AlertDialog(onDismissRequest = { mostrarDialog = false },
                        title = { Text("CONFIRMAR AQUISICAO", fontWeight = FontWeight.Bold, color = textPrimary) },
                        text = {
                            Column {
                                Text("Resumo da aquisicao:", color = textSecondary)
                                Spacer(Modifier.height(8.dp))
                                Text("• Mineral: ${loteAtual.nomeMineral}", color = textPrimary)
                                Text("• Missao: ${loteAtual.missao}", color = textPrimary)
                                Text("• Peso: ${"%,.1f".format(loteAtual.pesoKg)} kg", color = textPrimary)
                                Text("• Valor: $ " + "%,.2f".format(loteAtual.precoTotal) + " USD",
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

                // Dialog de lance
                if (mostrarLanceDialog) {
                    val idNum = loteAtual.id.toIntOrNull() ?: 0
                    AlertDialog(onDismissRequest = { mostrarLanceDialog = false },
                        title = { Text("DAR LANCE", fontWeight = FontWeight.Bold, color = textPrimary) },
                        text = {
                            Column {
                                Text("Lote: ${loteAtual.nomeMineral}", color = textSecondary, fontSize = 13.sp)
                                Text("Missao: ${loteAtual.missao}", color = textSecondary, fontSize = 13.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("Lance minimo: $ " + "%,.2f".format(
                                    maiorLance?.valor?.plus(1) ?: loteAtual.precoTotal) + " USD",
                                    color = goldAccent, fontSize = 12.sp)
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(value = valorLance, onValueChange = { valorLance = it },
                                    label = { Text("Valor do lance (USD)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentPurple, unfocusedBorderColor = glassBorder,
                                        focusedLabelColor = accentPurple, unfocusedLabelColor = textSecondary,
                                        focusedTextColor = textPrimary, unfocusedTextColor = textPrimary))
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val valor = valorLance.toDoubleOrNull()
                                if (valor != null && valor > 0 && UserSession.isLoggedIn) {
                                    viewModel.criarLance(idNum, UserSession.investidorId, valor) { ok, msg ->
                                        snackbarMsg = msg
                                        mostrarLanceDialog = false
                                        valorLance = ""
                                    }
                                } else {
                                    snackbarMsg = "Valor invalido ou usuario nao logado"
                                }
                            }) {
                                Text("REGISTRAR LANCE", color = accentPurple, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarLanceDialog = false }) {
                                Text("CANCELAR", color = textSecondary)
                            }
                        },
                        containerColor = cardDark, titleContentColor = textPrimary,
                        textContentColor = textSecondary)
                }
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

private fun statusText(status: StatusLote): String = when (status) {
    StatusLote.DISPONIVEL -> "DISPONIVEL"
    StatusLote.EM_LEILAO -> "EM LEILAO"
    StatusLote.EM_TRANSITO -> "EM TRANSITO"
    StatusLote.CRITICO -> "CRITICO"
}

private fun formatarData(iso: String): String {
    return try {
        iso.substring(0, 10) + " " + iso.substring(11, 16) + " UTC"
    } catch (e: Exception) {
        iso.take(16)
    }
}
