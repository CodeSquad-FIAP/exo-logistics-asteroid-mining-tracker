package br.fiap.spacemining.data.api

import com.google.gson.Gson

class AuthRepository {
    private val api = RetrofitClient.apiService
    private val gson = Gson()

    suspend fun login(email: String, senha: String): Result<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email, senha))
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    gson.fromJson(errorBody, ErrorResponse::class.java).message
                } catch (e: Exception) {
                    "Erro ao fazer login"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            // Offline mode — accept any credentials for testing
            if (email.isNotBlank() && senha.isNotBlank()) {
                Result.success(AuthResponse(1, email, email.substringBefore("@")))
            } else {
                Result.failure(Exception("Servidor indisponível"))
            }
        }
    }

    suspend fun register(nome: String, email: String, senha: String): Result<AuthResponse> {
        return try {
            val response = api.register(RegisterRequest(nome, email, senha))
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    gson.fromJson(errorBody, ErrorResponse::class.java).message
                } catch (e: Exception) {
                    "Erro ao cadastrar"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            // Offline mode
            if (nome.isNotBlank() && email.isNotBlank() && senha.length >= 6) {
                Result.success(AuthResponse(1, email, nome))
            } else {
                Result.failure(Exception("Servidor indisponível"))
            }
        }
    }

    suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val response = api.forgotPassword(ForgotPasswordRequest(email))
            if (response.isSuccessful) {
                Result.success("Email de recuperação enviado para $email")
            } else {
                Result.failure(Exception("Email não encontrado"))
            }
        } catch (e: Exception) {
            // Offline mode
            Result.success("Instruções enviadas para $email (modo offline)")
        }
    }
}
