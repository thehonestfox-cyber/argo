# didUP Famiglia — Material 3 Expressive rebuild

Ricostruzione dell'app scolastica **didUP Famiglia** (Argo Software,
`it.argosoft.didup.famiglia.new` v1.31.1) ottenuta tramite **reverse
engineering** dell'APK originale e riscrittura nativa in
**Kotlin + Jetpack Compose + Material 3 Expressive**.

- 📄 [`REVERSE_ENGINEERING.md`](REVERSE_ENGINEERING.md) — report completo dell'analisi
- 🎨 Palette del brand (`#34558B`, `#00A4B8`, `#FCBB41`…) e font Poppins estratti dall'APK
- 📱 **App indipendente**: applicationId `dev.didupfamiglia.m3e`, versionName `1.0.0` —
  si installa affiancata all'app ufficiale e **non la aggiorna mai**

## Schermate

Login (OIDC-ready) → bottom nav **Panoramica · Diario · Menu**, con dettagli:
Voti (con grafico), Orario, Bacheca, Compiti, Note disciplinari, Tasse (pagoPA),
Mensa, Pagella, Appello, Ricevimento docenti, Comunicazioni (MIM), Profilo.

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
