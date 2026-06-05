package br.fiap.spacemining.data.api

import br.fiap.spacemining.data.MockTelemetria

class TelemetriaRepository {
    private val api = RetrofitClient.apiService

    suspend fun getUltimasLeituras(loteId: Int, qtd: Int = 20): Result<List<TelemetriaResponse>> {
        return try {
            val response = api.getUltimasTelemetrias(loteId, qtd)
            if (response.isSuccessful) {
                val dados = response.body() ?: emptyList()
                Result.success(dados)
            } else {
                Result.success(MockTelemetria.getLeituras(loteId))
            }
        } catch (e: Exception) {
            Result.success(MockTelemetria.getLeituras(loteId))
        }
    }
}
