package br.fiap.spacemining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RocketLaunchLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import br.fiap.spacemining.ui.components.LoteCard
import br.fiap.spacemining.ui.theme.*
import br.fiap.spacemining.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(navController: NavController,
                       viewModel: MarketplaceViewModel = viewModel()) {
    val lotes by viewModel.lotesFiltrados.collectAsState()
    var filtroAtivo by remember { mutableStateOf("Todos") }
    val filtros = listOf("Todos", "Platina", "Hélio-3", "Titânio")

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("MERCADO ESPACIAL", fontWeight = FontWeight.Bold, letterSpacing = 2.sp) },
            navigationIcon = { Icon(Icons.Filled.RocketLaunch, "Foguete",
                modifier = Modifier.padding(start = 12.dp), tint = accentCyan) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = primaryDark, titleContentColor = textPrimary)
        )
    }) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(primaryDark, surfaceDark)))
            .padding(padding)) {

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

            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp)) {
                items(lotes) { lote ->
                    LoteCard(lote = lote, onClick = { navController.navigate("detalhe/${lote.id}") })
                }
            }
        }
    }
}
