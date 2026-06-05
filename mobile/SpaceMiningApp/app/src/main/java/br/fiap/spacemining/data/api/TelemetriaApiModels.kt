package br.fiap.spacemining.data.api

data class TelemetriaResponse(
    val id: Int,
    val idLote: Int,
    val temperaturaCelsius: Double?,
    val integridadeEstruturalPct: Double?,
    val altitudeKm: Double?,
    val statusSensor: String?,
    val dtLeitura: String
)
