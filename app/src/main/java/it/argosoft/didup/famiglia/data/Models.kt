package it.argosoft.didup.famiglia.data

import androidx.compose.ui.graphics.Color

data class Studente(
    val nome: String,
    val cognome: String,
    val classe: String,
    val istituto: String,
) {
    val nomeCompleto: String get() = "$nome $cognome"
    val iniziali: String get() = "${nome.first()}${cognome.first()}"
}

data class Docente(val nome: String, val materia: String)

data class Voto(
    val materia: String,
    val voto: String,
    val data: String,
    val tipo: TipoVoto,
    val note: String = "",
)

enum class TipoVoto { SCRUTINIO, GIORNALIERO, PROVA }

data class Materia(val nome: String, val docente: String, val media: Double?, val voti: List<Voto>)

data class OraLezione(
    val ora: String,
    val materia: String,
    val docente: String,
    val aula: String,
)

data class Giornata(
    val data: String,
    val titolo: String,
    val lezioni: List<OraLezione>,
    val compiti: List<Compito>,
)

data class Compito(
    val materia: String,
    val descrizione: String,
    val dataConsegna: String,
    val consegnato: Boolean,
)

data class VoceBacheca(
    val titolo: String,
    val testo: String,
    val data: String,
    val mittente: String,
    val allegati: Int,
    val presaVisione: Boolean,
    val categoria: String,
)

data class NotaDisciplinare(
    val data: String,
    val descrizione: String,
    val docente: String,
    val presaVisione: Boolean,
)

data class Assenza(val data: String, val tipo: String, val da: String, val a: String, val giustificata: Boolean)

data class Tassa(
    val descrizione: String,
    val importo: Double,
    val scadenza: String,
    val stato: StatoTassa,
    val canale: String,
)

enum class StatoTassa { PAGATA, IN_ATTESA, DA_PAGARE }

data class PrenotazioneRicevimento(
    val docente: String,
    val materia: String,
    val data: String,
    val ora: String,
    val luogo: String,
    val note: String,
)

data class VocePagella(
    val materia: String,
    val voto: String,
    val credito: Int,
    val note: String,
)

data class ComunicazioneUfficiale(
    val titolo: String,
    val testo: String,
    val data: String,
    val ente: String,
)

data class PastoMensa(
    val data: String,
    val primo: String,
    val secondo: String,
    val contorno: String,
    val frutta: String,
)

data class MenuVoce(
    val id: String,
    val titolo: String,
    val sottotitolo: String,
    val categoria: CategoriaMenu,
    val coloreAccento: Color,
    val disponibile: Boolean = true,
)

enum class CategoriaMenu { DIDATTICA, COMUNICAZIONE, SERVIZI, PERSONALE }
