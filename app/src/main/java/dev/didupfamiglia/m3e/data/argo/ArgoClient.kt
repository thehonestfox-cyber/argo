package dev.didupfamiglia.m3e.data.argo

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

/** Profilo alunno restituito dal login Argo (un profilo per figlio). */
data class ArgoProfilo(
    val token: String,
    val codMin: String,
    val opzioni: Map<String, String>,
    val nominativo: String,
    val pkAlunno: String,
    val pkScheda: String,
    val classe: String,
    val scuola: String,
    val annoScolastico: String,
    val dataInizioAnno: String,
) {
    /** ID stabile per salvataggi locali. */
    val uniqueId: String get() = "$codMin|$pkAlunno|$nominativo"
}

/** Sessione autenticata pronta per leggere i dati. */
data class ArgoSessione(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
    val profilo: ArgoProfilo,
    val legacy: Boolean,
)

/**
 * Client Argo non ufficiale: OAuth2/PKCE + SSO, login applicativo e API dati.
 *
 * Basato sul protocollo ricostruito dal traffico di didUP Famiglia
 * (riferimenti in work/re/argo-ref/). Le API non sono ufficiali e possono
 * cambiare: ogni errore viene segnalato all'utente senza crash.
 */
class ArgoClient {

    private var accessToken: String? = null
    private var refreshToken: String? = null
    private var expiresAt: Long = 0
    private var legacy: Boolean = false

    /** Refresh token corrente, da persistere per l'accesso automatico. */
    val refreshTokenCorrente: String? get() = refreshToken

    // ------------------------------------------------------------------ util

    private fun randomUrlSafe(len: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~"
        val rnd = SecureRandom()
        val sb = StringBuilder(len)
        repeat(len) { sb.append(chars[rnd.nextInt(chars.length)]) }
        return sb.toString()
    }

    private fun pkceChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    private fun estraiCodice(callbackUrl: String): String? {
        return try {
            val query = URI(callbackUrl).query ?: return null
            query.split("&").firstOrNull { it.startsWith("code=") }?.substringAfter("=")
                ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
        } catch (_: Exception) {
            null
        }
    }

    private fun statoPresente(callbackUrl: String, state: String): Boolean {
        return try {
            (URI(callbackUrl).query ?: "").split("&").any { it == "state=$state" || it.startsWith("state=") }
        } catch (_: Exception) {
            false
        }
    }

    // ------------------------------------------------------- flusso di login

    /**
     * Login completo: SSO Argo -> codice OAuth -> token -> login applicativo.
     * Restituisce i profili (figli) disponibili.
     */
    suspend fun login(codiceScuola: String, username: String, password: String): List<ArgoProfilo> {
        ArgoHttp.pulisciCookie()
        val verifier = randomUrlSafe(64).substring(0, 64)
        val challenge = pkceChallenge(verifier)
        val state = randomUrlSafe(24)
        val nonce = randomUrlSafe(24)

        val authUrl = android.net.Uri.Builder()
            .encodedPath(java.net.URI(ArgoConfig.AUTH_URL).rawPath)
            .authority(java.net.URI(ArgoConfig.AUTH_URL).authority)
            .scheme("https")
            .appendQueryParameter("client_id", ArgoConfig.CLIENT_ID)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("nonce", nonce)
            .appendQueryParameter("prompt", "login")
            .appendQueryParameter("redirect_uri", ArgoConfig.REDIRECT_URI)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", ArgoConfig.SCOPES)
            .appendQueryParameter("state", state)
            .build()
            .toString()

        // 1) authorize -> redirect alla pagina di login con login_challenge
        val authorize = ArgoHttp.get(authUrl)
        val loginUrl = authorize.location
            ?: throw ArgoConnectionException("Login Argo: nessun redirect dal provider di identità")

        // 2) GET della pagina login (cookie di sessione SSO)
        ArgoHttp.get(ArgoHttp.leggiLocationAssoluta(authUrl, loginUrl))
        val loginChallenge = try {
            val q = URI(ArgoHttp.leggiLocationAssoluta(authUrl, loginUrl)).query ?: ""
            q.split("&").firstOrNull { it.startsWith("login_challenge=") }?.substringAfter("=")
                ?: q.split("&").firstOrNull { it.startsWith("challenge=") }?.substringAfter("=")
                ?: ""
        } catch (_: Exception) {
            ""
        }

        // 3) POST credenziali SSO
        val code = eseguiSso(loginChallenge, loginUrl, codiceScuola, username, password, state)

        // 4) token exchange
        scambiaCodice(code, verifier, state)

        // 5) login applicativo -> profili figli
        return completaProfili(caricaProfili())
    }

    private fun eseguiSso(
        challenge: String,
        loginUrlRaw: String,
        codiceScuola: String,
        username: String,
        password: String,
        state: String,
    ): String {
        var reply = ArgoHttp.postForm(
            ArgoConfig.SSO_LOGIN_URL,
            linkedMapOf(
                "challenge" to challenge,
                "client_id" to ArgoConfig.CLIENT_ID,
                "prefill" to "true",
                "famiglia_customer_code" to codiceScuola,
                "username" to username,
                "password" to password,
                "login" to "true",
            ),
        )

        repeat(ArgoConfig.MAX_HOPS) {
            val location = reply.location
            if (location != null) {
                val abs = ArgoHttp.leggiLocationAssoluta(reply.finalUrl, location)
                if (abs.startsWith(ArgoConfig.REDIRECT_URI)) {
                    if (!statoPresente(abs, state)) {
                        throw ArgoAuthException("Login Argo: stato OAuth non valido")
                    }
                    return estraiCodice(abs)
                        ?: throw ArgoAuthException("Login Argo: credenziali rifiutate")
                }
                if (!ArgoConfig.isHostConsentito(abs)) {
                    throw ArgoConnectionException("Login Argo: redirect verso host inatteso")
                }
                reply = ArgoHttp.get(abs)
                return@repeat
            }

            if (reply.status !in 200..299) {
                throw ArgoAuthException("Login Argo: credenziali rifiutate (HTTP ${reply.status})")
            }

            val html = reply.body
            // Pagina intermedia di consenso: cerchiamo l'URL di continuazione dell'auth server.
            val continuazione = trovaContinuazione(html, state)
            if (continuazione != null) {
                reply = ArgoHttp.get(continuazione)
                return@repeat
            }
            // Form di consenso (POST a un endpoint auth/consent dell'host).
            val formUrl = trovaFormUrl(html, reply.finalUrl)
            if (formUrl != null) {
                reply = ArgoHttp.postForm(formUrl, campiNascosti(html))
                return@repeat
            }
            if (html.contains("type=\"password\"") || html.contains("type='password'")) {
                throw ArgoAuthException("Login Argo: credenziali rifiutate")
            }
            throw ArgoConnectionException("Login Argo: il flusso di autenticazione è cambiato")
        }
        throw ArgoConnectionException("Login Argo: troppe ridirezioni")
    }

    /** Cerca URL `auth.portaleargo.it/oauth2/auth?...` con verifier di consenso coerenti. */
    private fun trovaContinuazione(html: String, state: String): String? {
        val pattern = Regex("https://auth\\.portaleargo\\.it/oauth2/auth\\?[^\"'\\s<>\\\\]+")
        val candidate = pattern.findAll(html)
            .map { it.value.replace("&amp;", "&").replace("\\u0026", "&").replace("\\/", "/") }
            .firstOrNull { u ->
                (u.contains("consent_verifier=") || u.contains("login_verifier=")) &&
                    u.contains("client_id=${ArgoConfig.CLIENT_ID}") &&
                    (!u.contains("state=") || u.contains("state=$state"))
            }
        return candidate
    }

    /** URL di un form che punta a /consent sull'host auth. */
    private fun trovaFormUrl(html: String, baseUrl: String): String? {
        val action = Regex("<form[^>]*action=[\"']([^\"']*consent[^\"']*)[\"']", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1) ?: return null
        val abs = ArgoHttp.leggiLocationAssoluta(baseUrl, action.replace("&amp;", "&"))
        return if (ArgoConfig.isHostConsentito(abs)) abs else null
    }

    private fun campiNascosti(html: String): Map<String, String> {
        val out = linkedMapOf<String, String>()
        val re = Regex(
            "<input[^>]*type=[\"']hidden[\"'][^>]*>",
            RegexOption.IGNORE_CASE,
        )
        for (m in re.findAll(html)) {
            val tag = m.value
            val name = Regex("name=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
                .find(tag)?.groupValues?.getOrNull(1) ?: continue
            val value = Regex("value=[\"']([^\"']*)[\"']", RegexOption.IGNORE_CASE)
                .find(tag)?.groupValues?.getOrNull(1) ?: ""
            out[name] = value.replace("&amp;", "&")
        }
        return out
    }

    private fun scambiaCodice(code: String, verifier: String, state: String) {
        val reply = ArgoHttp.postForm(
            ArgoConfig.TOKEN_URL,
            linkedMapOf(
                "code" to code,
                "grant_type" to "authorization_code",
                "redirect_uri" to ArgoConfig.REDIRECT_URI,
                "code_verifier" to verifier,
                "client_id" to ArgoConfig.CLIENT_ID,
            ),
        )
        if (reply.status != 200) {
            throw ArgoAuthException("Login Argo: scambio token fallito (HTTP ${reply.status})")
        }
        val json = JSONObject(reply.body)
        val at = json.optString("access_token", "")
        if (at.isEmpty()) {
            val desc = json.optString("error_description", json.optString("error", "risposta inattesa"))
            throw ArgoAuthException("Login Argo: token non rilasciato ($desc)")
        }
        accessToken = at
        refreshToken = if (json.isNull("refresh_token")) null else json.optString("refresh_token", null)
        expiresAt = System.currentTimeMillis() + json.optLong("expires_in", 300) * 1000
    }

    private fun rinnovaToken() {
        val rt = refreshToken ?: throw ArgoAuthException("Sessione scaduta: rifai il login")
        val reply = ArgoHttp.postForm(
            ArgoConfig.TOKEN_URL,
            linkedMapOf(
                "refresh_token" to rt,
                "grant_type" to "refresh_token",
                "client_id" to ArgoConfig.CLIENT_ID,
            ),
        )
        if (reply.status != 200) {
            throw ArgoAuthException("Sessione scaduta: rifai il login")
        }
        val json = JSONObject(reply.body)
        val at = json.optString("access_token", "")
        if (at.isEmpty()) throw ArgoAuthException("Sessione scaduta: rifai il login")
        accessToken = at
        if (!json.isNull("refresh_token")) refreshToken = json.optString("refresh_token")
        expiresAt = System.currentTimeMillis() + json.optLong("expires_in", 300) * 1000
    }

    private fun token(): String {
        val at = accessToken ?: throw ArgoAuthException("Non autenticato: rifai il login")
        if (System.currentTimeMillis() >= expiresAt - 15_000 && refreshToken != null) {
            rinnovaToken()
        }
        return accessToken ?: at
    }

    // ---------------------------------------------------------- login dati

    /** POST login: restituisce i profili (figli) con token applicativo. */
    private suspend fun caricaProfili(): List<ArgoProfilo> {
        // Prova l'API Famiglia (attuale); se risponde male, fallback legacy.
        val items = try {
            legacy = false
            val json = chiama("login", null, JSONObject(), metodo = "POST")
            listaOggetti(json.opt("data"))
        } catch (e: ArgoAuthException) {
            throw e
        } catch (e: Exception) {
            legacy = true
            val client = randomUrlSafe(57)
            val body = JSONObject()
                .put("lista-opzioni-notifiche", "{}")
                .put("lista-x-auth-token", "[]")
                .put("clientID", client)
            val json = chiama("login", null, body, metodo = "POST")
            listaOggetti(json.opt("data"))
        }
        if (items.isEmpty()) throw ArgoConnectionException("Argo non ha restituito profili")

        return items.mapIndexed { idx, item ->
            val opzioni = linkedMapOf<String, String>()
            val arr = item.optJSONArray("opzioni")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val k = o.optString("chiave", "")
                    if (k.isNotEmpty()) opzioni[k] = o.optString("valore", "")
                }
            }
            val nominativo = item.optString("nominativo", item.optString("desNominativo", "")).trim()
            val base = ArgoProfilo(
                token = item.optString("token", ""),
                codMin = item.optString("codMin", ""),
                opzioni = opzioni,
                nominativo = if (nominativo.isNotEmpty()) nominativo else "Alunno ${idx + 1}",
                pkAlunno = "",
                pkScheda = "",
                classe = "",
                scuola = "",
                annoScolastico = "",
                dataInizioAnno = "",
            )
            arricchisciProfilo(base)
        }
    }

    /** GET profilo: anagrafica alunno, classe, scuola, anno. */
    private fun arricchisciProfilo(profilo: ArgoProfilo): ArgoProfilo {
        val json = try {
            chiama("profilo", profilo, null, metodo = "GET")
        } catch (_: Exception) {
            return profilo
        }
        val data = json.optJSONObject("data") ?: json
        val alunno = data.optJSONObject("alunno") ?: JSONObject()
        val scheda = data.optJSONObject("scheda") ?: JSONObject()
        val classe = scheda.optJSONObject("classe") ?: JSONObject()
        val scuola = scheda.optJSONObject("scuola") ?: JSONObject()
        val anno = data.optJSONObject("anno") ?: JSONObject()
        val nominativo = alunno.optString("nominativo", alunno.optString("nome", "")).trim()
        return profilo.copy(
            nominativo = if (nominativo.isNotEmpty()) nominativo else profilo.nominativo,
            pkAlunno = alunno.optString("pk", alunno.optString("alunnoPK", "")),
            pkScheda = scheda.optString("pk", ""),
            classe = classe.optString("desDenominazione", classe.optString("desSezione", "")),
            scuola = scuola.optString("desDenominazione", ""),
            annoScolastico = scuola.optString("desAnnoScolastico", ""),
            dataInizioAnno = anno.optString("dataInizio", ""),
        )
    }

    // ------------------------------------------------------------- API dati

    /** Dashboard completa (voti, compiti, registro, bacheca, assenze, note, promemoria). */
    fun dashboard(profilo: ArgoProfilo): JSONObject {
        val since = if (profilo.dataInizioAnno.length >= 10) {
            profilo.dataInizioAnno.substring(0, 10) + " 00:00:00.000"
        } else {
            "2000-01-01 00:00:00.000"
        }
        val body = JSONObject()
            .put("dataultimoaggiornamento", since)
            .let { b ->
                val opzioni = JSONObject()
                profilo.opzioni.forEach { (k, v) -> opzioni.put(k, v) }
                b.put("opzioni", opzioni.toString())
            }
        val json = chiama("dashboard/dashboard", profilo, body, metodo = "POST")
        val payload = json.opt("data") ?: json
        return when (payload) {
            is JSONObject -> {
                val arr = payload.optJSONArray("dati")
                if (arr != null && arr.length() > 0) arr.optJSONObject(0) ?: payload else payload
            }
            is JSONArray -> payload.optJSONObject(0) ?: JSONObject()
            else -> JSONObject()
        }
    }

    /** Chiamata REST autenticata con gestione 401/410/429 e retry su token scaduto. */
    private fun chiama(
        path: String,
        profilo: ArgoProfilo?,
        body: JSONObject?,
        metodo: String = "POST",
        retry: Boolean = true,
    ): JSONObject {
        val headers = linkedMapOf(
            ArgoConfig.H_ACCEPT to "application/json",
            ArgoConfig.H_CONTENT_TYPE to "application/json",
        )
        val base: String
        if (legacy) {
            base = ArgoConfig.LEGACY_BASE
            headers[ArgoConfig.H_CLIENT_VERSION] = ArgoConfig.APP_CLIENT_VERSION
            headers[ArgoConfig.H_USER_AGENT] = ArgoConfig.USER_AGENT
        } else {
            base = ArgoConfig.FAMIGLIA_BASE
            headers[ArgoConfig.H_CLIENT_VERSION] = ArgoConfig.FAMIGLIA_VERSION
            headers[ArgoConfig.H_OS_TYPE] = "WEB"
        }
        headers[ArgoConfig.H_AUTHORIZATION] = "Bearer ${token()}"
        if (profilo != null) {
            headers[ArgoConfig.H_AUTH_TOKEN] = profilo.token
            headers[ArgoConfig.H_COD_MIN] = profilo.codMin
        }

        val reply = try {
            ArgoHttp.request(base + path, metodo, body?.toString(), headers)
        } catch (e: ArgoException) {
            throw e
        } catch (e: Exception) {
            throw ArgoConnectionException("Rete: ${e.message ?: "errore di connessione"}", e)
        }

        when (reply.status) {
            410 -> throw ArgoOutdatedClientException("Argo rifiuta la versione client: aggiorna l'app")
            429 -> throw ArgoConnectionException("Troppe richieste: riprova tra qualche secondo")
            401, 403 -> {
                if (retry) {
                    // token scaduto: prova rinnovo e ripeti una volta
                    try {
                        rinnovaToken()
                    } catch (e: ArgoAuthException) {
                        throw e
                    }
                    return chiama(path, profilo, body, metodo, retry = false)
                }
                throw ArgoAuthException("Sessione non valida: rifai il login")
            }
            200 -> Unit
            else -> throw ArgoConnectionException("$path: HTTP ${reply.status}")
        }

        val json = try {
            JSONObject(reply.body)
        } catch (_: Exception) {
            throw ArgoConnectionException("$path: risposta non valida")
        }
        if (!json.isNull("success") && !json.optBoolean("success", true)) {
            val msg = json.optString("message", json.optString("msg", "errore"))
            throw ArgoConnectionException("$path: $msg")
        }
        return json
    }

    /** Ripristina una sessione salvata (refresh token) e ricarica i profili. */
    suspend fun ripristina(refresh: String): List<ArgoProfilo> {
        refreshToken = refresh
        rinnovaToken()
        return completaProfili(caricaProfili())
    }

    private fun listaOggetti(value: Any?): List<JSONObject> = when (value) {
        is JSONArray -> (0 until value.length()).mapNotNull { value.optJSONObject(it) }
        is JSONObject -> listOf(value)
        else -> emptyList()
    }
}
