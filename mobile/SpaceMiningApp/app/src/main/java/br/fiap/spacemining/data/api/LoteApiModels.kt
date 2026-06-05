package br.fiap.spacemining.data.api

import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.StatusLote

/**
 * DTO da resposta da API para um lote (mapeia LoteResponseDto do backend C#)
 */
data class LoteResponse(
    val id: Int,
    val idMissao: Int,
    val nomeMissao: String?,
    val origemMissao: String?,
    val idTipoMinerio: Int,
    val nomeTipoMinerio: String?,
    val precoBaseKg: Double,
    val idInvestidor: Int?,
    val nomeInvestidor: String?,
    val pesoKg: Double,
    val precoTotal: Double,
    val statusLote: String,
    val dtCompra: String?
) {
    /**
     * Converte o DTO da API para o modelo Lote usado nas telas
     */
    fun toAppLote(): Lote = Lote(
        id = id.toString(),
        nomeMineral = nomeTipoMinerio ?: "Desconhecido",
        tipo = when (nomeTipoMinerio) {
            "Platina" -> "Metal Precioso"
            "Hélio-3", "Helio-3" -> "Combustível"
            "Titânio", "Titanio" -> "Estrutural"
            else -> "Minério"
        },
        pesoKg = pesoKg,
        precoPorKg = precoBaseKg,
        missao = nomeMissao ?: "Missão desconhecida",
        status = when (statusLote) {
            "DISPONIVEL" -> StatusLote.DISPONIVEL
            "EM_LEILAO" -> StatusLote.EM_LEILAO
            "EM_TRANSITO" -> StatusLote.EM_TRANSITO
            "CRITICO" -> StatusLote.CRITICO
            else -> StatusLote.DISPONIVEL
        },
        dataEstimada = dtCompra?.take(10) ?: "A definir"
    )
}

/**
 * Resposta paginada/envelopada (se o backend mudar para envelope no futuro)
 */
data class LoteListResponse(
    val lotes: List<LoteResponse>? = null
)
