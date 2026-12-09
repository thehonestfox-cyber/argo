package dev.didupfamiglia.m3e.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.didupfamiglia.m3e.data.SchoolData
import dev.didupfamiglia.m3e.data.StatoTassa
import dev.didupfamiglia.m3e.ui.components.AccentIcon
import dev.didupfamiglia.m3e.ui.components.AppIcons
import dev.didupfamiglia.m3e.ui.components.StatusPill
import dev.didupfamiglia.m3e.ui.theme.BrandGreen
import dev.didupfamiglia.m3e.ui.theme.BrandRed
import dev.didupfamiglia.m3e.ui.theme.BrandYellow
import java.util.Locale

/**
 * Tasse e pagamenti (evidenze: "tasse/pagoPA-icon.svg", "tasse/pagoInRete.png",
 * "tasse/visto-giallo.svg", "tasse/visto-rosso.svg").
 */
@Composable
fun TasseScreen(onBack: () -> Unit) {
    DetailScaffold(titolo = "Tasse", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Da pagare", style = MaterialTheme.typography.labelLarge)
                        Text(
                            String.format(
                                Locale.ITALY,
                                "€ %.2f",
                                SchoolData.tasse.filter { it.stato != StatoTassa.PAGATA }.sumOf { it.importo },
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            items(SchoolData.tasse) { tassa ->
                val (container, content, label) = when (tassa.stato) {
                    StatoTassa.PAGATA -> Triple(BrandGreen.copy(alpha = 0.2f), BrandGreen, "Pagata")
                    StatoTassa.IN_ATTESA -> Triple(BrandYellow.copy(alpha = 0.3f), MaterialTheme.colorScheme.onSurface, "In attesa")
                    StatoTassa.DA_PAGARE -> Triple(BrandRed.copy(alpha = 0.2f), BrandRed, "Da pagare")
                }
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        AccentIcon(icon = AppIcons.Receipt, accent = MaterialTheme.colorScheme.primary, size = 42)
                        Spacer(Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tassa.descrizione, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Scadenza ${tassa.scadenza} — ${tassa.canale}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            StatusPill(text = label, container = container, content = content)
                        }
                        Text(
                            String.format(Locale.ITALY, "€ %.2f", tassa.importo),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Ricevimento docenti: prenotazione colloqui (evidenze: "ricevimento/add-icon.svg",
 * "ricevimento/clock-prenotazione-ricevimento.svg", "ricevimento/luogo-icon.svg").
 */
@Composable
fun RicevimentoScreen(onBack: () -> Unit) {
    DetailScaffold(
        titolo = "Ricevimento docenti",
        onBack = onBack,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { },
                icon = { Icon(AppIcons.Plus, contentDescription = null) },
                text = { Text("Prenota") },
                shape = MaterialTheme.shapes.extraLarge,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(SchoolData.ricevimenti) { pren ->
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AccentIcon(icon = AppIcons.School, accent = MaterialTheme.colorScheme.secondary, size = 42)
                            Spacer(Modifier.size(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pren.docente, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(pren.materia, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(
                                text = "Confermato",
                                container = BrandGreen.copy(alpha = 0.2f),
                                content = BrandGreen,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(AppIcons.Clock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text("${pren.data} — ${pren.ora}", style = MaterialTheme.typography.bodySmall)
                            Icon(AppIcons.ShieldPrivacy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text(pren.luogo, style = MaterialTheme.typography.bodySmall)
                        }
                        if (pren.note.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(pren.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/** Pagella / scrutinio (evidenza: "scrutinio/icon-scrutinio.svg", "menu/pagella.svg"). */
@Composable
fun PagellaScreen(onBack: () -> Unit) {
    DetailScaffold(titolo = "Pagella", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Certificazione delle competenze",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text(
                            "Primo quadrimestre a.a. 2026/2027 — ${SchoolData.studente.nomeCompleto}, ${SchoolData.studente.classe}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                    }
                }
            }
            items(SchoolData.pagellaPrimo) { voce ->
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(voce.materia, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (voce.note.isNotEmpty()) {
                                Text(voce.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(voce.voto, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                            Text("credito ${voce.credito}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/** Appello: assenze, ritardi, uscite (evidenze: "appello/assenza-icon.svg" ecc.). */
@Composable
fun AppelloScreen(onBack: () -> Unit) {
    DetailScaffold(titolo = "Appello", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(SchoolData.assenze) { assenza ->
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        AccentIcon(
                            icon = when (assenza.tipo) {
                                "Ritardo" -> AppIcons.Clock
                                "Uscita" -> AppIcons.Logout
                                else -> AppIcons.ShieldPrivacy
                            },
                            accent = when (assenza.tipo) {
                                "Ritardo" -> BrandYellow
                                "Uscita" -> MaterialTheme.colorScheme.secondary
                                else -> BrandRed
                            },
                            size = 42,
                        )
                        Spacer(Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(assenza.tipo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                buildString {
                                    append(assenza.data)
                                    if (assenza.da.isNotBlank() || assenza.a.isNotBlank()) {
                                        append(" — dalle ${assenza.da} alle ${assenza.a}")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPill(
                            text = if (assenza.giustificata) "Giustificata" else "Da giustificare",
                            container = if (assenza.giustificata) BrandGreen.copy(alpha = 0.2f) else BrandRed.copy(alpha = 0.15f),
                            content = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/** Mensa scolastica (evidenza: "panoramica/mensa-icon.svg"). */
@Composable
fun MensaScreen(onBack: () -> Unit) {
    DetailScaffold(titolo = "Mensa", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(SchoolData.mensa) { pasto ->
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(pasto.data, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        listOf("Primo" to pasto.primo, "Secondo" to pasto.secondo, "Contorno" to pasto.contorno, "Frutta" to pasto.frutta).forEach { (k, v) ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                Text("$k:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(width = 90.dp, height = 20.dp))
                                Text(v, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Modulo comunicazioni — circolari del Ministero (evidenza: "modulo_comunicazioni/logo-mim.svg"). */
@Composable
fun ComunicazioniScreen(onBack: () -> Unit) {
    DetailScaffold(titolo = "Modulo comunicazioni", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(SchoolData.comunicazioni) { com ->
                Card(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AccentIcon(icon = AppIcons.Megaphone, accent = BrandRed, size = 40)
                            Spacer(Modifier.size(12.dp))
                            Column {
                                Text(com.ente, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(com.data, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(com.titolo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(com.testo, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
