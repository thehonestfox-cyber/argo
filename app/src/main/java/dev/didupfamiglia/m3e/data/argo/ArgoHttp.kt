package dev.didupfamiglia.m3e.data.argo

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.CookieHandler
import java.net.CookieManager
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Eccezione generica del client Argo. */
open class ArgoException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Credenziali errate o login rifiutato. */
class ArgoAuthException(message: String) : ArgoException(message)

/** Versione client respinta dal server (HTTP 410). */
class ArgoOutdatedClientException(message: String) : ArgoException(message)

/** Risposta di rete inattesa / errore server. */
class ArgoConnectionException(message: String, cause: Throwable? = null) : ArgoException(message, cause)

internal data class HttpReply(
    val status: Int,
    val location: String?,
    val body: String,
    val finalUrl: String,
)

/**
 * Piccolo client HTTP su HttpURLConnection con:
 * - cookie jar condiviso (serve al flusso SSO),
 * - redirect gestiti a mano (vanno ispezionati),
 * - timeout e parsing difensivo.
 */
internal object ArgoHttp {

    init {
        // Cookie jar unico per il flusso SSO di Argo.
        if (CookieHandler.getDefault() == null) {
            CookieHandler.setDefault(CookieManager())
        }
    }

    fun pulisciCookie() {
        (CookieHandler.getDefault() as? CookieManager)?.cookieStore?.removeAll()
    }

    private fun open(url: String, method: String): HttpURLConnection {
        val conn = java.net.URI(url).toURL().openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.instanceFollowRedirects = false
        conn.connectTimeout = ArgoConfig.TIMEOUT_MS
        conn.readTimeout = ArgoConfig.TIMEOUT_MS
        return conn
    }

    private fun readBody(conn: HttpURLConnection): String {
        val stream: InputStream? = try {
            if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        } catch (_: Exception) {
            null
        } ?: return ""
        return stream.use { input ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                out.write(buf, 0, n)
            }
            out.toString(StandardCharsets.UTF_8.name())
        }
    }

    fun get(url: String, headers: Map<String, String> = emptyMap()): HttpReply {
        val conn = open(url, "GET")
        try {
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            val status = conn.responseCode
            return HttpReply(status, conn.getHeaderField("Location"), readBody(conn), conn.url.toString())
        } finally {
            conn.disconnect()
        }
    }

    fun postForm(url: String, form: Map<String, String>, headers: Map<String, String> = emptyMap()): HttpReply {
        val body = form.entries.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
        val conn = open(url, "POST")
        try {
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            conn.doOutput = true
            conn.outputStream.use { it.write(body.toByteArray(StandardCharsets.UTF_8)) }
            val status = conn.responseCode
            return HttpReply(status, conn.getHeaderField("Location"), readBody(conn), conn.url.toString())
        } finally {
            conn.disconnect()
        }
    }

    fun request(
        url: String,
        method: String,
        jsonBody: String?,
        headers: Map<String, String>,
    ): HttpReply {
        val conn = open(url, method)
        try {
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            if (jsonBody != null) {
                conn.doOutput = true
                conn.outputStream.use { it.write(jsonBody.toByteArray(StandardCharsets.UTF_8)) }
            }
            val status = conn.responseCode
            return HttpReply(status, conn.getHeaderField("Location"), readBody(conn), conn.url.toString())
        } finally {
            conn.disconnect()
        }
    }

    fun leggiLocationAssoluta(baseUrl: String, location: String): String {
        return try {
            java.net.URI(baseUrl).resolve(location).toString()
        } catch (_: Exception) {
            location
        }
    }
}
