package br.fiap.spacemining.data

/**
 * Sessao simples do usuario logado.
 * Persiste apenas enquanto o app estiver em memoria.
 */
object UserSession {
    var investidorId: Int = 0
    var investidorNome: String = ""
    var investidorEmail: String = ""
    var isLoggedIn: Boolean = false

    fun login(id: Int, email: String, nome: String?) {
        investidorId = id
        investidorEmail = email
        investidorNome = nome ?: email.substringBefore("@")
        isLoggedIn = true
    }

    fun logout() {
        investidorId = 0
        investidorNome = ""
        investidorEmail = ""
        isLoggedIn = false
    }
}
