package br.fiap.spacemining.data.api

class TelemetriaRepository {
    private val api = RetrofitClient.apiService

    suspend fun getUltimasLeituras(loteId: Int, qtd: Int = 20): Result<List<TelemetriaResponse>> {
        return try {
            val response = api.getUltimasTelemetrias(loteId, qtd)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }
}
