package br.fiap.spacemining.data

object MockData {
    val missoes = listOf(
        Missao("ART-001", "Artemis Cargo III", "Lua", "Em andamento"),
        Missao("LUN-002", "Luna Mining Alpha", "Lua", "Agendada"),
        Missao("AST-003", "Asteroid Belt Beta", "Cinturão de Asteroides", "Em andamento")
    )

    val lotes = listOf(
        Lote("LOT-001", "Platina", "Metal Precioso", 150.0, 28500.0,
             "Artemis Cargo III", StatusLote.DISPONIVEL, "15/07/2026"),
        Lote("LOT-002", "Platina", "Metal Precioso", 220.0, 28500.0,
             "Luna Mining Alpha", StatusLote.DISPONIVEL, "22/08/2026"),
        Lote("LOT-003", "Helio-3", "Combustível", 5000.0, 1200.0,
             "Asteroid Belt Beta", StatusLote.EM_TRANSITO, "10/09/2026"),
        Lote("LOT-004", "Helio-3", "Combustível", 3200.0, 1200.0,
             "Artemis Cargo III", StatusLote.EM_TRANSITO, "05/10/2026"),
        Lote("LOT-005", "Titânio", "Estrutural", 800.0, 450.0,
             "Luna Mining Alpha", StatusLote.CRITICO, "01/07/2026"),
        Lote("LOT-006", "Titânio", "Estrutural", 1200.0, 450.0,
             "Asteroid Belt Beta", StatusLote.CRITICO, "28/06/2026")
    )
}

data class Missao(val id: String, val nome: String, val destino: String, val status: String)

enum class StatusLote { DISPONIVEL, EM_LEILAO, EM_TRANSITO, CRITICO }

data class Lote(
    val id: String, val nomeMineral: String, val tipo: String,
    val pesoKg: Double, val precoPorKg: Double, val missao: String,
    val status: StatusLote, val dataEstimada: String
) {
    val precoTotal: Double get() = pesoKg * precoPorKg
}
