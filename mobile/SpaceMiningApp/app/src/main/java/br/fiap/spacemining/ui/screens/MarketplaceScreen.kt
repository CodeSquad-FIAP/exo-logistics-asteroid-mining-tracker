package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.ui.components.LoteCard
import br.fiap.spacemining.ui.theme.*
import br.fiap.spacemining.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(navController: NavController,
                       viewModel: MarketplaceViewModel) {
    val lotes by viewModel.lotesFiltrados.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var filtroAtivo by remember { mutableStateOf("Todos") }
    val filtros = listOf("Todos", "Platina", "Helio-3", "Titanio")

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("MERCADO ESPACIAL", fontWeight = FontWeight.Bold, letterSpacing = 2.sp) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = primaryDark, titleContentColor = textPrimary)
        )
    }) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(primaryDark, surfaceDark)))
            .padding(padding)) {

            // Filtros
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filtros.forEach { filtro ->
                    FilterChip(selected = filtroAtivo == filtro,
                        onClick = {
                            filtroAtivo = filtro
                            viewModel.filtrarPorTipo(if (filtro == "Todos") null else filtro)
                        },
                        label = { Text(filtro, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentBlue, selectedLabelColor = Color.White,
                            containerColor = cardDark, labelColor = textSecondary))
                }
            }

            // Conteúdo
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = accentCyan, strokeWidth = 2.dp)
                            Spacer(Modifier.height(12.dp))
                            Text("CARREGANDO LOTES...", color = textSecondary, fontSize = 12.sp,
                                letterSpacing = 2.sp)
                        }
                    }
                }
                errorMessage != null && lotes.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)) {
                            Text("⚠️", fontSize = 40.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("Servidor indisponível", color = textPrimary,
                                fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(errorMessage ?: "", color = textSecondary, fontSize = 13.sp,
                                textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { viewModel.carregarLotes() },
                                colors = ButtonDefaults.buttonColors(containerColor = accentBlue)) {
                                Text("TENTAR NOVAMENTE", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp)) {
                        items(lotes) { lote ->
                            LoteCard(lote = lote, onClick = { navController.navigate("detalhe/${lote.id}") })
                        }
                    }
                }
            }
        }
    }
}
