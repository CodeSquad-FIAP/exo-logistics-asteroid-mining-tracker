package br.fiap.spacemining.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.MockData
import br.fiap.spacemining.data.StatusLote
import br.fiap.spacemining.data.UserSession
import br.fiap.spacemining.data.api.LanceResponse
import br.fiap.spacemining.ui.components.*
import br.fiap.spacemining.ui.theme.*
import br.fiap.spacemining.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.delay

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
    var showSuccessPopup by remember { mutableStateOf(false) }
    var lastAcquiredInfo by remember { mutableStateOf("") }
    var showLancePopup by remember { mutableStateOf(false) }
    var lastLanceInfo by remember { mutableStateOf("") }
    var showEncerrarPopup by remember { mutableStateOf(false) }
    var encerrarMsg by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val lances by viewModel.lancesAtuais.collectAsState()
    val maiorLance by viewModel.maiorLance.collectAsState()
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(loteId) {
        isLoading = true
        // Busca direta no MockData pelo ID string
        val encontrado = MockData.lotes.find { it.id == loteId }
        if (encontrado != null) {
            lote = encontrado; isLoading = false; showContent = true
        } else {
            val cached = viewModel.lotesFiltrados.value.find { it.id == loteId }
            if (cached != null) {
                lote = cached; isLoading = false; showContent = true
            } else {
                viewModel.buscarLotePorId(loteId) { r ->
                    lote = r; isLoading = false; showContent = true
                }
            }
        }
    }

    LaunchedEffect(snackbarMsg) { snackbarMsg?.let { snackbarHostState.showSnackbar(it); snackbarMsg = null } }

    val fadeAnim by animateFloatAsState(targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(500), label = "fade")

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { scaffoldPadding ->
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(spaceBlack, spaceDark)))) {
            SpaceBackground()

            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = cosmicBlue, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                }
                lote == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Lote nao encontrado", color = textPrimary, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(16.dp))
                        PremiumButton(onClick = onVoltar, text = "VOLTAR")
                    }
                }
                else -> {
                    val loteAtual = lote!!
                    val statusColor = when (loteAtual.status) {
                        StatusLote.DISPONIVEL -> stGreen; StatusLote.EM_LEILAO -> cosmicViolet
                        StatusLote.EM_TRANSITO -> stYellow; StatusLote.CRITICO -> stRed
                    }
                    val statusLabel = when (loteAtual.status) {
                        StatusLote.DISPONIVEL -> "DISPONIVEL"; StatusLote.EM_LEILAO -> "EM LEILAO"
                        StatusLote.EM_TRANSITO -> "EM TRANSITO"; StatusLote.CRITICO -> "CRITICO"
                    }

                    Column(Modifier.fillMaxSize().padding(scaffoldPadding).alpha(fadeAnim)) {
                        // Custom Top bar
                        Surface(color = spaceDark.copy(alpha = 0.9f)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = onVoltar) { Text("← Voltar", color = cosmicBlue, fontSize = 13.sp) }
                                Spacer(Modifier.weight(1f))
                                Text("DETALHE", fontWeight = FontWeight.Light, color = textPrimary,
                                    letterSpacing = 3.sp, fontSize = 13.sp)
                                Spacer(Modifier.weight(1f))
                                Spacer(Modifier.width(80.dp))
                            }
                        }

                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
                            // Hero Card
                            GlassCard(Modifier.fillMaxWidth(), borderColor = statusColor.copy(alpha = 0.3f),
                                gradient = listOf(spaceCard, spaceCardLight)) {
                                Text(loteAtual.nomeMineral, fontSize = 26.sp, fontWeight = FontWeight.Light,
                                    color = textPrimary, letterSpacing = 1.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(loteAtual.missao, color = textSecondary, fontSize = 13.sp)
                                Spacer(Modifier.height(16.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = statusColor.copy(alpha = 0.12f)) {
                                        Text(statusLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
                                Spacer(Modifier.height(12.dp))
                                StatItem("Tipo", loteAtual.tipo)
                                StatItem("Peso", "%,.1f".format(loteAtual.pesoKg) + " kg")
                                StatItem("Preco/kg", "$ " + "%,.2f".format(loteAtual.precoPorKg))
                                StatItem("Preco Total", "$ " + "%,.2f".format(loteAtual.precoTotal) + " USD", cosmicCyan)
                                StatItem("Previsao", loteAtual.dataEstimada)
                            }

                            Spacer(Modifier.height(16.dp))

                            // Dashboard
                            SectionTitle("MONITORAMENTO")
                            Spacer(Modifier.height(8.dp))
                            GlassCard(Modifier.fillMaxWidth(), gradient = listOf(spaceCard, spaceCardLight)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Telemetria ao vivo", color = textPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                        Text("Temperatura, integridade, altitude", color = textTertiary, fontSize = 11.sp)
                                    }
                                    PremiumButton(onClick = { onAbrirDashboard(loteAtual.id, loteAtual.nomeMineral) },
                                        text = "DASHBOARD", color = cosmicCyan)
                                }
                            }

                            // Leilao - disponivel para todos os lotes
                                Spacer(Modifier.height(20.dp))
                                SectionTitle("LEILAO ATIVO")
                                Spacer(Modifier.height(8.dp))

                                GlassCard(Modifier.fillMaxWidth(), borderColor = cosmicViolet.copy(alpha = 0.3f)) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                        Text("MAIOR LANCE", fontSize = 9.sp, color = textTertiary, letterSpacing = 2.sp)
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            if (maiorLance != null) "$ " + "%,.2f".format(maiorLance!!.valor) + " USD"
                                            else "Aguardando lances...",
                                            fontSize = 24.sp, fontWeight = FontWeight.Light, color = if (maiorLance != null) cosmicCyan else textTertiary)
                                        if (maiorLance != null) {
                                            Text("por ${maiorLance!!.nomeInvestidor ?: "desconhecido"}",
                                                color = textSecondary, fontSize = 12.sp)
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text("Minimo: $ " + "%,.2f".format(loteAtual.precoTotal) + " USD",
                                            fontSize = 10.sp, color = textTertiary)
                                    }
                                }

                                if (lances.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                    SectionTitle("LANCES (${lances.size})")
                                    Spacer(Modifier.height(8.dp))
                                    lances.forEach { lance ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                            .background(glassWhite, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(lance.nomeInvestidor ?: "Investidor", color = textPrimary,
                                                    fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                                Text(lance.dtLance.take(16), color = textTertiary, fontSize = 10.sp)
                                            }
                                            Text("$ " + "%,.2f".format(lance.valor) + " USD",
                                                color = cosmicCyan, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                if (UserSession.isLoggedIn) {
                                    PremiumButton(onClick = { mostrarLanceDialog = true },
                                        modifier = Modifier.fillMaxWidth(), text = "DAR LANCE", color = cosmicViolet)
                                } else {
                                    Text("Faca login para dar lances", color = textTertiary, fontSize = 11.sp,
                                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                }

                                if (lances.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    GlassOutlinedButton(onClick = {
                                        viewModel.finalizarLeilao(2) { ok, msg ->
                                            encerrarMsg = msg
                                            showEncerrarPopup = true
                                            if (ok) lote = loteAtual.copy(status = StatusLote.EM_TRANSITO)
                                        }
                                    }, modifier = Modifier.fillMaxWidth(), text = "ENCERRAR LEILAO", color = stOrange)
                                }
                            // Compra - disponivel para todos os lotes
                            Spacer(Modifier.height(16.dp))
                            PremiumButton(onClick = { mostrarDialog = true },
                                modifier = Modifier.fillMaxWidth(), text = "ADQUIRIR LOTE", color = stGreen)

                            Spacer(Modifier.height(32.dp))
                        }
                    }
                }
            }

            // Dialogs
            if (mostrarDialog) AlertDialog(onDismissRequest = { mostrarDialog = false },
                title = { Text("CONFIRMAR", fontWeight = FontWeight.Light, color = textPrimary, letterSpacing = 2.sp) },
                text = { Column {
                    Text("Resumo da aquisicao:", color = textTertiary, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("• ${lote!!.nomeMineral} — ${lote!!.missao}", color = textPrimary, fontSize = 13.sp)
                    Text("• ${"%,.1f".format(lote!!.pesoKg)} kg", color = textPrimary, fontSize = 13.sp)
                    Text("• $ " + "%,.2f".format(lote!!.precoTotal) + " USD", color = cosmicCyan, fontWeight = FontWeight.Bold)
                } },
                confirmButton = { TextButton(onClick = {
                    val nome = lote!!.nomeMineral
                    val total = lote!!.precoTotal
                    val mission = lote!!.missao
                    val peso = lote!!.pesoKg
                    lastAcquiredInfo = "$nome|$peso|$mission|$total"
                    showSuccessPopup = true
                    lote = lote!!.copy(status = StatusLote.EM_TRANSITO)
                    mostrarDialog = false
                }) { Text("CONFIRMAR", color = stGreen) }},
                dismissButton = { TextButton(onClick = { mostrarDialog = false }) { Text("CANCELAR", color = textTertiary) }},
                containerColor = spaceCard, titleContentColor = textPrimary, textContentColor = textSecondary)

            // ── Success Popup ──
            if (showSuccessPopup) {
                AlertDialog(
                    onDismissRequest = { showSuccessPopup = false },
                    containerColor = spaceCard,
                    shape = RoundedCornerShape(24.dp),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Spacer(Modifier.height(8.dp))
                            Text("✅", fontSize = 36.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("LOTE ADQUIRIDO!",
                                fontWeight = FontWeight.Light, color = stGreen,
                                letterSpacing = 2.sp, fontSize = 18.sp)
                        }
                    },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            val parts = lastAcquiredInfo.split("|")
                            if (parts.size >= 2) {
                                Text(parts[0], fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                                Spacer(Modifier.height(4.dp))
                                Text(if (parts.size >= 3) parts[2] else "", color = textSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
                                Spacer(Modifier.height(8.dp))
                                Text("Peso: " + parts.getOrElse(1) { "0" } + " kg", color = textPrimary, fontSize = 13.sp)
                                Spacer(Modifier.height(4.dp))
                                if (parts.size >= 4) {
                                    Text("Total: \$ " + "%,.2f".format(parts[3].toDoubleOrNull() ?: 0.0) + " USD",
                                        color = cosmicCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Spacer(Modifier.height(8.dp))
                                Surface(shape = RoundedCornerShape(6.dp), color = stYellow.copy(alpha = 0.12f)) {
                                    Text("EM TRANSITO", fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
                                        color = stYellow, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showSuccessPopup = false },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = stGreen)
                        ) {
                            Text("FECHAR", fontWeight = FontWeight.Medium, letterSpacing = 2.sp, fontSize = 13.sp)
                        }
                    }
                )
            }
            // ── Lance Success Popup ──
            if (showLancePopup) {
                AlertDialog(
                    onDismissRequest = { showLancePopup = false },
                    containerColor = spaceCard,
                    shape = RoundedCornerShape(24.dp),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Spacer(Modifier.height(8.dp))
                            Text("LANCE", fontSize = 36.sp, color = cosmicViolet)
                            Spacer(Modifier.height(8.dp))
                            Text("LANCE REGISTRADO!",
                                fontWeight = FontWeight.Light, color = cosmicViolet,
                                letterSpacing = 2.sp, fontSize = 18.sp)
                        }
                    },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            val valor = lastLanceInfo.toDoubleOrNull() ?: 0.0
                            Text("Valor do lance:", color = textTertiary, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("$ " + "%,.2f".format(valor) + " USD",
                                fontSize = 24.sp, fontWeight = FontWeight.Light, color = cosmicCyan,
                                letterSpacing = 1.sp)
                            Spacer(Modifier.height(8.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = cosmicViolet.copy(alpha = 0.12f)) {
                                Text("AGUARDANDO CONFIRMACAO", fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
                                    color = cosmicViolet, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showLancePopup = false },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = cosmicViolet)
                        ) {
                            Text("FECHAR", fontWeight = FontWeight.Medium, letterSpacing = 2.sp, fontSize = 13.sp)
                        }
                    }
                )
            }
            // ── Encerrar Leilao Popup ──
            if (showEncerrarPopup) {
                AlertDialog(
                    onDismissRequest = { showEncerrarPopup = false },
                    containerColor = spaceCard,
                    shape = RoundedCornerShape(24.dp),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Spacer(Modifier.height(8.dp))
                            Text("\u2705", fontSize = 36.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("LEILAO ENCERRADO!",
                                fontWeight = FontWeight.Light, color = stGreen,
                                letterSpacing = 2.sp, fontSize = 18.sp)
                        }
                    },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Spacer(Modifier.height(4.dp))
                            Text(encerrarMsg, color = textSecondary, fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = stYellow.copy(alpha = 0.12f)) {
                                Text("EM TRANSITO", fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
                                    color = stYellow, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showEncerrarPopup = false },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = stGreen)
                        ) {
                            Text("FECHAR", fontWeight = FontWeight.Medium, letterSpacing = 2.sp)
                        }
                    }
                )
            }


            if (mostrarLanceDialog) AlertDialog(onDismissRequest = { mostrarLanceDialog = false },
                title = { Text("DAR LANCE", fontWeight = FontWeight.Light, color = textPrimary, letterSpacing = 2.sp) },
                text = { Column {
                    Text("Lote: ${lote!!.nomeMineral} — ${lote!!.missao}", color = textTertiary, fontSize = 12.sp)
                    Text("Minimo: $ " + "%,.2f".format(maiorLance?.valor?.plus(1) ?: lote!!.precoTotal) + " USD",
                        color = cosmicCyan, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    PremiumTextField(value = valorLance, onValueChange = { valorLance = it },
                        label = "Valor (USD)", keyboardType = KeyboardType.Decimal)
                } },
                confirmButton = {
                    TextButton(onClick = {
                        val valor = valorLance.toDoubleOrNull()
                        if (valor != null && valor > 0) {
                            if (!UserSession.isLoggedIn) {
                                snackbarMsg = "Faca login para dar lances"
                            } else {
                                viewModel.criarLance(1, UserSession.investidorId, valor) { ok, msg ->
                                    if (ok) {
                                        lastLanceInfo = "$valor"
                                        showLancePopup = true
                                    } else {
                                        snackbarMsg = msg
                                    }
                                    mostrarLanceDialog = false; valorLance = ""
                                }
                            }
                        } else snackbarMsg = "Valor invalido"
                    }) { Text("REGISTRAR", color = cosmicViolet) }
                },
                dismissButton = { TextButton(onClick = { mostrarLanceDialog = false }) { Text("CANCELAR", color = textTertiary) }},
                containerColor = spaceCard, titleContentColor = textPrimary, textContentColor = textSecondary)

            

            // ── Success Popup ──
            if (showSuccessPopup) {
                AlertDialog(
                    onDismissRequest = { showSuccessPopup = false },
                    containerColor = spaceCard,
                    shape = RoundedCornerShape(20.dp),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("✅", fontSize = 40.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("LOTE ADQUIRIDO!",
                                fontWeight = FontWeight.Light, color = stGreen,
                                letterSpacing = 3.sp, fontSize = 20.sp)
                        }
                    },
                    text = {
                        val parts = lastAcquiredInfo.split("|")
                        if (parts.size == 4) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
                                Spacer(Modifier.height(12.dp))
                                Text(parts[0], fontSize = 22.sp, fontWeight = FontWeight.Medium,
                                    color = textPrimary, letterSpacing = 1.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(parts[2], color = textSecondary, fontSize = 13.sp)
                                Spacer(Modifier.height(16.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Peso:", color = textTertiary, fontSize = 13.sp)
                                    Text("${"%,.1f".format(parts[1].toDoubleOrNull() ?: 0.0)} kg",
                                        color = textPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total:", color = textTertiary, fontSize = 13.sp)
                                    Text("\$ ${"%,.2f".format(parts[3].toDoubleOrNull() ?: 0.0)} USD",
                                        color = cosmicCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Spacer(Modifier.height(8.dp))
                                Surface(shape = RoundedCornerShape(6.dp), color = stYellow.copy(alpha = 0.12f)) {
                                    Text("EM TRANSITO", fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                                        color = stYellow,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showSuccessPopup = false },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = stGreen)
                        ) {
                            Text("FECHAR", fontWeight = FontWeight.Medium, letterSpacing = 2.sp)
                        }
                    }
                )
            }
            }
    }
}
