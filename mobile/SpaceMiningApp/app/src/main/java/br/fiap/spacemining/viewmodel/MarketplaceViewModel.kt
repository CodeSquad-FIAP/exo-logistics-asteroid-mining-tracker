package br.fiap.spacemining.viewmodel

import androidx.lifecycle.ViewModel
import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.MockData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MarketplaceViewModel : ViewModel() {
    private val _lotesFiltrados = MutableStateFlow(MockData.lotes)
    val lotesFiltrados: StateFlow<List<Lote>> = _lotesFiltrados.asStateFlow()

    fun filtrarPorTipo(tipo: String?) {
        _lotesFiltrados.value = if (tipo == null) MockData.lotes
        else MockData.lotes.filter { it.nomeMineral == tipo }
    }
}
