package dev.didupfamiglia.m3e.data.argo

/**
 * Costanti del protocollo Argo didUP Famiglia (non ufficiale).
 *
 * Ricostruito dal reverse engineering del traffico dell'app ufficiale
 * (riferimenti: ha-didup-famiglia, portaleargo-api, didupwrapper, myschooldiary).
 * Le API di Argo non sono pubbliche e possono cambiare in qualsiasi momento.
 */
object ArgoConfig {
    const val AUTH_URL = "https://auth.portaleargo.it/oauth2/auth"
    const val TOKEN_URL = "https://auth.portaleargo.it/oauth2/token"
    const val SSO_LOGIN_URL = "https://www.portaleargo.it/auth/sso/login"

    /** API "Famiglia" della web app (attuale). */
    const val FAMIGLIA_BASE = "https://didattica.portaleargo.it/famiglia/api/"

    /** API legacy dell'app (Argo la sta dismettendo): fallback. */
    const val LEGACY_BASE = "https://www.portaleargo.it/appfamiglia/api/rest/"

    const val CLIENT_ID = "72fd6dea-d0ab-4bb9-8eaa-3ac24c84886c"
    const val REDIRECT_URI = "it.argosoft.didup.famiglia.new://login-callback"
    const val SCOPES = "openid offline profile user.roles argo"

    /** Versione dichiarata alle API Famiglia (web). */
    const val FAMIGLIA_VERSION = "4.1.0"

    /** Versione "app" dichiarata alla API legacy (deve essere recente, altrimenti HTTP 410). */
    const val APP_CLIENT_VERSION = "1.31.1"

    const val USER_AGENT = "okhttp/4.12.0"
    const val MAX_HOPS = 12
    const val TIMEOUT_MS = 30_000

    // Header
    const val H_CLIENT_VERSION = "argo-client-version"
    const val H_AUTH_TOKEN = "x-auth-token"
    const val H_COD_MIN = "x-cod-min"
    const val H_OS_TYPE = "os-type"
    const val H_USER_AGENT = "User-Agent"
    const val H_AUTHORIZATION = "Authorization"
    const val H_ACCEPT = "Accept"
    const val H_CONTENT_TYPE = "Content-Type"

    fun isHostConsentito(url: String): Boolean {
        val host = try {
            java.net.URI(url).host?.lowercase() ?: return false
        } catch (_: Exception) {
            return false
        }
        return host == "portaleargo.it" || host.endsWith(".portaleargo.it")
    }
}
