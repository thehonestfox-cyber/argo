package dev.didupfamiglia.m3e.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import dev.didupfamiglia.m3e.data.SchoolData
import dev.didupfamiglia.m3e.data.Giornata
import dev.didupfamiglia.m3e.ui.components.AccentIcon
import dev.didupfamiglia.m3e.ui.components.AppIcons
import dev.didupfamiglia.m3e.ui.components.StatusPill
import dev.didupfamiglia.m3e.ui.theme.BrandGreen
import dev.didupfamiglia.m3e.ui.theme.BrandSalmon
import dev.didupfamiglia.m3e.ui.theme.BrandSky
import dev.didupfamiglia.m3e.ui.theme.BrandTeal

/**
 * Diario: lezioni del giorno e compiti da consegnare
 * (evidenze: icone "ora-lezione" e "consegna-compiti" nell'APK originale).
 */
@Composable
fun DiarioScreen(onOpen: (String) -> Unit) {
    var selectedDay by remember { mutableStateOf(0) }
    val giorni = SchoolData.giorni
    val giorno = giorni[selectedDay]

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text("Diario", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Lezioni e compiti",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Selettore giorno — chip a pillola
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            giorni.forEachIndexed { index, g ->
                DayChip(
                    label = g.titolo,
                    date = g.data.substringAfterLast(" "),
                    selected = index == selectedDay,
                    modifier = Modifier.weight(1f),
                ) { selectedDay = index }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AccentIcon(icon = AppIcons.Clock, accent = BrandSky, size = 36)
                    Text("Lezioni", style = MaterialTheme.typography.titleMedium)
                }
            }
            if (giorno.lezioni.isEmpty()) {
                item {
                    Text(
                        "Nessuna lezione per questo giorno",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(giorno.lezioni) { ora ->
                LezioneCard(giornata = giorno, index = giorno.lezioni.indexOf(ora), ora = ora)
            }

            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AccentIcon(icon = AppIcons.ClipboardCheck, accent = BrandSalmon, size = 36)
                    Text("Compiti assegnati", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Vedi tutti",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onOpen("compiti") },
                    )
                }
            }
            if (giorno.compiti.isEmpty()) {
                item {
                    Text(
                        "Nessun compito per questo giorno",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(giorno.compiti) { compito ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clickable { onOpen("compiti") },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = BrandSalmon.copy(alpha = 0.12f)),
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(compito.materia, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(compito.descrizione, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            StatusPill(
                                text = "Consegna ${compito.dataConsegna}",
                                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                                content = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (compito.consegnato) {
                            Box(
                                modifier = Modifier.size(28.dp).background(BrandGreen, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon2()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Icon2() {
    Icon(imageVector = AppIcons.Check, contentDescription = "Consegnato", tint = androidx.compose.ui.graphics.Color.White)
}

@Composable
private fun DayChip(
    label: String,
    date: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = date,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun LezioneCard(giornata: Giornata, index: Int, ora: dev.didupfamiglia.m3e.data.OraLezione) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = BrandTeal.copy(alpha = 0.10f)),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (ora.ora.contains(" - ") || ora.ora.contains("- ")) {
                    Text(ora.ora.substringBefore(" - "), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(ora.ora.substringAfter("- "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(ora.ora, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(ora.materia, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(ora.docente, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusPill(
                text = ora.aula,
                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                content = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
