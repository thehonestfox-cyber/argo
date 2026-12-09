package it.argosoft.didup.famiglia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.argosoft.didup.famiglia.data.DemoData
import it.argosoft.didup.famiglia.ui.components.StatusPill
import it.argosoft.didup.famiglia.ui.theme.BrandLilac
import it.argosoft.didup.famiglia.ui.theme.BrandSalmon
import it.argosoft.didup.famiglia.ui.theme.BrandSky
import it.argosoft.didup.famiglia.ui.theme.BrandTeal
import it.argosoft.didup.famiglia.ui.theme.BrandYellow

private val coloriMaterie = mapOf(
    "Matematica" to BrandTeal,
    "Italiano" to BrandSalmon,
    "Inglese" to BrandSky,
    "Storia" to BrandYellow,
    "Scienze" to BrandLilac,
    "Ed. Fisica" to Color(0xFF7ABB63),
    "Arte" to Color(0xFFEA5C47),
    "Tecnologia" to Color(0xFF51ADE1),
)

/**
 * Orario settimanale (evidenza: "orario/clock-orario-icon.svg", voce menu "Orario").
 */
@Composable
fun OrarioScreen(onBack: () -> Unit) {
    val giorni = listOf("Lun", "Mar", "Mer", "Gio", "Ven")
    DetailScaffold(titolo = "Orario", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    "Orario settimanale — ${DemoData.studente.classe}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    giorni.forEach { giorno ->
                        Box(
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            StatusPill(
                                text = giorno,
                                container = MaterialTheme.colorScheme.primaryContainer,
                                content = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            items(5) { dayIndex ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = when (dayIndex) {
                                0 -> "Lunedì"
                                1 -> "Martedì"
                                2 -> "Mercoledì"
                                3 -> "Giovedì"
                                else -> "Venerdì"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                        val lezioniGiorno = DemoData.giorni[dayIndex % DemoData.giorni.size].lezioni
                        lezioniGiorno.forEach { ora ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val colore = coloriMaterie[ora.materia] ?: BrandTeal
                                Box(
                                    modifier = Modifier.size(10.dp).background(colore, CircleShape),
                                )
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    ora.ora,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(88.dp),
                                )
                                Column {
                                    Text(ora.materia, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(ora.aula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
