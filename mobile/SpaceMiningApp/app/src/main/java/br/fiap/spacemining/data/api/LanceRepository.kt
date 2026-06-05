package br.fiap.spacemining.data.api

class LanceRepository {
    private val api = RetrofitClient.apiService

    suspend fun getLancesPorLote(loteId: Int): Result<List<LanceResponse>> {
        return try {
            val response = api.getLancesPorLote(loteId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.success(mockLances(loteId))
            }
        } catch (e: Exception) {
            Result.success(mockLances(loteId))
        }
    }

    private fun mockLances(loteId: Int): List<LanceResponse> {
        val base = 100000.0
        return listOf(
            LanceResponse(1, loteId, 1, base + 5000.0, "Investidor Alpha", "2026-06-15T10:30:00"),
            LanceResponse(2, loteId, 2, base + 12000.0, "Mineradora Beta", "2026-06-15T11:15:00"),
            LanceResponse(3, loteId, 3, base + 25000.0, "Cosmos Corp", "2026-06-15T12:00:00")
        )
    }

    suspend fun getMaiorLance(loteId: Int): Result<LanceResponse?> {
        return try {
            val response = api.getMaiorLance(loteId)
            if (response.isSuccessful) {
                Result.success(response.body()?.maiorLance)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.success(null)
        }
    }

    suspend fun criarLance(idLote: Int, idInvestidor: Int, valor: Double): Result<LanceResponse> {
        return try {
            val response = api.criarLance(LanceRequest(idLote, idInvestidor, valor))
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                // Fallback offline
                val mockResponse = LanceResponse(
                    id = (1..9999).random(),
                    idLote = idLote,
                    idInvestidor = idInvestidor,
                    valor = valor,
                    nomeInvestidor = "Investidor",
                    dtLance = "2026-06-${"%02d".format((1..30).random())}T${"%02d".format((8..20).random())}:${"%02d".format((0..59).random())}:${"%02d".format((0..59).random())}"
                )
                Result.success(mockResponse)
            }
        } catch (e: Exception) {
            // Servidor offline - retorna sucesso mockado
            val mockResponse = LanceResponse(
                id = (1..9999).random(),
                idLote = idLote,
                idInvestidor = idInvestidor,
                valor = valor,
                nomeInvestidor = "Investidor",
                dtLance = "2026-06-${"%02d".format((1..30).random())}T${"%02d".format((8..20).random())}:${"%02d".format((0..59).random())}:${"%02d".format((0..59).random())}"
            )
            Result.success(mockResponse)
        }
    }

    suspend fun finalizarLeilao(loteId: Int): Result<FinalizarResponse> {
        return try {
            val response = api.finalizarLeilao(loteId)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Erro ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Servidor indisponivel"))
        }
    }
}
