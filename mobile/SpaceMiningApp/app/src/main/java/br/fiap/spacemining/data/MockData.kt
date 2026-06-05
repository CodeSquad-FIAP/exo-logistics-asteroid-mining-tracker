package br.fiap.spacemining.data

import br.fiap.spacemining.data.api.TelemetriaResponse

object MockData {
    val missoes = listOf(
        Missao("ART-001", "Artemis Cargo III", "Lua", "Em andamento"),
        Missao("LUN-002", "Luna Mining Alpha", "Lua", "Agendada"),
        Missao("AST-003", "Asteroid Belt Beta", "Cinturão de Asteroides", "Em andamento")
    )

    val lotes = listOf(
        Lote("LOT-001", "Platina", "Metal Precioso", 150.0, 28500.0,
             "Artemis Cargo III", StatusLote.EM_LEILAO, "15/07/2026"),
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


import br.fiap.spacemining.data.api.TelemetriaResponse

object MockTelemetria {
    fun getLeituras(loteId: Int): List<TelemetriaResponse> {
        val baseTemp = when (loteId) { 1 -> 1250.0; 2 -> 1100.0; 3 -> 1480.0; 4 -> 1350.0; 5 -> 1700.0; else -> 1000.0 }
        return (1..20).map { i ->
            val t = baseTemp + kotlin.random.Random.nextDouble(-50.0, 80.0)
            val integridade = 100.0 - kotlin.random.Random.nextDouble(0.0, 30.0)
            val alt = 400.0 - i * 18.0 + kotlin.random.Random.nextDouble(-10.0, 10.0)
            val status = when {
                t > 1650 -> "CRITICO"
                t > 1400 -> "ATENCAO"
                else -> "NOMINAL"
            }
            TelemetriaResponse(
                id = i,
                idLote = loteId,
                temperaturaCelsius = t,
                integridadeEstruturalPct = integridade,
                altitudeKm = maxOf(0.0, alt),
                statusSensor = status,
                dtLeitura = "2026-06-${"%02d".format(10 + i / 5)}T${"%02d".format(8 + i / 3)}:${"%02d".format(i * 3 % 60)}:00"
            )
        }
    }
}
