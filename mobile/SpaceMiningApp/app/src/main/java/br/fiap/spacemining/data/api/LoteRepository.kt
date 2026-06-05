package br.fiap.spacemining.data.api

import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.MockData

/**
 * Repositório de lotes que busca da API primeiro,
 * com fallback para MockData quando offline/servidor indisponível.
 */
class LoteRepository {
    private val api = RetrofitClient.apiService

    /**
     * Busca todos os lotes, com filtros opcionais por status e tipo de minério.
     * Fallback: retorna MockData quando o servidor está offline.
     */
    suspend fun getLotes(status: String? = null, minerio: String? = null): Result<List<Lote>> {
        return try {
            val response = api.getLotes(status, minerio)
            if (response.isSuccessful) {
                val apiLotes = response.body()!!
                Result.success(apiLotes.map { it.toAppLote() })
            } else {
                Result.failure(Exception("Erro ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            // Servidor offline → fallback para MockData
            val filtrados = when {
                minerio != null -> MockData.lotes.filter {
                    it.nomeMineral.equals(minerio, ignoreCase = true) ||
                    it.nomeMineral.equals(minerio.replace("Titanio", "Titânio"), ignoreCase = true) ||
                    it.nomeMineral.equals(minerio.replace("Helio-3", "Hélio-3"), ignoreCase = true)
                }
                else -> MockData.lotes
            }
            val filtradosStatus = if (status != null) {
                filtrados.filter { it.status.name == status }
            } else filtrados
            Result.success(filtradosStatus)
        }
    }

    /**
     * Busca um lote específico pelo ID.
     * Fallback: MockData quando servidor offline.
     */
    suspend fun getLoteById(id: Int): Result<Lote?> {
        return try {
            val response = api.getLoteById(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.toAppLote())
            } else {
                Result.failure(Exception("Lote não encontrado (${response.code()})"))
            }
        } catch (e: Exception) {
            // Fallback offline
            val mockLote = MockData.lotes.find { it.id == id.toString() }
            if (mockLote != null) {
                Result.success(mockLote)
            } else {
                Result.failure(Exception("Lote não encontrado e servidor offline"))
            }
        }
    }
}
