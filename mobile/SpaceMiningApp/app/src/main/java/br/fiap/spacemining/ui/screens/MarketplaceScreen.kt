package br.fiap.spacemining.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import br.fiap.spacemining.ui.components.*
import br.fiap.spacemining.ui.theme.*
import br.fiap.spacemining.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(navController: NavController,
                       viewModel: MarketplaceViewModel) {
    val lotes by viewModel.lotesFiltrados.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var hasLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasLoaded && lotes.isEmpty()) {
            viewModel.usarMockData()
            hasLoaded = true
        }
    }

    var filtroAtivo by remember { mutableStateOf("Todos") }
    val filtros = listOf("Todos", "Platina", "Helio-3", "Titanio")
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { delay(200); showContent = true }
    val fadeAnim by animateFloatAsState(targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(600), label = "fade")

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(spaceBlack, spaceDark)))) {
        SpaceBackground()

        Scaffold(topBar = {
            TopAppBar(
                title = { Text("MERCADO", fontWeight = FontWeight.Light, letterSpacing = 4.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = spaceDark.copy(alpha = 0.9f), titleContentColor = textPrimary)
            )
        }, containerColor = Color.Transparent) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).alpha(fadeAnim)) {

                // Filters
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    filtros.forEach { f ->
                        FilterChip(selected = filtroAtivo == f,
                            onClick = { filtroAtivo = f; viewModel.filtrarPorTipo(if (f == "Todos") null else f) },
                            label = { Text(f, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cosmicBlue.copy(alpha = 0.2f),
                                selectedLabelColor = cosmicBlue,
                                containerColor = spaceCard,
                                labelColor = textTertiary))
                    }
                }

                when {
                    isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = cosmicBlue, strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Carregando...", color = textTertiary, fontSize = 12.sp)
                        }
                    }
                    errorMessage != null && lotes.isEmpty() -> Box(Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)) {
                            Text("Nenhum lote disponivel", color = textPrimary,
                                fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(8.dp))
                            Text(errorMessage ?: "", color = textTertiary, fontSize = 12.sp,
                                textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            PremiumButton(onClick = { viewModel.carregarLotes() },
                                text = "TENTAR NOVAMENTE")
                        }
                    }
                    else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp)) {
                        items(lotes) { lote ->
                            LoteCard(lote = lote, onClick = { navController.navigate("detalhe/${lote.id}") })
                        }
                    }
                }
            }
        }
    }
}
