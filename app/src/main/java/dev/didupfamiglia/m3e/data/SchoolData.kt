package dev.didupfamiglia.m3e.data

import dev.didupfamiglia.m3e.data.argo.ArgoMapper
import dev.didupfamiglia.m3e.ui.theme.BrandNavy
import dev.didupfamiglia.m3e.ui.theme.BrandGreenDeep
import dev.didupfamiglia.m3e.ui.theme.BrandLilac
import dev.didupfamiglia.m3e.ui.theme.BrandRedDeep
import dev.didupfamiglia.m3e.ui.theme.BrandSalmon
import dev.didupfamiglia.m3e.ui.theme.BrandSky
import dev.didupfamiglia.m3e.ui.theme.BrandTeal
import dev.didupfamiglia.m3e.ui.theme.BrandYellowDeep

/**
 * Repository dei dati dell'app: inizializzato con dati dimostrativi
 * (struttura informativa ricostruita dall'app originale, vedi REVERSE_ENGINEERING.md)
 * e sostituibile con i dati reali dell'account Argo dell'utente via [caricaDaArgo].
 */
object SchoolData {

    // ------------------------------------------------------ seed dimostrativo
    val demo_studente = Studente(
        nome = "Sofia",
        cognome = "Bianchi",
        classe = "2^B",
        istituto = "I.I.S. «A. Volta» — Cagliari",
    )
val demo_assenze = listOf(
        Assenza("02/12/2026", "Assenza", "08:00", "13:00", giustificata = true),
        Assenza("25/11/2026", "Ritardo", "08:45", "09:00", giustificata = true),
        Assenza("18/11/2026", "Uscita", "11:00", "11:30", giustificata = false),
        Assenza("07/11/2026", "Assenza", "08:00", "13:00", giustificata = true),
    )
val demo_materie = listOf(
        Materia(
            "Matematica", "Prof.ssa Serra", 7.5,
            listOf(
                Voto("Matematica", "8", "28/11/2026", TipoVoto.GIORNALIERO, "Interrogazione su equazioni"),
                Voto("Matematica", "7", "12/11/2026", TipoVoto.PROVA, "Verifica scritta"),
                Voto("Matematica", "7.5", "20/10/2026", TipoVoto.GIORNALIERO),
            ),
        ),
        Materia(
            "Italiano", "Prof. Marras", 6.5,
            listOf(
                Voto("Italiano", "6", "26/11/2026", TipoVoto.GIORNALIERO, "Tema argomentativo"),
                Voto("Italiano", "7", "05/11/2026", TipoVoto.PROVA, "Analisi del testo"),
            ),
        ),
        Materia(
            "Inglese", "Prof.ssa Ledda", 8.0,
            listOf(
                Voto("Inglese", "8.5", "22/11/2026", TipoVoto.GIORNALIERO, "Speaking test"),
                Voto("Inglese", "7.5", "10/11/2026", TipoVoto.PROVA),
            ),
        ),
        Materia(
            "Storia", "Prof. Pintus", 6.0,
            listOf(
                Voto("Storia", "6", "19/11/2026", TipoVoto.GIORNALIERO, "Rivoluzione industriale"),
            ),
        ),
        Materia(
            "Scienze", "Prof.ssa Loi", 7.0,
            listOf(
                Voto("Scienze", "7", "15/11/2026", TipoVoto.GIORNALIERO, "Sistema nervoso"),
                Voto("Scienze", "7", "28/10/2026", TipoVoto.PROVA),
            ),
        ),
        Materia(
            "Ed. Fisica", "Prof. Sanna", 8.0,
            listOf(
                Voto("Ed. Fisica", "8", "24/11/2026", TipoVoto.GIORNALIERO),
            ),
        ),
    )
val demo_giorni = listOf(
        Giornata(
            "Lunedì 07/12/2026", "Oggi",
            listOf(
                OraLezione("08:00 - 09:00", "Matematica", "Prof.ssa Serra", "Aula 12"),
                OraLezione("09:00 - 10:00", "Matematica", "Prof.ssa Serra", "Aula 12"),
                OraLezione("10:00 - 11:00", "Italiano", "Prof. Marras", "Aula 12"),
                OraLezione("11:00 - 12:00", "Inglese", "Prof.ssa Ledda", "Lab. Lingue"),
                OraLezione("12:00 - 13:00", "Storia", "Prof. Pintus", "Aula 12"),
            ),
            listOf(
                Compito("Matematica", "Esercizi 12-15 pag. 88", "08/12/2026", consegnato = false),
                Compito("Italiano", "Leggere capitolo 4 dei Promessi Sposi", "09/12/2026", consegnato = false),
            ),
        ),
        Giornata(
            "Martedì 08/12/2026", "Domani",
            listOf(
                OraLezione("08:00 - 09:00", "Scienze", "Prof.ssa Loi", "Lab. Scienze"),
                OraLezione("09:00 - 10:00", "Ed. Fisica", "Prof. Sanna", "Palestra"),
                OraLezione("10:00 - 11:00", "Matematica", "Prof.ssa Serra", "Aula 12"),
                OraLezione("11:00 - 12:00", "Arte", "Prof.ssa Melis", "Aula 12"),
            ),
            listOf(
                Compito("Scienze", "Schema sul sistema nervoso", "10/12/2026", consegnato = false),
            ),
        ),
        Giornata(
            "Mercoledì 09/12/2026", "Mercoledì",
            listOf(
                OraLezione("08:00 - 09:00", "Inglese", "Prof.ssa Ledda", "Lab. Lingue"),
                OraLezione("09:00 - 10:00", "Storia", "Prof. Pintus", "Aula 12"),
                OraLezione("10:00 - 11:00", "Italiano", "Prof. Marras", "Aula 12"),
                OraLezione("11:00 - 12:00", "Tecnologia", "Prof. Mura", "Lab. Tecnologia"),
            ),
            emptyList(),
        ),
    )
val demo_bacheca = listOf(
        VoceBacheca(
            "Colloqui con i genitori", "Gentili genitori, si comunica che i colloqui del primo quadrimestre si terranno dal 14 al 18 dicembre. Prenotazioni tramite l'app.",
            "05/12/2026", "Segreteria didattica", allegati = 1, presaVisione = false, categoria = "Scuola",
        ),
        VoceBacheca(
            "Gita a Cagliari — Museo Archeologico", "In allegato il programma della visita guidata di giovedì 11 dicembre e il modulo di autorizzazione da firmare.",
            "03/12/2026", "Prof. Pintus", allegati = 2, presaVisione = true, categoria = "Uscite",
        ),
        VoceBacheca(
            "Sospensione lezioni 8 dicembre", "Si informa che martedì 8 dicembre, festività dell'Immacolata, le lezioni sono sospese.",
            "01/12/2026", "Dirigenza scolastica", allegati = 0, presaVisione = true, categoria = "Scuola",
        ),
        VoceBacheca(
            "Mensa scolastica — menù dicembre", "Pubblicato il menù del mese di dicembre. Eventuali allergie da comunicare alla mensa entro il 10/12.",
            "28/11/2026", "Servizio mensa", allegati = 1, presaVisione = true, categoria = "Mensa",
        ),
        VoceBacheca(
            "Rinnovo circolare biblioteca", "È aperta la prestito libri per le vacanze natalizie. Consegna entro il 19 dicembre.",
            "24/11/2026", "Prof.ssa Melis", allegati = 0, presaVisione = true, categoria = "Scuola",
        ),
    )
val demo_note = listOf(
        NotaDisciplinare("27/11/2026", "Ritardo in aula oltre i 10 minuti senza giustificazione.", "Prof. Marras", presaVisione = false),
        NotaDisciplinare("12/11/2026", "Uso del cellulare durante la lezione.", "Prof. Pintus", presaVisione = true),
        NotaDisciplinare("30/10/2026", "Non ha consegnato il compito assegnato.", "Prof.ssa Serra", presaVisione = true),
    )
val demo_tasse = listOf(
        Tassa("Tassa d'iscrizione a.a. 2026/2027", 45.00, "15/12/2026", StatoTassa.DA_PAGARE, "pagoPA"),
        Tassa("Contributo volontario Fondo Scuola", 60.00, "30/11/2026", StatoTassa.PAGATA, "PagoInRete"),
        Tassa("Quota gita didattica", 35.50, "10/12/2026", StatoTassa.IN_ATTESA, "pagoPA"),
        Tassa("Tassa esami di Stato", 25.00, "15/03/2027", StatoTassa.DA_PAGARE, "PagoOnline"),
    )
val demo_ricevimenti = listOf(
        PrenotazioneRicevimento("Prof.ssa Serra", "Matematica", "11/12/2026", "16:30", "Aula 12", "Supporto su equazioni"),
        PrenotazioneRicevimento("Prof. Marras", "Italiano", "15/12/2026", "17:00", "Online (Meet)", "Preparazione tema"),
    )
val demo_pagellaPrimo = listOf(
        VocePagella("Italiano", "7", 8, "Buona capacità espressiva"),
        VocePagella("Storia", "6", 6, "Impegno costante"),
        VocePagella("Inglese", "8", 9, "Ottima partecipazione"),
        VocePagella("Matematica", "8", 9, "Doti logiche rilevanti"),
        VocePagella("Scienze", "7", 7, ""),
        VocePagella("Ed. Fisica", "8", 8, ""),
        VocePagella("Arte", "7", 7, ""),
        VocePagella("Tecnologia", "7", 7, ""),
    )
val demo_comunicazioni = listOf(
        ComunicazioneUfficiale(
            "Certificazioni e attestazioni — a.a. 2026/2027",
            "Le famiglie possono richiedere le certificazioni della carriera scolastica esclusivamente tramite i canali digitali dell'istituto.",
            "04/12/2026", "Ministero dell'Istruzione e del Merito",
        ),
        ComunicazioneUfficiale(
            "Indicazioni nazionali valutazione",
            "Aggiornamento delle indicazioni operative per la valutazione periodica e finale degli studenti.",
            "20/11/2026", "Ministero dell'Istruzione e del Merito",
        ),
    )
val demo_mensa = listOf(
        PastoMensa("Lunedì 07/12", "Pasta al pomodoro", "Pollo alla griglia", "Verdure miste", "Mela"),
        PastoMensa("Martedì 08/12", "Minestra di legumi", "Merluzzo al forno", "Insalata", "Arancia"),
        PastoMensa("Mercoledì 09/12", "Risotto alla zucca", "Cotoletta", "Finocchi", "Pera"),
    )
val demo_menu = listOf(
        MenuVoce("orario", "Orario", "Lezioni settimanali", CategoriaMenu.DIDATTICA, BrandSky),
        MenuVoce("voti_giornalieri", "Voti giornalieri", "Verifiche e interrogazioni", CategoriaMenu.DIDATTICA, BrandTeal),
        MenuVoce("voti_scrutinio", "Voti scrutinio", "Periodi di valutazione", CategoriaMenu.DIDATTICA, BrandGreenDeep),
        MenuVoce("pagella", "Pagella", "Certificazione delle competenze", CategoriaMenu.DIDATTICA, BrandYellowDeep),
        MenuVoce("compiti", "Compiti assegnati", "Consegne e promemoria", CategoriaMenu.DIDATTICA, BrandSalmon),
        MenuVoce("bacheca", "Bacheca", "Comunicazioni della scuola", CategoriaMenu.COMUNICAZIONE, BrandNavy),
        MenuVoce("bacheca_alunno", "Bacheca alunno", "Messaggi dal docente coordinatore", CategoriaMenu.COMUNICAZIONE, BrandLilac),
        MenuVoce("comunicazioni", "Modulo comunicazioni", "Circolari del Ministero", CategoriaMenu.COMUNICAZIONE, BrandRedDeep),
        MenuVoce("note", "Note disciplinari", "Eventi disciplinari", CategoriaMenu.COMUNICAZIONE, BrandYellowDeep),
        MenuVoce("condivisione_documenti", "Condivisione documenti", "Allegati e consegne", CategoriaMenu.COMUNICAZIONE, BrandTeal),
        MenuVoce("tasse", "Tasse", "Pagamenti e scadenze", CategoriaMenu.SERVIZI, BrandGreenDeep),
        MenuVoce("mensa", "Mensa", "Menù settimanale", CategoriaMenu.SERVIZI, BrandSalmon),
        MenuVoce("ricevimento", "Ricevimento docenti", "Prenota un colloquio", CategoriaMenu.SERVIZI, BrandSky),
        MenuVoce("calendario", "Calendario", "Eventi scolastici", CategoriaMenu.SERVIZI, BrandNavy),
        MenuVoce("appello", "Appello", "Assenze, ritardi, uscite", CategoriaMenu.SERVIZI, BrandRedDeep),
        MenuVoce("documenti_alunno", "Documenti alunno", "Certificati e modulistica", CategoriaMenu.SERVIZI, BrandLilac),
        MenuVoce("profilo", "Profilo", "Dati personali e foto", CategoriaMenu.PERSONALE, BrandTeal),
        MenuVoce("note_personali", "Note personali", "I tuoi promemoria", CategoriaMenu.PERSONALE, BrandYellowDeep),
        MenuVoce("attivita_svolta", "Attività svolta", "Registro delle attività", CategoriaMenu.PERSONALE, BrandGreenDeep),
        MenuVoce("curriculum", "Curriculum", "Percorso scolastico", CategoriaMenu.PERSONALE, BrandSky),
        MenuVoce("pcto", "PCTO", "Orientamento e alternanza", CategoriaMenu.DIDATTICA, BrandSalmon),
        MenuVoce("pfi", "PFI", "Piano formativo individuale", CategoriaMenu.DIDATTICA, BrandLilac),
        MenuVoce("corsi_recupero", "Corsi di recupero", "Debiti e recuperi", CategoriaMenu.DIDATTICA, BrandRedDeep),
        MenuVoce("invalsi", "Invalsi", "Prove standardizzate", CategoriaMenu.DIDATTICA, BrandNavy),
        MenuVoce("promemoria_classe", "Promemoria classe", "Avvisi di classe", CategoriaMenu.COMUNICAZIONE, BrandTeal),
    )

    // ------------------------------------------------------------- stato live
    var studente: Studente = demo_studente
        private set
    var assenze: List<Assenza> = demo_assenze
        private set
    var materie: List<Materia> = demo_materie
        private set
    var giorni: List<Giornata> = demo_giorni
        private set
    var bacheca: List<VoceBacheca> = demo_bacheca
        private set
    var note: List<NotaDisciplinare> = demo_note
        private set
    var tasse: List<Tassa> = demo_tasse
        private set
    var ricevimenti: List<PrenotazioneRicevimento> = demo_ricevimenti
        private set
    var pagellaPrimo: List<VocePagella> = demo_pagellaPrimo
        private set
    var comunicazioni: List<ComunicazioneUfficiale> = demo_comunicazioni
        private set
    var mensa: List<PastoMensa> = demo_mensa
        private set

    val menu: List<MenuVoce> = demo_menu

    /** true quando si mostrano i dati dimostrativi, false con i dati reali Argo. */
    var isDemo: Boolean = true
        private set

    /** Media dichiarata da Argo (stringa con virgola), se disponibile. */
    var mediaArgo: String? = null
        private set

    fun mediaGenerale(): Double {
        mediaArgo?.replace(',', '.')?.toDoubleOrNull()?.let { return it }
        val m = materie.mapNotNull { it.media }
        return if (m.isEmpty()) 0.0 else (m.average() * 100).toLong() / 100.0
    }

    fun conteggiAppello(): Triple<Int, Int, Int> {
        var a = 0; var r = 0; var u = 0
        assenze.forEach {
            when (it.tipo) {
                "Assenza" -> a++
                "Ritardo" -> r++
                "Uscita" -> u++
            }
        }
        return Triple(a, r, u)
    }

    /**
     * Sostituisce i dati dimostrativi con i dati reali scaricati dall'account
     * Argo dell'utente. Le sezioni non coperte dall'API (tasse, ricevimenti,
     * pagella, comunicazioni, mensa) mantengono i valori dimostrativi.
     */
    fun caricaDaArgo(dati: ArgoMapper.DatiReali) {
        val nominativo = dati.nominativo.trim()
        val nome = nominativo.substringBeforeLast(' ').ifBlank { nominativo }
        val cognome = nominativo.substringAfterLast(' ', "")
        studente = Studente(
            nome = nome.ifBlank { studente.nome },
            cognome = cognome.ifBlank { studente.cognome },
            classe = dati.classe.ifBlank { studente.classe },
            istituto = dati.scuola.ifBlank { studente.istituto },
        )
        if (dati.materie.isNotEmpty()) materie = dati.materie
        if (dati.giornate.isNotEmpty()) giorni = dati.giornate
        if (dati.bacheca.isNotEmpty()) bacheca = dati.bacheca
        if (dati.note.isNotEmpty()) note = dati.note
        if (dati.assenze.isNotEmpty()) assenze = dati.assenze
        mediaArgo = dati.mediaGenerale?.toString()?.replace('.', ',')
        isDemo = false
    }

    /** Torna ai dati dimostrativi (logout). */
    fun resetDemo() {
        studente = demo_studente
        assenze = demo_assenze
        materie = demo_materie
        giorni = demo_giorni
        bacheca = demo_bacheca
        note = demo_note
        tasse = demo_tasse
        ricevimenti = demo_ricevimenti
        pagellaPrimo = demo_pagellaPrimo
        comunicazioni = demo_comunicazioni
        mensa = demo_mensa
        mediaArgo = null
        isDemo = true
    }
}
