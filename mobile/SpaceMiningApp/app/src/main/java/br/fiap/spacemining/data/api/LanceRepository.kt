package br.fiap.spacemining.data.api

class LanceRepository {
    private val api = RetrofitClient.apiService

    suspend fun getLancesPorLote(loteId: Int): Result<List<LanceResponse>> {
        return try {
            val response = api.getLancesPorLote(loteId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Erro ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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
                val errorBody = response.errorBody()?.string() ?: "Erro ao registrar lance"
                Result.failure(Exception(errorBody))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Servidor indisponivel: ${e.message}"))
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
