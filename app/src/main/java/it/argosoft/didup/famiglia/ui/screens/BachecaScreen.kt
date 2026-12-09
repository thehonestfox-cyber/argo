package it.argosoft.didup.famiglia.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.data.VoceBacheca
import it.argosoft.didup.famiglia.ui.components.AccentIcon
import it.argosoft.didup.famiglia.ui.components.AppIcons
import it.argosoft.didup.famiglia.ui.components.StatusPill
import it.argosoft.didup.famiglia.ui.theme.BrandGreen
import it.argosoft.didup.famiglia.ui.theme.BrandYellow

/**
 * Bacheca: comunicazioni della scuola con ricerca e presa visione
 * (evidenze: "bacheca/search-icon.svg", "bacheca/presa-visione-grey-icon.svg").
 */
@Composable
fun BachecaScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val voci = DemoData.bacheca.filter {
        query.isBlank() || it.titolo.contains(query, ignoreCase = true) || it.testo.contains(query, ignoreCase = true)
    }

    DetailScaffold(titolo = "Bacheca", onBack = onBack) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cerca nella bacheca…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(voci) { voce -> BachecaCard(voce = voce) }
            }
        }
    }
}

@Composable
private fun BachecaCard(voce: VoceBacheca) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (voce.presaVisione) MaterialTheme.colorScheme.surfaceContainerLow
            else BrandYellow.copy(alpha = 0.12f),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccentIcon(icon = AppIcons.Megaphone, accent = MaterialTheme.colorScheme.primary, size = 40)
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(voce.titolo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(voce.mittente, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(voce.testo, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(
                    text = voce.data,
                    container = MaterialTheme.colorScheme.surfaceContainerHigh,
                    content = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (voce.allegati > 0) {
                    StatusPill(
                        text = "${voce.allegati} allegat${if (voce.allegati == 1) "o" else "i"}",
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        content = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.BadgeCheck,
                        contentDescription = null,
                        tint = if (voce.presaVisione) BrandGreen else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (voce.presaVisione) "Presa visione" else "Da leggere",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (voce.presaVisione) BrandGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Note disciplinari con presa visione (evidenze: "note_disciplinari/presa-visione-*").
 */
@Composable
fun NoteScreen(onBack: () -> Unit) {
    DetailScaffold(titolo = "Note disciplinari", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(DemoData.note) { nota ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (nota.presaVisione) MaterialTheme.colorScheme.surfaceContainerLow
                        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                nota.data,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.weight(1f))
                            StatusPill(
                                text = if (nota.presaVisione) "Presa visione" else "Da firmare",
                                container = if (nota.presaVisione) BrandGreen.copy(alpha = 0.2f) else BrandYellow.copy(alpha = 0.3f),
                                content = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(nota.descrizione, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            nota.docente,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compiti assegnati raggruppati per data (evidenze: "compiti/", "diario/consegna-compiti-icon.svg").
 */
@Composable
fun CompitiScreen(onBack: () -> Unit) {
    val compiti = DemoData.giorni.flatMap { g -> g.compiti.map { g.data to it } }
    DetailScaffold(titolo = "Compiti assegnati", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(compiti) { (data, compito) ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        AccentIcon(
                            icon = AppIcons.ClipboardCheck,
                            accent = MaterialTheme.colorScheme.primary,
                            size = 42,
                        )
                        Spacer(Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(compito.materia, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(compito.descrizione, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            StatusPill(
                                text = "Consegna: ${compito.dataConsegna}",
                                container = MaterialTheme.colorScheme.secondaryContainer,
                                content = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
