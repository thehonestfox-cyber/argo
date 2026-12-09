package dev.didupfamiglia.m3e.data.argo

import dev.didupfamiglia.m3e.data.Assenza
import dev.didupfamiglia.m3e.data.Compito
import dev.didupfamiglia.m3e.data.Giornata
import dev.didupfamiglia.m3e.data.Materia
import dev.didupfamiglia.m3e.data.NotaDisciplinare
import dev.didupfamiglia.m3e.data.OraLezione
import dev.didupfamiglia.m3e.data.TipoVoto
import dev.didupfamiglia.m3e.data.VoceBacheca
import dev.didupfamiglia.m3e.data.Voto
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Converte la dashboard grezza di Argo nei modelli dell'UI.
 *
 * Il formato non è documentato: ogni campo è letto in modo difensivo e con
 * nomi alternativi (come fa ha-didup-famiglia), così un cambio minore lato
 * Argo non rompe tutto.
 */
object ArgoMapper {

    data class DatiReali(
        val nominativo: String,
        val classe: String,
        val scuola: String,
        val annoScolastico: String,
        val mediaGenerale: Double?,
        val materie: List<Materia>,
        val voti: List<Voto>,
        val compiti: List<Compito>,
        val giornate: List<Giornata>,
        val bacheca: List<VoceBacheca>,
        val note: List<NotaDisciplinare>,
        val assenze: List<Assenza>,
    )

    // ------------------------------------------------------------- helper

    private fun primo(o: JSONObject, vararg keys: String): Any? {
        for (k in keys) {
            val v = o.opt(k) ?: continue
            if (v is String && v.isBlank()) continue
            if (v == JSONObject.NULL) continue
            return v
        }
        return null
    }

    private fun testo(o: JSONObject, vararg keys: String): String =
        primo(o, *keys)?.toString()?.trim() ?: ""

    /** Liste della dashboard con primo nome di chiave disponibile, scartando le cancellate. */
    private fun elementi(dash: JSONObject, vararg keys: String): List<JSONObject> {
        for (k in keys) {
            val v = dash.opt(k)
            if (v is JSONArray) {
                return (0 until v.length())
                    .mapNotNull { v.optJSONObject(it) }
                    .filter { !it.optString("operazione", "I").equals("D", ignoreCase = true) }
            }
        }
        return emptyList()
    }

    /** yyyy-MM-dd... oppure dd/MM/yyyy -> dd/MM/yyyy (display). */
    private fun data(v: Any?): String? {
        if (v == null || v == JSONObject.NULL) return null
        val s = v.toString().trim()
        if (s.isEmpty()) return null
        val iso = Regex("""^(\d{4})-(\d{2})-(\d{2})""").find(s)
        if (iso != null) return "${iso.groupValues[3]}/${iso.groupValues[2]}/${iso.groupValues[1]}"
        val it = Regex("""^(\d{2})/(\d{2})/(\d{4})""").find(s)
        if (it != null) return "${it.groupValues[1]}/${it.groupValues[2]}/${it.groupValues[3]}"
        return null
    }

    private fun chiaveData(s: String): Long {
        return try {
            SimpleDateFormat("dd/MM/yyyy", Locale.ITALY).parse(s)?.time ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    /** "7½" -> 7.5, "6+" -> 6.25, "8-" -> 7.75, "6/7" -> 6.5 */
    private fun valoreVoto(raw: Any?): Double? {
        if (raw == null || raw == JSONObject.NULL) return null
        if (raw is Number) return raw.toDouble()
        val s = raw.toString().trim().replace(',', '.')
        if (s.isEmpty()) return null
        s.toDoubleOrNull()?.let { return it }
        Regex("""^(\d+(?:\.\d+)?)\s*/\s*(\d+(?:\.\d+)?)$""").find(s)?.let { m ->
            return (m.groupValues[1].toDouble() + m.groupValues[2].toDouble()) / 2.0
        }
        Regex("""^(\d+(?:\.\d+)?)\s*([½+\-]{0,2})$""").find(s)?.let { m ->
            var v = m.groupValues[1].toDouble()
            for (ch in m.groupValues[2]) {
                v += when (ch) {
                    '½' -> 0.5
                    '+' -> 0.25
                    '-' -> -0.25
                    else -> 0.0
                }
            }
            return v
        }
        return null
    }

    private fun docente(i: JSONObject): String {
        val t = primo(i, "docente", "desDocente")
        return when (t) {
            is JSONObject -> {
                val n = listOf(t.optString("nome", ""), t.optString("cognome", ""))
                    .filter { it.isNotBlank() }.joinToString(" ")
                (if (n.isNotBlank()) n else t.optString("nominativo", "")).trim(' ', '(', ')')
            }
            else -> t?.toString()?.trim(' ', '(', ')') ?: ""
        }
    }

    private fun materia(i: JSONObject): String {
        val m = primo(i, "desMateria", "materia", "materiaLight")
        val nome = when (m) {
            is JSONObject -> primo(m, "descrizione", "desMateria", "scuMateriaPK")
            else -> m
        }
        return nome?.toString()?.trim() ?: ""
    }

    private fun verita(v: Any?): Boolean =
        v == true || v.toString().trim().uppercase(Locale.ROOT) in setOf("S", "SI", "TRUE", "1", "Y")

    private fun titoloGiorno(data: String): String {
        val oggi = Calendar.getInstance()
        val altro = Calendar.getInstance()
        try {
            altro.time = SimpleDateFormat("dd/MM/yyyy", Locale.ITALY).parse(data) ?: return ""
        } catch (_: Exception) {
            return ""
        }
        val diff = ((altro.timeInMillis - oggi.timeInMillis) / 86_400_000L).toInt()
        return when {
            altro.get(Calendar.YEAR) == oggi.get(Calendar.YEAR) &&
                altro.get(Calendar.DAY_OF_YEAR) == oggi.get(Calendar.DAY_OF_YEAR) -> "Oggi"
            diff in 0..1 -> "Domani"
            diff == -1 -> "Ieri"
            else -> SimpleDateFormat("EEEE", Locale.ITALY).format(altro.time)
                .replaceFirstChar { it.uppercase(Locale.ITALY) }
        }
    }

    // ------------------------------------------------------------ mapping

    fun voti(dash: JSONObject): List<Voto> {
        val out = elementi(dash, "voti", "votiGiornalieri").map { i ->
            val display = testo(i, "codVoto", "voto", "descrizioneVoto")
            val tipo = testo(i, "codVotoPratico", "tipo").uppercase(Locale.ROOT)
            val note = listOf(testo(i, "descrizioneProva", "desProva"), testo(i, "desCommento", "commento"))
                .filter { it.isNotBlank() }.joinToString(" — ")
            Voto(
                materia = materia(i).ifBlank { "—" },
                voto = display.ifBlank { "—" },
                data = data(primo(i, "datGiorno", "data", "datEvento")) ?: "—",
                tipo = when (tipo) {
                    "S", "P" -> TipoVoto.PROVA
                    "N" -> TipoVoto.SCRUTINIO
                    else -> TipoVoto.GIORNALIERO
                },
                note = note,
            )
        }
        return out.sortedByDescending { chiaveData(it.data) }
    }

    fun materie(voti: List<Voto>, dash: JSONObject): List<Materia> {
        val contano = elementi(dash, "voti", "votiGiornalieri").mapNotNull { i ->
            val m = materia(i)
            val conta = testo(i, "numMedia", "num_media").ifBlank { "1" } !in setOf("0", "false", "False")
            val v = valoreVoto(primo(i, "valore")) ?: valoreVoto(primo(i, "codVoto", "voto", "descrizioneVoto"))
            if (m.isNotBlank() && conta && v != null) m to v else null
        }
        val perMateria = contano.groupBy({ it.first }, { it.second })
        val docenti = elementi(dash, "voti", "votiGiornalieri")
            .mapNotNull { i -> materia(i).ifBlank { null } to docente(i) }
            .filter { it.first != null && it.second.isNotBlank() }
            .associate { it.first!! to it.second }
        return perMateria.map { (nome, valori) ->
            Materia(
                nome = nome,
                docente = docenti[nome] ?: "",
                media = (valori.average() * 100).toLong() / 100.0,
                voti = voti.filter { it.materia == nome },
            )
        }.sortedBy { it.nome }
    }

    fun mediaGenerale(dash: JSONObject, materie: List<Materia>): Double? {
        val argo = valoreVoto(primo(dash, "mediaGenerale"))
        if (argo != null) return (argo * 100).toLong() / 100.0
        val tutti = materie.flatMap { m -> m.voti.mapNotNull { valoreVoto(it.voto) } }
        return if (tutti.isNotEmpty()) (tutti.average() * 100).toLong() / 100.0 else null
    }

    fun compiti(dash: JSONObject): List<Compito> {
        val out = mutableListOf<Compito>()
        val visti = mutableSetOf<String>()
        for (lez in elementi(dash, "registro")) {
            val assegnato = data(primo(lez, "datGiorno", "datEvento", "dat_giorno")) ?: "—"
            val mat = materia(lez).ifBlank { "—" }
            var lista = lez.opt("compiti")
            if (lista is JSONObject) lista = JSONArray().put(lista)
            if (lista !is JSONArray) continue
            for (n in 0 until lista.length()) {
                val c = lista.optJSONObject(n) ?: continue
                val testoCompito = testo(c, "compito", "desCompito")
                if (testoCompito.isBlank()) continue
                val consegna = data(primo(c, "dataConsegna", "datConsegna", "data_consegna")) ?: assegnato
                val chiave = "$consegna|$mat|$testoCompito"
                if (!visti.add(chiave)) continue
                out += Compito(
                    materia = mat,
                    descrizione = testoCompito,
                    dataConsegna = consegna,
                    consegnato = verita(primo(c, "consegna", "flgConsegnato", "isConsegnato")),
                )
            }
        }
        return out.sortedWith(compareBy({ chiaveData(it.dataConsegna) }, { it.materia }))
    }

    fun giornate(dash: JSONObject, compiti: List<Compito>): List<Giornata> {
        val perGiorno = elementi(dash, "registro").groupBy { lez ->
            data(primo(lez, "datGiorno", "datEvento", "dat_giorno")) ?: "?"
        }
        return perGiorno.map { (giorno, lezioni) ->
            val ore = lezioni.mapIndexed { n, l ->
                val fascia = testo(l, "oraInizio", "desOra", "desFascia")
                    .ifBlank { testo(l, "numOra") }
                OraLezione(
                    ora = fascia.ifBlank { "Lezione ${n + 1}" },
                    materia = materia(l).ifBlank { "—" },
                    docente = docente(l),
                    aula = testo(l, "desAula", "aula"),
                )
            }
            // compiti assegnati nelle lezioni di questo giorno
            val assegnatiOggi = mutableListOf<Compito>()
            for (lez in lezioni) {
                var lista = lez.opt("compiti")
                if (lista is JSONObject) lista = JSONArray().put(lista)
                if (lista !is JSONArray) continue
                for (n in 0 until lista.length()) {
                    val c = lista.optJSONObject(n) ?: continue
                    val testoCompito = testo(c, "compito", "desCompito")
                    if (testoCompito.isBlank()) continue
                    val consegna = data(primo(c, "dataConsegna", "datConsegna", "data_consegna")) ?: giorno
                    assegnatiOggi += Compito(
                        materia = materia(lez).ifBlank { "—" },
                        descrizione = testoCompito,
                        dataConsegna = consegna,
                        consegnato = verita(primo(c, "consegna", "flgConsegnato", "isConsegnato")),
                    )
                }
            }
            Giornata(
                data = giorno,
                titolo = titoloGiorno(giorno),
                lezioni = ore,
                compiti = assegnatiOggi,
            )
        }.sortedBy { chiaveData(it.data) }
    }

    fun bacheca(dash: JSONObject): List<VoceBacheca> {
        val out = elementi(dash, "bacheca").map { i ->
            val allegati = i.optJSONArray("listaAllegati")?.length() ?: 0
            val confermata = verita(primo(i, "isPresaVisione", "presaVisione")) ||
                primo(i, "dataConfermaPresaVisione") != null
            VoceBacheca(
                titolo = testo(i, "messaggio", "titolo", "desMessaggio").ifBlank { "Comunicazione" },
                testo = testo(i, "testo", "desTesto", "messaggioEsteso"),
                data = data(primo(i, "data", "datGiorno", "datEvento")) ?: "—",
                mittente = testo(i, "autore", "mittente"),
                allegati = allegati,
                presaVisione = confermata,
                categoria = testo(i, "categoria", "desCategoria"),
            )
        }
        return out.sortedByDescending { chiaveData(it.data) }
    }

    fun note(dash: JSONObject): List<NotaDisciplinare> {
        val out = elementi(dash, "noteDisciplinari", "note")
            .filter { !verita(primo(it, "isAnnullata", "flgAnnullata")) }
            .map { i ->
                NotaDisciplinare(
                    data = data(primo(i, "datNota", "data", "datEvento")) ?: "—",
                    descrizione = testo(i, "desNota", "desDescrizione", "nota", "descrizione")
                        .ifBlank { "Nota disciplinare" },
                    docente = docente(i),
                    presaVisione = verita(
                        primo(i, "flgVisto", "isVisto", "visto", "isVisualizzata"),
                    ),
                )
            }
        return out.sortedByDescending { chiaveData(it.data) }
    }

    fun assenze(dash: JSONObject): List<Assenza> {
        val out = elementi(dash, "appello", "assenze").map { i ->
            val cod = testo(i, "codEvento", "tipo").uppercase(Locale.ROOT).take(1)
            val giustificata = verita(primo(i, "giustificata", "flgGiustificata")) ||
                primo(i, "dataGiustificazione", "datGiustificazione") != null
            Assenza(
                data = data(primo(i, "data", "datAssenza", "datGiorno", "datEvento")) ?: "—",
                tipo = when (cod) {
                    "A" -> "Assenza"
                    "I" -> "Ritardo"
                    "U" -> "Uscita"
                    else -> testo(i, "desTipo", "descrizione").ifBlank { "Evento" }
                },
                da = testo(i, "oraInizio", "desOraInizio"),
                a = testo(i, "oraFine", "desOraFine"),
                giustificata = giustificata,
            )
        }
        return out.sortedByDescending { chiaveData(it.data) }
    }

    /** Entry point: dashboard -> tutti i dati reali. */
    fun completa(
        dash: JSONObject,
        nominativo: String,
        classe: String,
        scuola: String,
        annoScolastico: String,
    ): DatiReali {
        val v = voti(dash)
        val m = materie(v, dash)
        val c = compiti(dash)
        return DatiReali(
            nominativo = nominativo,
            classe = classe,
            scuola = scuola,
            annoScolastico = annoScolastico,
            mediaGenerale = mediaGenerale(dash, m),
            materie = m,
            voti = v,
            compiti = c,
            giornate = giornate(dash, c),
            bacheca = bacheca(dash),
            note = note(dash),
            assenze = assenze(dash),
        )
    }
}
