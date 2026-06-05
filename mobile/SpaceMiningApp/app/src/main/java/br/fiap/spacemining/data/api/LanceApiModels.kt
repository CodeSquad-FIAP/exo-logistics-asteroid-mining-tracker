package br.fiap.spacemining.data.api

data class LanceResponse(
    val id: Int,
    val idLote: Int,
    val idInvestidor: Int,
    val nomeInvestidor: String?,
    val valor: Double,
    val dtLance: String
)

data class LanceRequest(
    val idLote: Int,
    val idInvestidor: Int,
    val valor: Double
)

data class LanceWrapper(
    val maiorLance: LanceResponse? = null,
    val message: String? = null
)

data class FinalizarResponse(
    val message: String? = null,
    val vencedor: LanceResponse? = null
)
