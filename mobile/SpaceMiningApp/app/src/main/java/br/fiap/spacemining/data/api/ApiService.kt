package br.fiap.spacemining.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("/api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<Map<String, String>>

    // ── Lotes ──

    @GET("/api/lotes")
    suspend fun getLotes(
        @Query("status") status: String? = null,
        @Query("minerio") minerio: String? = null
    ): Response<List<LoteResponse>>

    @GET("/api/lotes/{id}")
    suspend fun getLoteById(
        @Path("id") id: Int
    ): Response<LoteResponse>

    // ── Lances / Leilao ──

    @POST("/api/lances")
    suspend fun criarLance(@Body request: LanceRequest): Response<LanceResponse>

    @GET("/api/lances/lote/{loteId}")
    suspend fun getLancesPorLote(@Path("loteId") loteId: Int): Response<List<LanceResponse>>

    @GET("/api/lances/lote/{loteId}/maior")
    suspend fun getMaiorLance(@Path("loteId") loteId: Int): Response<LanceWrapper>

    @POST("/api/lances/finalizar/{loteId}")
    suspend fun finalizarLeilao(@Path("loteId") loteId: Int): Response<FinalizarResponse>

    // ── Telemetria ──

    @GET("/api/telemetria/lote/{loteId}/ultimas")
    suspend fun getUltimasTelemetrias(
        @Path("loteId") loteId: Int,
        @Query("qtd") qtd: Int = 20
    ): Response<List<TelemetriaResponse>>
}
