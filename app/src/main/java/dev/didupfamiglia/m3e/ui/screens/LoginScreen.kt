package dev.didupfamiglia.m3e.ui.screens

import androidx.compose.foundation.Image
import dev.didupfamiglia.m3e.ui.components.AppIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.didupfamiglia.m3e.R
import dev.didupfamiglia.m3e.data.SchoolData
import dev.didupfamiglia.m3e.data.argo.ArgoAuthException
import dev.didupfamiglia.m3e.data.argo.ArgoClient
import dev.didupfamiglia.m3e.data.argo.ArgoMapper
import dev.didupfamiglia.m3e.data.argo.ArgoOutdatedClientException
import dev.didupfamiglia.m3e.data.argo.SessionStore
import dev.didupfamiglia.m3e.ui.components.EyeIcon
import dev.didupfamiglia.m3e.ui.components.EyeOffIcon
import dev.didupfamiglia.m3e.ui.components.M3ExpressiveLoader
import dev.didupfamiglia.m3e.ui.theme.PillShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Login con le credenziali Argo dell'utente (codice scuola + username + password).
 * In alternativa è possibile proseguire con i dati dimostrativi.
 */
@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val client = remember { ArgoClient() }

    var codiceScuola by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var ricorda by remember { mutableStateOf(true) }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var loadingDemo by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    // Accesso automatico se c'è una sessione salvata.
    var autoTentato by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (autoTentato) return@LaunchedEffect
        autoTentato = true
        val salvata = SessionStore.carica(context)
        if (salvata != null) {
            codiceScuola = salvata.codiceScuola
            username = salvata.username
            password = salvata.password ?: ""
            val refresh = salvata.refreshToken
            if (refresh != null) {
                loading = true
                val esito = withContext(Dispatchers.IO) {
                    runCatching {
                        val profili = client.ripristina(refresh)
                        val profilo = profili.first()
                        val dash = client.dashboard(profilo)
                        ArgoMapper.completa(
                            dash, profilo.nominativo, profilo.classe,
                            profilo.scuola, profilo.annoScolastico,
                        )
                    }
                }
                loading = false
                esito.onSuccess { dati ->
                    SchoolData.caricaDaArgo(dati)
                    SessionStore.salvaRefresh(context, client.refreshTokenCorrente)
                    onLoggedIn()
                }
            }
        }
    }

    fun messaggioErrore(t: Throwable): String = when (t) {
        is ArgoAuthException -> "Credenziali errate o accesso negato.\nControlla codice scuola, username e password."
        is ArgoOutdatedClientException -> "Argo rifiuta questa versione dell'app: riprova più tardi."
        else -> "Impossibile contattare Argo (${t.message ?: "errore di rete"}).\nRiprova o usa la modalità demo."
    }

    fun accedi() {
        if (codiceScuola.isBlank() || username.isBlank() || password.isBlank()) {
            error = "Inserisci codice scuola, username e password"
            return
        }
        error = null
        loading = true
        scope.launch {
            val esito = withContext(Dispatchers.IO) {
                runCatching {
                    val profili = client.login(
                        codiceScuola.trim().uppercase(),
                        username.trim(),
                        password,
                    )
                    val profilo = profili.first()
                    val dash = client.dashboard(profilo)
                    ArgoMapper.completa(
                        dash, profilo.nominativo, profilo.classe,
                        profilo.scuola, profilo.annoScolastico,
                    )
                }
            }
            loading = false
            esito.onSuccess { dati ->
                SchoolData.caricaDaArgo(dati)
                SessionStore.salva(
                    context,
                    codiceScuola.trim().uppercase(),
                    username.trim(),
                    if (ricorda) password else null,
                    client.refreshTokenCorrente,
                )
                onLoggedIn()
            }.onFailure { t ->
                error = messaggioErrore(t)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Logo estratto dal reverse engineering dell'APK originale.
            Image(
                painter = painterResource(id = R.drawable.ic_didup_logo),
                contentDescription = "Logo didUP Famiglia",
                modifier = Modifier.size(120.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "didUP Famiglia M3E",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Accedi con il tuo account Argo per vedere i dati reali",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = codiceScuola,
                onValueChange = { codiceScuola = it; error = null },
                label = { Text("Codice scuola") },
                leadingIcon = { Icon(AppIcons.School, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it; error = null },
                label = { Text("Nome utente") },
                leadingIcon = { Icon(AppIcons.Mail, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text("Password") },
                leadingIcon = { Icon(AppIcons.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) EyeOffIcon else EyeIcon,
                            contentDescription = if (passwordVisible) "Nascondi password" else "Mostra password",
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); accedi() }),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Checkbox(checked = ricorda, onCheckedChange = { ricorda = it })
                Text(
                    "Ricorda le credenziali su questo dispositivo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (error != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { accedi() },
                enabled = !loading && !loadingDemo,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                if (loading) {
                    M3ExpressiveLoader()
                } else {
                    Text("Accedi ad Argo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    loadingDemo = true
                    SchoolData.resetDemo()
                    loadingDemo = false
                    onLoggedIn()
                },
                enabled = !loading && !loadingDemo,
                shape = PillShape,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text("Continua con i dati dimostrativi")
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { error = "Contatta la segreteria della scuola per il recupero" }) {
                Text("Hai dimenticato la password?")
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Le credenziali restano sul tuo dispositivo e vengono usate solo per accedere al tuo account Argo.\nRicostruzione open source non ufficiale — v1.1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.tertiary, CircleShape),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
