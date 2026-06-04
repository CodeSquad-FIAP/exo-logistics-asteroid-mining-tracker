package br.fiap.spacemining.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.MockData
import br.fiap.spacemining.data.api.LoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MarketplaceViewModel : ViewModel() {
    private val repository = LoteRepository()

    private val _lotesFiltrados = MutableStateFlow<List<Lote>>(emptyList())
    val lotesFiltrados: StateFlow<List<Lote>> = _lotesFiltrados.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        carregarLotes()
    }

    fun carregarLotes() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.getLotes()
            result.onSuccess { lotes ->
                _lotesFiltrados.value = lotes
            }.onFailure { error ->
                _errorMessage.value = error.message
                // Último recurso: MockData como fallback absoluto
                if (_lotesFiltrados.value.isEmpty()) {
                    _lotesFiltrados.value = MockData.lotes
                }
            }
            _isLoading.value = false
        }
    }

    fun filtrarPorTipo(tipo: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.getLotes(minerio = tipo)
            result.onSuccess { lotes ->
                _lotesFiltrados.value = lotes
            }.onFailure {
                // Fallback local: filtra o que já temos
                val atual = _lotesFiltrados.value
                if (tipo != null && atual.isNotEmpty()) {
                    _lotesFiltrados.value = MockData.lotes.filter {
                        it.nomeMineral.equals(tipo, ignoreCase = true) ||
                        it.nomeMineral.contains(tipo.replace("-", "é"), ignoreCase = true) ||
                        it.nomeMineral.contains(tipo.replace("-", "â"), ignoreCase = true)
                    }
                }
            }
            _isLoading.value = false
        }
    }

    /**
     * Busca um lote específico pelo ID (usado pela tela de detalhe)
     */
    fun buscarLotePorId(id: String, onResult: (Lote?) -> Unit) {
        viewModelScope.launch {
            // Primeiro tenta no cache local
            val cached = _lotesFiltrados.value.find { it.id == id }
            if (cached != null) {
                onResult(cached)
                return@launch
            }

            // Tenta na API
            val idNum = id.toIntOrNull()
            if (idNum != null) {
                val result = repository.getLoteById(idNum)
                result.onSuccess { onResult(it) }
                result.onFailure { onResult(null) }
            } else {
                // Fallback MockData para IDs tipo "LOT-001"
                onResult(MockData.lotes.find { it.id == id })
            }
        }
    }
}
