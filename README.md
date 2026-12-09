# didUP Famiglia — Material 3 Expressive rebuild

Ricostruzione dell'app scolastica **didUP Famiglia** (Argo Software,
`it.argosoft.didup.famiglia.new` v1.31.1) ottenuta tramite **reverse
engineering** dell'APK originale e riscrittura nativa in
**Kotlin + Jetpack Compose + Material 3 Expressive**.

- 📄 [`REVERSE_ENGINEERING.md`](REVERSE_ENGINEERING.md) — report completo dell'analisi
- 🎨 Palette del brand (`#34558B`, `#00A4B8`, `#FCBB41`…) e font Poppins estratti dall'APK
- 📱 **App indipendente**: applicationId `dev.didupfamiglia.m3e`, versionName `1.1.0` —
  si installa affiancata all'app ufficiale e **non la aggiorna mai**

## Schermate

Login (account Argo reale o modalità demo) → bottom nav **Panoramica · Diario · Menu**, con dettagli:
Voti (con grafico), Orario, Bacheca, Compiti, Note disciplinari, Tasse (pagoPA),
Mensa, Pagella, Appello, Ricevimento docenti, Comunicazioni (MIM), Profilo.

## Dati reali Argo (v1.1.0)

Dalla v1.1.0 l'app accede ai **dati reali** dell'utente autenticandosi con il
proprio account Argo: *codice scuola* + *username* + *password*.

- Flusso di autenticazione ricostruito dal protocollo di didUP Famiglia
  (OAuth2/PKCE + SSO Argo, `data/argo/`): vedi `REVERSE_ENGINEERING.md` §8.
- **Sezioni reali**: voti e medie, compiti, diario/registro delle lezioni,
  bacheca, note disciplinari, assenze/ritardi/uscite, dati anagrafici.
- **Sezioni dimostrative** (non coperte dalle API usate): tasse, ricevimenti,
  pagella, mensa, comunicazioni ministeriali.
- Le credenziali restano **solo sul dispositivo** (SharedPreferences) e vengono
  usate esclusivamente per accedere al proprio account; con "Ricorda le
  credenziali" disattivato viene conservata solo la sessione.
- **Modalità demo** sempre disponibile dal login, senza credenziali.

> ⚠️ Le API di Argo sono **non ufficiali** e possono cambiare o essere
> disattivate in qualsiasi momento; l'app segnala ogni errore senza bloccarsi.

## Build

```bash
./gradlew assembleRelease
```

Richiede JDK 17 e il download delle dipendenze da Google Maven/Maven Central.
In assenza di keystore di release, la build usa la firma di debug (come nei
campioni ufficiali Android). La CI (`.github/workflows/android-release.yml`)
genera una keystore di release e pubblica l'APK come **GitHub Release**.

## Material 3 Expressive

- Color scheme dinamico (Dynamic Color su Android 12+) o palette Argo custom
- Shape scalari generosi, bottoni a pillola, card "blob"
- `LoadingIndicator` M3 Expressive, FAB con rotazione espansa, `SegmentedButton`
- Tipografia Poppins sul type scale M3

---

*Ricostruzione indipendente a scopo didattico — non affiliata ad Argo Software.*
