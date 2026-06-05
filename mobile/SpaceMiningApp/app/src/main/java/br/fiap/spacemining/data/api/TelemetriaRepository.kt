package br.fiap.spacemining.data.api

class TelemetriaRepository {
    private val api = RetrofitClient.apiService

    suspend fun getUltimasLeituras(loteId: Int, qtd: Int = 20): Result<List<TelemetriaResponse>> {
        return try {
            val response = api.getUltimasTelemetrias(loteId, qtd)
            if (response.isSuccessful) {
                val dados = response.body() ?: emptyList()
                println("TelemetriaAPI: lote $loteId retornou ${dados.size} leituras")
                Result.success(dados)
            } else {
                println("TelemetriaAPI: erro ${response.code()} para lote $loteId")
                Result.failure(Exception("Erro ${response.code()}"))
            }
        } catch (e: Exception) {
            println("TelemetriaAPI: excecao ${e.message}")
            Result.failure(e)
        }
    }
}
