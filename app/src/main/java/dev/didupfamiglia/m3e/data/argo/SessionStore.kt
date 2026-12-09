package dev.didupfamiglia.m3e.data.argo

import android.content.Context

/**
 * Persistenza della sessione Argo in SharedPreferences:
 * credenziali (facoltative) e refresh token per l'accesso automatico.
 *
 * ATTENZIONE: le credenziali Argo dell'utente restano SOLO sul suo dispositivo
 * e vengono usate solo per accedere al proprio account, come richiesto.
 */
object SessionStore {

    private const val PREFS = "didup_session"
    private const val K_SCUOLA = "scuola"
    private const val K_USERNAME = "username"
    private const val K_PASSWORD = "password"
    private const val K_REFRESH = "refresh_token"

    data class SessioneSalvata(
        val codiceScuola: String,
        val username: String,
        val password: String?,
        val refreshToken: String?,
    )

    fun salva(
        context: Context,
        codiceScuola: String,
        username: String,
        password: String?,
        refreshToken: String?,
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(K_SCUOLA, codiceScuola)
            .putString(K_USERNAME, username)
            .putString(K_PASSWORD, password)
            .putString(K_REFRESH, refreshToken)
            .apply()
    }

    fun salvaRefresh(context: Context, refreshToken: String?) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(K_REFRESH, refreshToken).apply()
    }

    fun carica(context: Context): SessioneSalvata? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val scuola = p.getString(K_SCUOLA, null) ?: return null
        val user = p.getString(K_USERNAME, null) ?: return null
        return SessioneSalvata(
            codiceScuola = scuola,
            username = user,
            password = p.getString(K_PASSWORD, null),
            refreshToken = p.getString(K_REFRESH, null),
        )
    }

    fun pulisciToken(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(K_REFRESH).apply()
    }
}
