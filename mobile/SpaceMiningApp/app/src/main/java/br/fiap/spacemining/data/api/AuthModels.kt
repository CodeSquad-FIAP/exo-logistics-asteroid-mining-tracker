package br.fiap.spacemining.data.api

data class LoginRequest(val email: String, val senha: String)
data class RegisterRequest(val nome: String, val email: String, val senha: String)
data class ForgotPasswordRequest(val email: String)
data class AuthResponse(val id: Int, val email: String, val nome: String?)
data class ErrorResponse(val message: String, val status: Int? = null, val timestamp: String? = null)
