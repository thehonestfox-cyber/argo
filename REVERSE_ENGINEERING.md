# Reverse Engineering di didUP Famiglia 1.31.1

> Report di analisi dell'APK `it.argosoft.didup.famiglia.new-1.31.1.apk`
> che documenta la ricostruzione dell'app in Kotlin + Jetpack Compose
> con Material 3 Expressive (`didUP Famiglia M3E` v1.0.0, app indipendente).

## 1. File analizzato

| Campo | Valore |
|---|---|
| File | `it.argosoft.didup.famiglia.new-1.31.1.apk` |
| MD5 | `23ffaad9efc8c25cd1f66bacca0126d1` |
| Dimensione | 6.776.353 byte (~6,5 MB) |
| Package | `it.argosoft.didup.famiglia.new` |
| Label | **didUP Famiglia** |
| Versione | 1.31.1 (versionCode 461) |
| minSdk / targetSdk / compileSdk | 24 / 36 / 36 |
| Build originale | AGP 8.9.1, Gradle 8.12, Kotlin 2.3.x (da `app-metadata.properties`, `kotlin-tooling-metadata.json`) |
| VCS info | `NO_SUPPORTED_VCS_FOUND` (build senza info di repository) |

App di **Argo Software** per le famiglie: consultazione della vita scolastica
(voti, assenze, compiti, bacheca, tasse, mensa, ricevimento docenti…).

## 2. Metodo di analisi

1. **Unzip dell'APK** — inventario file, asset, risorse.
2. **Androguard 4.1.4** (Python) — parsing di `AndroidManifest.xml` (AXML binario),
   `resources.arsc`, analisi stringhe di `classes.dex` / `classes2.dex`.
3. **Analisi statica degli asset Flutter** — nomi e contenuto degli SVG
   (`assets/flutter_assets/assets/**`) come evidenza delle schermate e della palette.
4. **Metadati di build** — `META-INF/com/android/build/gradle/app-metadata.properties`,
   `kotlin-tooling-metadata.json`, `META-INF/version-control-info.textproto`.

Vincolo ambientale: la rete del sandbox consente solo GitHub/npm/PyPI, quindi gli
strumenti Java (apktool/jadx) non sono stati scaricabili dai release asset;
l'analisi è stata fatta interamente con tool Python + ispezione binaria.

## 3. Architettura dell'originale

L'app è un'app **Flutter/Dart** con host Android nativo:

- **UI**: Flutter (widget tree Dart compilato in AOT — `libapp.so` non presente
  nell'APK condiviso: le librerie native `libflutter.so`/`libapp.so` sono state
  rimosse, quindi il codice Dart/UI non è decompilabile da questo artifact).
- **Assets Flutter**: icone SVG per feature, font **Poppins** (5 pesi),
  `MaterialIcons`, shader `ink_sparkle.frag`/`stretch_effect.frag`.
- **Plugin Flutter** (dal manifest e dagli asset `packages/`):
  `firebase_core`, `firebase_messaging`, `firebase_analytics`, `image_picker`,
  `ucrop` (ritaglio foto profilo), `open_file`, `share_plus`, `url_launcher`,
  `flutter_inappwebview`, `youtube_player_flutter`, `font_awesome_flutter`,
  `tabler_icons_plus`, `cupertino_icons`, `appauth` (login OpenID Connect).
- **Lato Android**: Apache Tika + XMP/Adobe namespaces (rilevamento/parsing
  metadati documenti), CameraX, Play Services, FCM.

### Manifest — permessi

`INTERNET`, `CAMERA`, `RECORD_AUDIO`, `VIBRATE`, `WAKE_LOCK`,
`POST_NOTIFICATIONS`, `READ_MEDIA_IMAGES/VIDEO/AUDIO`,
`READ/WRITE_EXTERNAL_STORAGE`, `ACCESS_NETWORK_STATE`,
AdServices (`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`).

### Componenti principali

- Activity: `it.argosoft.didup.famiglia.MainActivity` (entry Flutter),
  `net.openid.appauth.*` (AuthorizationManagementActivity,
  RedirectUriReceiverActivity) → **login OAuth2/OIDC**,
  `com.yalantis.ucrop.UCropActivity` (crop avatar),
  `flutter_inappwebview` (browser integrato/TWA).
- Notification channel: `famiglia_default_channel` (FCM).
- Firebase config in `resources.arsc`: chiavi presenti (`google_app_id`,
  `gcm_defaultSenderId`, `project_id`, …) ma valorizzate a runtime dal Dart
  (`not_set`/vuoto) — nessun segreto nell'artifact.

## 4. Feature set ricostruito dagli asset

Le cartelle di `assets/flutter_assets/assets/` mappano 1:1 le schermate:

| Asset/evidenza | Feature |
|---|---|
| `tab/panoramica-icon`, `tab/diario-icon`, `tab/menu-icon`, `tab/home-*` | Bottom nav: **Panoramica / Diario / Menu** |
| `panoramica/macchia-*` (blu, gialla, lilla, rossa, salmone, verde…) | Dashboard con card colorate ("macchie") |
| `panoramica/mostra-media-button`, `nascondi-media-button`, `media-nascosta` | Media voti con **privacy toggle** mostra/nascondi |
| `appello/assenza-*`, `ritardo-*`, `uscita-*` | Appello: assenze, ritardi, uscite |
| `voti/grafico-voti*`, `voti/icon-note`, `menu/voti-giornalieri`, `menu/voti-scrutinio` | Voti giornalieri + scrutinio con grafico |
| `menu/pagella`, `scrutinio/icon-scrutinio*` | Pagella / certificazione competenze |
| `menu/orario`, `orario/clock-orario-icon` | Orario settimanale |
| `menu/bacheca*`, `bacheca/search-icon*`, `presa-visione-*` | Bacheca con ricerca e presa visione |
| `menu/compiti-assegnati`, `compiti/calendario-compiti-icon`, `diario/consegna-compiti-icon` | Compiti assegnati / consegne |
| `menu/note-personali`, `note_disciplinari/presa-visione-*` | Note disciplinari con firma |
| `menu/condivisione-documenti`, `condivisione_documenti/*` | Condivisione documenti (allegati, visto, trash) |
| `menu/tasse-icon`, `tasse/pagoPA-icon`, `pagoInRete`, `pagonline-icon`, `visto-giallo/rosso` | Tasse: pagoPA/PagoInRete/PagoOnline con stati |
| `panoramica/mensa-icon` | Mensa scolastica |
| `menu/ricevimento-docenti`, `ricevimento/add-icon`, `clock-prenotazione-*`, `luogo-icon`, `edit-icon` | Prenotazione ricevimento docenti |
| `menu/documenti-alunno`, `images/tipo-file/*`, `vario/file-icon-reader-pdf` | Documenti (pdf/doc/img/zip) |
| `modulo_comunicazioni/logo-mim` | Comunicazioni ufficiali del Ministero (MIM) |
| `menu/calendario`, `menu/pcto`, `menu/pfi`, `menu/invalsi`, `menu/corsi-recupero`, `menu/curriculum`, `menu/attivita-svolta`, `menu/promemoria-classe`, `menu/altri-profili` | Ulteriori voci di menu |
| `profilo/camera-profilo`, `gallery`, `edit`, `trash_foto_profilo`, `avatar/pupo*` | Profilo con foto (camera/galleria/crop) |

## 5. Brand identity estratta

- **Colori** (dai fill SVG): `#34558B` (blu Argo, primario), `#213456` (blu scuro),
  `#00A4B8` (ciano), `#FCBB41`/`#F8B133` (giallo), `#FF565E`/`#EA5C47` (rosso),
  `#3ED598`/`#7ABB63` (verde), `#51ADE1`/`#6BAEDD` (azzurro), lilla, salmone,
  grigi `#BDBDBD`/`#E6E6E6`/`#232026`.
- **Font**: Poppins (Light/Regular/Medium/Bold/Thin) — riutilizzato nella
  ricostruzione (licenza SIL OFL).
- **Logo**: `vario/nuovo-logo.svg` — casa-stilizzata bianca con "codino" da
  bolla di chat e confetti colorati; convertito in VectorDrawable
  (`ic_didup_logo.xml`, `ic_launcher_foreground.xml`) e usato anche per la
  adaptive icon.

## 6. Ricostruzione (mapping → app nuova)

L'APK condiviso non contiene il Dart AOT snapshot, quindi l'UI è stata
**rielaborata nativamente** in Material 3 Expressive fedele alla struttura:

| Originale (evidenza) | Ricostruzione M3E |
|---|---|
| Flutter + Poppins | Jetpack Compose + Material 3 Expressive + Poppins |
| Login OIDC (AppAuth) | `LoginScreen` (flow demo, architettura pronta per OIDC) |
| Panoramica + macchie colorate | `PanoramicaScreen` con card blob, stat appello, media con privacy toggle, FAB expressivo |
| Diario (lezioni + consegne) | `DiarioScreen` con selettore giorni |
| Menu completo | `MenuScreen` (25 voci raggruppate per categoria) |
| Voti + grafico | `VotiScreen` (SegmentedButton, grafico Canvas) |
| Orario / Bacheca / Compiti / Note / Tasse / Mensa / Pagella / Appello / Ricevimento / Comunicazioni / Profilo | Schermate dedicate con dati dimostrativi |

Differenza dichiarata: i dati sono **locali e dimostrativi** (nessun endpoint API
recuperabile dall'artifact — le chiamate vivevano nel Dart). L'architettura dati
(`data/Models.kt`, `data/SchoolData.kt`) è pronta per essere sostituita da un
repository REST/OIDC reale.

## 7. Note di sicurezza

- Nessun segreto estratto: la config Firebase è placeholder (`not_set`).
- L'APK ricostruito è un'**app a parte**: applicationId proprio
  (`dev.didupfamiglia.m3e`, vs `it.argosoft.didup.famiglia.new` dell'originale),
  versioning indipendente e firma diversa (keystore generata in CI). Si installa
  affiancata all'originale e **non può sostituire né aggiornare l'app ufficiale**.
- Questa ricostruzione non è affiliata ad Argo Software; è un esercizio di
  reverse engineering/Material 3 Expressive.

## 8. Accesso ai dati reali (v1.1.0)

Dalla v1.1.0 l'app accede ai dati reali dell'utente autenticandosi con il
proprio account Argo (codice scuola + username + password). Il protocollo di
didUP Famiglia — non documentato pubblicamente — è stato ricostruito dal
traffico dell'app ufficiale tramite implementazioni open source di terze parti
(ad es. `ha-didup-famiglia`, `portaleargo-api`, `didupwrapper`,
`myschooldiary`), con verifica incrociata delle costanti estratte dall'APK.

### Flusso di autenticazione (`data/argo/`)

1. **OAuth2 + PKCE** su `auth.portaleargo.it/oauth2/auth` (S256, state/nonce
   casuali, `prompt=login`, redirect `it.argosoft.didup.famiglia.new://login-callback`).
2. **SSO** form-POST a `www.portaleargo.it/auth/sso/login` con
   `famiglia_customer_code` = codice scuola, username, password.
3. Gestione della catena di redirect/consenso fino al `code` OAuth
   (lato server può proporre una pagina HTML di consenso da seguire).
4. **Token exchange** su `.../oauth2/token` (PKCE `code_verifier`).
5. **Login applicativo** `POST login` → profili figli (`token`, `codMin`,
   `opzioni`) e `GET profilo` → anagrafica, classe, scuola, anno.
6. **Dashboard** `POST dashboard/dashboard` → voti, medie, compiti,
   registro/lezioni, bacheca, note, assenze, promemoria.

### API usate (`data/argo/ArgoClient.kt`)

- Base primaria `https://didattica.portaleargo.it/famiglia/api/` (web, attiva);
  fallback legacy `https://www.portaleargo.it/appfamiglia/api/rest/`.
- Header richiesti: `argo-client-version`, `Authorization: Bearer`,
  `x-auth-token`, `x-cod-min` (+ `os-type: WEB` sull'API Famiglia).
- HTTP 410 = versione client respinta; 429 = rate limit; 401/403 = re-login.
- Mapping difensivo dei campi JSON (`data/argo/ArgoMapper.kt`): nomi alternativi
  e mai crash su campi mancanti, come fanno i client open source di riferimento.

### Limiti dichiarati

- Le API sono **non ufficiali** e possono cambiare senza preavviso.
- Sezioni non coperte dalle chiamate usate (tasse, ricevimenti, pagella,
  mensa, comunicazioni ministeriali) restano dimostrative.
- Le credenziali dell'utente restano solo sul suo dispositivo (SharedPreferences)
  e vengono usate esclusivamente per accedere al proprio account Argo.
